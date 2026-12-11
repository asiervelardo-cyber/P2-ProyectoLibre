package com.example.p2proyectolibre.controlador;

import com.example.p2proyectolibre.dto.EquipoFormulario;
import com.example.p2proyectolibre.servicio.EquipoServicio;
import com.example.p2proyectolibre.servicio.JugadorServicio;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class EquipoControlador {
    private final EquipoServicio equipoServicio;
    private final JugadorServicio jugadorServicio;

    public EquipoControlador(EquipoServicio equipoServicio, JugadorServicio jugadorServicio) {
        this.equipoServicio = equipoServicio;
        this.jugadorServicio = jugadorServicio;
    }

    @GetMapping("/equipos")
    public String listaEquipos(@RequestParam(name = "creado", defaultValue = "false") boolean creado, @RequestParam(name = "eliminado", defaultValue = "false") boolean eliminado, Model model) {
        model.addAttribute("equipos", equipoServicio.listarConTotales());
        model.addAttribute("formulario", new EquipoFormulario());

        // Mensaje después de crear o borrar (patrón POST/Redirect/GET).
        if (creado) {
            model.addAttribute("mensajeExito", "Equipo creado correctamente.");
        } else if (eliminado) {
            model.addAttribute("mensajeExito", "Equipo eliminado correctamente.");
        }
        return "equipos/lista";
    }
}
