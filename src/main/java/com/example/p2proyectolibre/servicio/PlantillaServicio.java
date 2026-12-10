package com.example.p2proyectolibre.servicio;

import com.example.p2proyectolibre.dto.PlantillaFormulario;
import com.example.p2proyectolibre.dto.PlantillaListadoDto;
import com.example.p2proyectolibre.excepcion.RecursoNoEncontradoException;
import com.example.p2proyectolibre.modelo.Plantilla;
import com.example.p2proyectolibre.repositorio.JugadorRepositorio;
import com.example.p2proyectolibre.repositorio.PlantillaRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PlantillaServicio {

    private final PlantillaRepositorio plantillaRepositorio;
    private final JugadorRepositorio jugadorRepositorio;

    public PlantillaServicio(PlantillaRepositorio plantillaRepositorio, JugadorRepositorio jugadorRepositorio) {
        this.plantillaRepositorio = plantillaRepositorio;
        this.jugadorRepositorio = jugadorRepositorio;
    }

    // Para el <select> de equipos del formulario y del filtro de jugadores.
    public List<Plantilla> listarParaSelector() {
        return plantillaRepositorio.findAllByOrderByNombreAsc();
    }

    // Para la página de equipos: cada uno con su número de jugadores y valor total.
    public List<PlantillaListadoDto> listarConTotales() {
        return plantillaRepositorio.listarConTotales();
    }

    public boolean nombreExiste(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return false;
        }
        return plantillaRepositorio.existsByNombreIgnoreCase(nombre.trim());
    }

    @Transactional
    public Plantilla crear(PlantillaFormulario formulario) {
        Plantilla plantilla = new Plantilla();
        aplicarFormulario(plantilla, formulario);
        plantilla.setFechaCreacion(LocalDate.now());
        return plantillaRepositorio.save(plantilla);
    }

    // Si el equipo tiene jugadores, la clave foránea rechaza el DELETE
    // y salta DataIntegrityViolationException (409 en el @ControllerAdvice).
    @Transactional
    public void eliminar(Long id) {
        Plantilla plantilla = plantillaRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ningún equipo con id " + id + "."));
        plantillaRepositorio.delete(plantilla);
        // flush() lanza el DELETE ahora, para que el error salte dentro de este método.
        plantillaRepositorio.flush();
    }

    // Copia los datos del formulario a la entidad.
    private void aplicarFormulario(Plantilla plantilla, PlantillaFormulario formulario) {
        plantilla.setNombre(formulario.getNombre().trim());
        plantilla.setFormacion(formulario.getFormacion());
        plantilla.getJugadores().clear();
        plantilla.getJugadores().addAll(jugadorRepositorio.findAllById(formulario.getJugadorIds()));
    }
}
