package com.example.p2proyectolibre.controlador;

import com.example.p2proyectolibre.dto.PlantillaFormulario;
import com.example.p2proyectolibre.modelo.EstadoMercado;
import com.example.p2proyectolibre.modelo.Formacion;
import com.example.p2proyectolibre.modelo.Posicion;
import com.example.p2proyectolibre.servicio.EquipoServicio;
import com.example.p2proyectolibre.servicio.JugadorServicio;
import com.example.p2proyectolibre.servicio.PlantillaServicio;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

// Controlador de plantillas: listado con totales, alta eligiendo jugadores y borrado.
// Separación de capas: solo llama a PlantillaServicio, JugadorServicio y EquipoServicio.
// Cómo se guardan los jugadores de la plantilla lo hace el servicio, no el controlador.
// Patrones: inyección por constructor y DTO de entrada (PlantillaFormulario).
@Controller
public class PlantillaControlador {
    private final PlantillaServicio plantillaServicio;
    private final JugadorServicio jugadorServicio;
    private final EquipoServicio equipoServicio;

    public PlantillaControlador(PlantillaServicio plantillaServicio, JugadorServicio jugadorServicio, EquipoServicio equipoServicio) {
        this.plantillaServicio = plantillaServicio;
        this.jugadorServicio = jugadorServicio;
        this.equipoServicio = equipoServicio;
    }

    // Listado de plantillas con formación, número de jugadores y valor total.
    // creado y eliminado son para enseñar el mensaje de éxito.
    @GetMapping("/plantillas")
    public String listar(@RequestParam(name = "creado", defaultValue = "false") boolean creado,
                         @RequestParam(name = "eliminado", defaultValue = "false") boolean eliminado,
                         Model model) {
        model.addAttribute("plantillas", plantillaServicio.listarConTotales());

        if (creado) {
            model.addAttribute("mensajeExito", "Plantilla creada correctamente.");
        } else if (eliminado) {
            model.addAttribute("mensajeExito", "Plantilla eliminada correctamente.");
        }
        return "plantillas/lista";
    }

    // Enseña el formulario vacío para crear una plantilla
    @GetMapping("/plantillas/nueva")
    public String nuevaPlantilla(Model model) {
        model.addAttribute("formulario", new PlantillaFormulario());
        cargarOpciones(model);
        return "plantillas/formulario";
    }

    // Guarda la plantilla con los jugadores marcados. Si hay errores vuelve al formulario
    @PostMapping("/plantillas")
    public String crear(@Valid @ModelAttribute("formulario") PlantillaFormulario formulario,
                        BindingResult resultado, Model model) {
        if (resultado.hasErrors()) {
            cargarOpciones(model);
            return "plantillas/formulario";
        }
        plantillaServicio.crear(formulario);
        return "redirect:/plantillas?creado=true";
    }

    // Borra la plantilla. Los jugadores no se borran, solo se quita la relación
    @PostMapping("/plantillas/{id}/eliminar")
    public String eliminarPlantilla(@PathVariable Long id) {
        plantillaServicio.eliminar(id);
        return "redirect:/plantillas?eliminado=true";
    }

    // Carga las formaciones, los jugadores para elegir y lo que necesitan los filtros
    // (equipos, posiciones y estados). Los jugadores van como DTO porque el equipo es LAZY.
    private void cargarOpciones(Model model) {
        model.addAttribute("formaciones", Formacion.values());
        model.addAttribute("jugadores", jugadorServicio.listarParaSelector());
        model.addAttribute("equipos", equipoServicio.listarParaSelector());
        model.addAttribute("posiciones", Posicion.values());
        model.addAttribute("estados", EstadoMercado.values());
    }
}
