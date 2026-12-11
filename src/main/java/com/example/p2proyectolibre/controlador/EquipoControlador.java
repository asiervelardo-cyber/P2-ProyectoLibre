package com.example.p2proyectolibre.controlador;

import com.example.p2proyectolibre.dto.EquipoFormulario;
import com.example.p2proyectolibre.modelo.Equipo;
import com.example.p2proyectolibre.servicio.EquipoServicio;
import com.example.p2proyectolibre.servicio.JugadorServicio;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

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
        cargarListado(model);
        model.addAttribute("formulario", new EquipoFormulario());

        // Mensaje después de crear o borrar (patrón POST/Redirect/GET).
        if (creado) {
            model.addAttribute("mensajeExito", "Equipo creado correctamente.");
        } else if (eliminado) {
            model.addAttribute("mensajeExito", "Equipo eliminado correctamente.");
        }
        return "equipos/lista";
    }

    // La lista de equipos va en la misma página que el formulario:
// hay que cargarla al mostrar la página y al devolverla con errores.
    private void cargarListado(Model model) {
        model.addAttribute("equipos", equipoServicio.listarConTotales());
    }

    @PostMapping("/equipos")
    public String crearEquipo(@Valid @ModelAttribute("formulario") EquipoFormulario formulario, BindingResult resultado, Model model) {
        if (equipoServicio.nombreExiste(formulario.getNombre())){
            resultado.rejectValue("nombre", "El nombre existe en el sistema");
        }
        if (resultado.hasErrors()){
            cargarListado(model);
            return "equipos/lista";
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
