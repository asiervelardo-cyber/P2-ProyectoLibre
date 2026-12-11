package com.example.p2proyectolibre.controlador;

import com.example.p2proyectolibre.dto.EquipoFormulario;
import com.example.p2proyectolibre.servicio.EquipoServicio;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

// Controlador de equipos: listado con totales, alta y borrado.
// Separación de capas: solo llama a EquipoServicio. Si el nombre ya existe lo dice el
// servicio (nombreExiste) y el controlador solo lo pone como error del campo.
// Patrones: inyección por constructor y DTO de entrada (EquipoFormulario). El 404 y el 409
// los gestiona el @ControllerAdvice (manejo centralizado de excepciones).
//
// CHECKLIST DE DEPURACIÓN (comprobado)
// - Borrar el Real Madrid (tiene jugadores): POST /equipos/1/eliminar da 409 y sale la vista
//   de integridad. En consola: DELETE y error 1451 de MariaDB (foreign key constraint fails).
// - Borrar el Sevilla FC (sin jugadores): POST /equipos/7/eliminar da 302 y luego 200 en
//   /equipos?eliminado=true.
// - Equipo con nombre <script>alert(1)</script>: en el listado sale como texto y no se
//   ejecuta, porque th:text lo escapa.
@Controller
public class EquipoControlador {
    private final EquipoServicio equipoServicio;

    public EquipoControlador(EquipoServicio equipoServicio) {
        this.equipoServicio = equipoServicio;
    }

    // Listado de equipos con el número de jugadores y el valor total.
    // creado y eliminado son para enseñar el mensaje de éxito.
    @GetMapping("/equipos")
    public String listaEquipos(@RequestParam(name = "creado", defaultValue = "false") boolean creado,
                               @RequestParam(name = "eliminado", defaultValue = "false") boolean eliminado,
                               Model model) {
        model.addAttribute("equipos", equipoServicio.listarConTotales());

        if (creado) {
            model.addAttribute("mensajeExito", "Equipo creado correctamente.");
        } else if (eliminado) {
            model.addAttribute("mensajeExito", "Equipo eliminado correctamente.");
        }
        return "equipos/lista";
    }

    // Enseña el formulario vacío para crear un equipo
    @GetMapping("/equipos/nuevo")
    public String nuevoEquipo(Model model) {
        model.addAttribute("formulario", new EquipoFormulario());
        return "equipos/formulario";
    }

    // Guarda el equipo nuevo. Antes miro que el nombre no esté ya cogido y si lo está
    // lo meto como error del campo nombre para que salga debajo, y no como un 409.
    @PostMapping("/equipos")
    public String crearEquipo(@Valid @ModelAttribute("formulario") EquipoFormulario formulario,
                              BindingResult resultado) {
        if (equipoServicio.nombreExiste(formulario.getNombre())) {
            resultado.rejectValue("nombre", "nombre.duplicado", "El nombre existe en el sistema");
        }
        if (resultado.hasErrors()) {
            return "equipos/formulario";
        }
        equipoServicio.crear(formulario);
        return "redirect:/equipos?creado=true";
    }

    // Borra el equipo. Si tiene jugadores la base de datos no deja y sale la página del 409
    @PostMapping("/equipos/{id}/eliminar")
    public String eliminarEquipo(@PathVariable Long id) {
        equipoServicio.eliminar(id);
        return "redirect:/equipos?eliminado=true";
    }
}
