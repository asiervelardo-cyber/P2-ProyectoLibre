package com.example.p2proyectolibre.servicio;

import com.example.p2proyectolibre.dto.JugadorFormulario;
import com.example.p2proyectolibre.dto.JugadorListadoDto;
import com.example.p2proyectolibre.excepcion.RecursoNoEncontradoException;
import com.example.p2proyectolibre.modelo.Equipo;
import com.example.p2proyectolibre.modelo.EstadoMercado;
import com.example.p2proyectolibre.modelo.Jugador;
import com.example.p2proyectolibre.modelo.Posicion;
import com.example.p2proyectolibre.repositorio.EquipoRepositorio;
import com.example.p2proyectolibre.repositorio.JugadorRepositorio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Lógica de los jugadores. Por defecto todo es de solo lectura y los métodos
// que guardan o borran llevan su propio @Transactional.
// Ejemplo de separación: liberar() es la regla de negocio (quitar el equipo y poner
// AGENTE_LIBRE) y está aquí, el controlador solo llama al método.
// Patrones: capa de Servicio, inyección por constructor y SRP.
//
// CHECKLIST DE DEPURACIÓN (comprobado)
// - liberar(): el jugador se busca con findById dentro de @Transactional, se cambian sus campos
//   y al acabar el método Hibernate hace el UPDATE solo (dirty checking, sin llamar a save).
// - eliminar(): en consola sale el SELECT por id y luego el DELETE.
// - Con open-in-view=false no ha salido LazyInitializationException en ninguna página:
//   el listado usa DTO y el id del equipo se saca dentro de la transacción.
@Service
@Transactional(readOnly = true)
public class JugadorServicio {
    private final JugadorRepositorio jugadorRepositorio;
    private final EquipoRepositorio equipoRepositorio;

    public JugadorServicio(JugadorRepositorio jugadorRepositorio,
                           EquipoRepositorio equipoRepositorio) {
        this.jugadorRepositorio = jugadorRepositorio;
        this.equipoRepositorio = equipoRepositorio;
    }

    // Busca jugadores con los filtros y la página que toque. Si el texto viene vacío
    // lo paso a null para que la consulta no filtre por nombre.
    public Page<JugadorListadoDto> buscarPaginado(String texto, Long equipoId, Posicion posicion,
                                                  EstadoMercado estado, Pageable pageable) {
        String textoLimpio = (texto == null || texto.isBlank()) ? null : texto.trim();
        return jugadorRepositorio.buscarConFiltros(textoLimpio, equipoId, posicion, estado, pageable);
    }

    // Crea un jugador con los datos del formulario
    @Transactional
    public Jugador crear(JugadorFormulario formulario) {
        Jugador jugador = new Jugador();
        aplicarFormulario(jugador, formulario);
        return jugadorRepositorio.save(jugador);
    }

    // Borra un jugador (404 si no existe)
    @Transactional
    public void eliminar(Long id) {
        jugadorRepositorio.delete(buscarJugador(id));
    }

    // Busca un jugador por id y si no existe lanza el 404
    private Jugador buscarJugador(Long id) {
        return jugadorRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ningún jugador con id " + id + "."));
    }

    // Pasa los datos del formulario al jugador. Si viene equipoId busco el equipo,
    // y si no, el jugador queda sin equipo.
    private void aplicarFormulario(Jugador jugador, JugadorFormulario formulario) {
        Equipo equipo = null;
        if (formulario.getEquipoId() != null) {
            equipo = equipoRepositorio.findById(formulario.getEquipoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "El equipo elegido no existe."));
        }
        jugador.setNombre(formulario.getNombre().trim());
        jugador.setEdad(formulario.getEdad());
        jugador.setMedia(formulario.getMedia());
        jugador.setPotencial(formulario.getPotencial());
        jugador.setAltura(formulario.getAltura());
        jugador.setSeleccion(formulario.getSeleccion().trim());
        jugador.setPosicion(formulario.getPosicion());
        jugador.setValor(formulario.getValor());
        jugador.setEstadoMercado(formulario.getEstadoMercado());
        jugador.setEquipo(equipo);
    }

    // Saca los datos del jugador en un formulario para rellenar la página de editar
    public JugadorFormulario obtenerParaEditar(Long id) {
        Jugador jugador = buscarJugador(id);

        JugadorFormulario formulario = new JugadorFormulario();
        formulario.setNombre(jugador.getNombre());
        formulario.setEdad(jugador.getEdad());
        formulario.setMedia(jugador.getMedia());
        formulario.setPotencial(jugador.getPotencial());
        formulario.setAltura(jugador.getAltura());
        formulario.setSeleccion(jugador.getSeleccion());
        formulario.setPosicion(jugador.getPosicion());
        formulario.setValor(jugador.getValor());
        formulario.setEstadoMercado(jugador.getEstadoMercado());
        formulario.setEquipoId(jugador.getEquipo() == null ? null : jugador.getEquipo().getId());
        return formulario;
    }

    // Actualiza el jugador con lo que llega del formulario (se guarda solo al acabar)
    @Transactional
    public void actualizar(Long id, JugadorFormulario formulario) {
        Jugador jugador = buscarJugador(id);
        aplicarFormulario(jugador, formulario);
    }

    // Quita el equipo al jugador y lo pone como agente libre
    @Transactional
    public void liberar(Long id) {
        Jugador jugador = buscarJugador(id);
        jugador.setEquipo(null);
        jugador.setEstadoMercado(EstadoMercado.AGENTE_LIBRE);
    }

    // Todos los jugadores ordenados por nombre para elegirlos al crear una plantilla
    public List<JugadorListadoDto> listarParaSelector() {
        return jugadorRepositorio.listarParaSelector();
    }
}
