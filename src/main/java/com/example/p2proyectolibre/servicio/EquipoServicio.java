package com.example.p2proyectolibre.servicio;

import com.example.p2proyectolibre.dto.EquipoFormulario;
import com.example.p2proyectolibre.dto.EquipoListadoDto;
import com.example.p2proyectolibre.excepcion.RecursoNoEncontradoException;
import com.example.p2proyectolibre.modelo.Equipo;
import com.example.p2proyectolibre.repositorio.EquipoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Lógica de los equipos. Por defecto solo lectura, y crear y eliminar con su @Transactional.
// Ejemplo de separación: eliminar() busca el equipo (404 si no existe) y hace flush para que
// el error de integridad salte aquí; el controlador no sabe nada de la base de datos.
// Patrones: capa de Servicio, inyección por constructor y SRP.
//
// CHECKLIST DE DEPURACIÓN (comprobado)
// - eliminar() con el Real Madrid: SELECT por id, DELETE y error 1451 de clave foránea,
//   que llega como DataIntegrityViolationException y acaba en el 409.
// - eliminar() con el Sevilla FC: DELETE sin errores y redirección 302.
// - listarConTotales(): una sola consulta con LEFT JOIN, SUM, COUNT y GROUP BY.
@Service
@Transactional(readOnly = true)
public class EquipoServicio {
    private final EquipoRepositorio equipoRepositorio;

    public EquipoServicio(EquipoRepositorio equipoRepositorio) {
        this.equipoRepositorio = equipoRepositorio;
    }

    // Equipos ordenados por nombre para los select
    public List<Equipo> listarParaSelector() {
        return equipoRepositorio.findAllByOrderByNombreAsc();
    }

    // Equipos con su número de jugadores y valor total, para el listado
    public List<EquipoListadoDto> listarConTotales() {
        return equipoRepositorio.listarConTotales();
    }

    // Mira si ya hay un equipo con ese nombre (sin importar mayúsculas)
    public boolean nombreExiste(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return false;
        }
        return equipoRepositorio.existsByNombreIgnoreCase(nombre.trim());
    }

    // Crea un equipo con los datos del formulario
    @Transactional
    public Equipo crear(EquipoFormulario formulario) {
        Equipo equipo = new Equipo();
        aplicarFormulario(equipo, formulario);
        return equipoRepositorio.save(equipo);
    }

    // Borra un equipo (404 si no existe). El flush hace que el DELETE se ejecute ya,
    // así si tiene jugadores el error salta aquí y se enseña la página del 409.
    @Transactional
    public void eliminar(Long id) {
        Equipo equipo = equipoRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ningún equipo con id " + id + "."));
        equipoRepositorio.delete(equipo);
        equipoRepositorio.flush();
    }

    // Pasa los datos del formulario al equipo quitando espacios de sobra
    private void aplicarFormulario(Equipo equipo, EquipoFormulario formulario) {
        equipo.setNombre(formulario.getNombre().trim());
        equipo.setLiga(formulario.getLiga().trim());
        equipo.setPais(formulario.getPais().trim());
        equipo.setEstadio(formulario.getEstadio());
        equipo.setFechaFundacion(formulario.getFechaFundacion());
    }
}
