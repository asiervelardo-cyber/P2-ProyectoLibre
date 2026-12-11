package com.example.p2proyectolibre.controlador;

import com.example.p2proyectolibre.dto.EquipoFormulario;
import com.example.p2proyectolibre.servicio.EquipoServicio;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

// Controlador de equipos: listado con totales, alta y borrado.
//
// CHECKLIST DE DEPURACIÓN
// - Whitelabel 404: la ruta del enlace o del form no coincide con la del @GetMapping o @PostMapping.
// - Template not found: el return tiene que coincidir con la carpeta y el nombre en templates.
// - No salen los errores del formulario: falta @Valid o el BindingResult no va justo después del formulario.
// - El formulario no se rellena: el @ModelAttribute tiene que llamarse "formulario" igual que en th:object.
// - Al volver con errores un select sale vacío: hay que volver a cargar las opciones en el POST.
// - Al recargar se repite la acción: después de un POST siempre redirect.
// - Borrar un equipo con jugadores da 409: es lo normal, lo gestiona el ManejadorGlobalExcepciones.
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
