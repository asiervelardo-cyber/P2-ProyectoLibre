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

    // Listado paginado con filtros. Un texto vacío se convierte en null para que no filtre.
    public Page<JugadorListadoDto> buscarPaginado(String texto, Long equipoId, Posicion posicion,
                                                  EstadoMercado estado, Pageable pageable) {
        String textoLimpio = (texto == null || texto.isBlank()) ? null : texto.trim();
        return jugadorRepositorio.buscarConFiltros(textoLimpio, equipoId, posicion, estado, pageable);
    }

    @Transactional
    public Jugador crear(JugadorFormulario formulario) {
        Jugador jugador = new Jugador();
        aplicarFormulario(jugador, formulario);
        return jugadorRepositorio.save(jugador);
    }

    @Transactional
    public void eliminar(Long id) {
        jugadorRepositorio.delete(buscarJugador(id));
    }

    // Busca un jugador por id o lanza 404 si no existe. Lo usan varios métodos.
    private Jugador buscarJugador(Long id) {
        return jugadorRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ningún jugador con id " + id + "."));
    }

    // Copia los datos del formulario a la entidad.
    // Si no hay equipoId, el jugador queda sin equipo (agente libre).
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

    // Carga un jugador y copia sus datos al formulario para editarlo.
    // El equipo es LAZY: se lee aquí dentro, con la transacción abierta.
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

    // No hace falta save(): Hibernate guarda los cambios al terminar el método (dirty checking).
    @Transactional
    public void actualizar(Long id, JugadorFormulario formulario) {
        Jugador jugador = buscarJugador(id);
        aplicarFormulario(jugador, formulario);
    }

    // Acción rápida de cambio de estado: deja al jugador sin equipo y como agente libre.
    @Transactional
    public void liberar(Long id) {
        Jugador jugador = buscarJugador(id);
        jugador.setEquipo(null);
        jugador.setEstadoMercado(EstadoMercado.AGENTE_LIBRE);
    }

    @Transactional(readOnly = true)
    public List<JugadorListadoDto> listarParaSelector() {
        return jugadorRepositorio.listarParaSelector();
    }
}
