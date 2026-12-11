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

// Lógica de las plantillas. Por defecto solo lectura, y crear y eliminar con su @Transactional.
//
// CHECKLIST DE DEPURACIÓN
// - LazyInitializationException: se está usando una relación LAZY fuera del servicio
//   (open-in-view=false); hay que sacar el dato aquí dentro o usar un DTO.
// - Los cambios no se guardan: el método que escribe tiene que tener @Transactional (sin readOnly).
// - Sale la página blanca de error en vez de la del 404: lanzar RecursoNoEncontradoException.
// - La plantilla se guarda sin jugadores: mirar que llegan los jugadorIds del formulario.
@Service
@Transactional(readOnly = true)
public class PlantillaServicio {
    private final PlantillaRepositorio plantillaRepositorio;
    private final JugadorRepositorio jugadorRepositorio;

    public PlantillaServicio(PlantillaRepositorio plantillaRepositorio, JugadorRepositorio jugadorRepositorio) {
        this.plantillaRepositorio = plantillaRepositorio;
        this.jugadorRepositorio = jugadorRepositorio;
    }

    // Plantillas ordenadas por nombre
    public List<Plantilla> listarParaSelector() {
        return plantillaRepositorio.findAllByOrderByNombreAsc();
    }

    // Plantillas con su número de jugadores y valor total, para el listado
    public List<PlantillaListadoDto> listarConTotales() {
        return plantillaRepositorio.listarConTotales();
    }

    // Mira si ya hay una plantilla con ese nombre
    public boolean nombreExiste(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return false;
        }
        return plantillaRepositorio.existsByNombreIgnoreCase(nombre.trim());
    }

    // Crea la plantilla con la fecha de hoy
    @Transactional
    public Plantilla crear(PlantillaFormulario formulario) {
        Plantilla plantilla = new Plantilla();
        aplicarFormulario(plantilla, formulario);
        plantilla.setFechaCreacion(LocalDate.now());
        return plantillaRepositorio.save(plantilla);
    }

    // Borra una plantilla (404 si no existe). Los jugadores siguen existiendo
    @Transactional
    public void eliminar(Long id) {
        Plantilla plantilla = plantillaRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ninguna plantilla con id " + id + "."));
        plantillaRepositorio.delete(plantilla);
        plantillaRepositorio.flush();
    }

    // Pasa el nombre y la formación, y cambia los jugadores por los que se han marcado
    // (los busco todos de una vez con findAllById).
    private void aplicarFormulario(Plantilla plantilla, PlantillaFormulario formulario) {
        plantilla.setNombre(formulario.getNombre().trim());
        plantilla.setFormacion(formulario.getFormacion());
        plantilla.getJugadores().clear();
        plantilla.getJugadores().addAll(jugadorRepositorio.findAllById(formulario.getJugadorIds()));
    }
}
