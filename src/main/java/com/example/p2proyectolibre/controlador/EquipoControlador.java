package com.example.p2proyectolibre.controlador;

import com.example.p2proyectolibre.dto.EquipoFormulario;
import com.example.p2proyectolibre.servicio.EquipoServicio;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class EquipoControlador {
    private final EquipoServicio equipoServicio;

    public EquipoControlador(EquipoServicio equipoServicio) {
        this.equipoServicio = equipoServicio;
    }

    @GetMapping("/equipos")
    public String listaEquipos(@RequestParam(name = "creado", defaultValue = "false") boolean creado,
                               @RequestParam(name = "eliminado", defaultValue = "false") boolean eliminado,
                               Model model) {
        model.addAttribute("equipos", equipoServicio.listarConTotales());

        // Mensaje después de crear o borrar (patrón POST/Redirect/GET).
        if (creado) {
            model.addAttribute("mensajeExito", "Equipo creado correctamente.");
        } else if (eliminado) {
            model.addAttribute("mensajeExito", "Equipo eliminado correctamente.");
        }
        return "equipos/lista";
    }

    @GetMapping("/equipos/nuevo")
    public String nuevoEquipo(Model model) {
        model.addAttribute("formulario", new EquipoFormulario());
        return "equipos/formulario";
    }

    @PostMapping("/equipos")
    public String crearEquipo(@Valid @ModelAttribute("formulario") EquipoFormulario formulario,
                              BindingResult resultado) {
        if (equipoServicio.nombreExiste(formulario.getNombre())) {
            resultado.rejectValue("nombre", "nombre.duplicado", "El nombre existe en el sistema");
        }
        if (resultado.hasErrors()) {
            // Se vuelve al formulario con lo escrito y los errores
            return "equipos/formulario";
        }
        equipoServicio.crear(formulario);
        return "redirect:/equipos?creado=true";
    }

    @PostMapping("/equipos/{id}/eliminar")
    public String eliminarEquipo(@PathVariable Long id) {
        equipoServicio.eliminar(id);
        return "redirect:/equipos?eliminado=true";
    }
}