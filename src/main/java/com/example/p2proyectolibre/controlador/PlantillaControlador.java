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

    @GetMapping("/plantillas/nueva")
    public String nuevaPlantilla(Model model) {
        model.addAttribute("formulario", new PlantillaFormulario());
        cargarOpciones(model);
        return "plantillas/formulario";
    }

    @PostMapping("/plantillas")
    public String crear(@Valid @ModelAttribute("formulario") PlantillaFormulario formulario,
                        BindingResult resultado, Model model) {
        if (resultado.hasErrors()) {
            // Se vuelve al formulario con lo escrito, los errores y las opciones de los selects
            cargarOpciones(model);
            return "plantillas/formulario";
        }
        plantillaServicio.crear(formulario);
        return "redirect:/plantillas?creado=true";
    }

    @PostMapping("/plantillas/{id}/eliminar")
    public String eliminarPlantilla(@PathVariable Long id) {
        plantillaServicio.eliminar(id);
        return "redirect:/plantillas?eliminado=true";
    }

    // Datos para los selects del formulario: formaciones y jugadores
    private void cargarOpciones(Model model) {
        model.addAttribute("formaciones", Formacion.values());
        model.addAttribute("jugadores", jugadorServicio.listarParaSelector());
        model.addAttribute("equipos", equipoServicio.listarParaSelector());
        model.addAttribute("posiciones", Posicion.values());
        model.addAttribute("estados", EstadoMercado.values());
    }
}