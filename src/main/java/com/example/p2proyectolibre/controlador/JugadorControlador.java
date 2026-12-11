package com.example.p2proyectolibre.controlador;

import com.example.p2proyectolibre.dto.JugadorFormulario;
import com.example.p2proyectolibre.dto.JugadorListadoDto;
import com.example.p2proyectolibre.modelo.EstadoMercado;
import com.example.p2proyectolibre.modelo.Posicion;
import com.example.p2proyectolibre.servicio.EquipoServicio;
import com.example.p2proyectolibre.servicio.JugadorServicio;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Controlador de jugadores: listado con filtros, alta, edición, liberar y borrar.
// Separación de capas: aquí solo se recoge la petición, se llama a JugadorServicio y se elige
// la vista. No se usa ningún repositorio ni hay reglas de negocio: por ejemplo, qué pasa al
// liberar un jugador (sin equipo y agente libre) lo decide el servicio, no el controlador.
// Patrones: inyección por constructor, SRP por capas y DTO de entrada (JugadorFormulario).
// Los errores 404 y 409 no se tratan aquí, van al @ControllerAdvice.
//
// CHECKLIST DE DEPURACIÓN (comprobado)
// - Breakpoint en crear() con datos válidos: no entra en hasErrors() y en consola sale el INSERT.
// - Formulario vacío: vuelve al formulario con los errores, se cargan otra vez los equipos
//   (sale de nuevo el SELECT de equipos) y no se hace ningún INSERT.
// - Network del navegador: el alta correcta da 302 y luego 200 en /jugadores?creado=true (PRG).
// - GET /jugadores/9999/editar: da 404 con mi vista de error, sin Whitelabel.
// - Liberar: en consola sale el SELECT del jugador y después el UPDATE, y vuelve al listado.
@Controller
public class JugadorControlador {
    private final JugadorServicio jugadorServicio;
    private final EquipoServicio equipoServicio;

    public JugadorControlador(JugadorServicio jugadorServicio, EquipoServicio equipoServicio) {
        this.jugadorServicio = jugadorServicio;
        this.equipoServicio = equipoServicio;
    }

    // Si entras en la raíz te manda al listado de jugadores
    @GetMapping("/")
    public String inicio() {
        return "redirect:/jugadores";
    }

    // Listado de jugadores paginado, ordenado y con filtros. El Pageable lo monta Spring
    // con ?page=&size=&sort= y si no vienen usa los de @PageableDefault.
    // Los parámetros creado, actualizado y eliminado son para enseñar el mensaje de éxito.
    @GetMapping("/jugadores")
    public String listar(
            @RequestParam(name = "texto", required = false) String texto,
            @RequestParam(name = "equipoId", required = false) Long equipoId,
            @RequestParam(name = "posicion", required = false) Posicion posicion,
            @RequestParam(name = "estado", required = false) EstadoMercado estado,
            @RequestParam(name = "creado", defaultValue = "false") boolean creado,
            @RequestParam(name = "actualizado", defaultValue = "false") boolean actualizado,
            @RequestParam(name = "eliminado", defaultValue = "false") boolean eliminado,
            @PageableDefault(size = 10, sort = "media", direction = Sort.Direction.DESC) Pageable pageable,
            Model model) {
        Page<JugadorListadoDto> pagina = jugadorServicio.buscarPaginado(texto, equipoId, posicion, estado, pageable);

        // Saco el orden que hay puesto para marcar la columna y no perderlo al cambiar de página
        Sort.Order orden = pageable.getSort().stream()
                .findFirst()
                .orElse(Sort.Order.desc("media"));

        model.addAttribute("pagina", pagina);

        model.addAttribute("equipos", equipoServicio.listarParaSelector());
        model.addAttribute("posiciones", Posicion.values());
        model.addAttribute("estados", EstadoMercado.values());

        // Los filtros vuelven a la vista para que se queden marcados
        model.addAttribute("texto", texto);
        model.addAttribute("equipoId", equipoId);
        model.addAttribute("posicion", posicion);
        model.addAttribute("estado", estado);

        model.addAttribute("sortProp", orden.getProperty());
        model.addAttribute("sortDir", orden.getDirection().name().toLowerCase());
        model.addAttribute("sortParam", orden.getProperty() + "," + orden.getDirection().name().toLowerCase());

        if (creado) {
            model.addAttribute("mensajeExito", "Jugador creado correctamente.");
        } else if (actualizado) {
            model.addAttribute("mensajeExito", "Jugador actualizado correctamente.");
        } else if (eliminado) {
            model.addAttribute("mensajeExito", "Jugador eliminado correctamente.");
        }

        return "jugadores/lista";
    }

    // Enseña el formulario vacío para crear un jugador
    @GetMapping("/jugadores/nuevo")
    public String nuevoJugador(Model model) {
        model.addAttribute("formulario", new JugadorFormulario());
        cargarOpciones(model, null);
        return "jugadores/formulario";
    }

    // Guarda el jugador nuevo. Si hay errores de validación vuelve al formulario
    // con lo que había escrito, y si va bien redirige al listado con el mensaje.
    @PostMapping("/jugadores")
    public String crear(@Valid @ModelAttribute("formulario") JugadorFormulario formulario, BindingResult resultado, Model model) {
        if (resultado.hasErrors()) {
            cargarOpciones(model, null);
            return "jugadores/formulario";
        }
        jugadorServicio.crear(formulario);
        return "redirect:/jugadores?creado=true";
    }

    // Carga lo que necesitan los select del formulario (equipos, posiciones y estados).
    // jugadorId es null si es alta y tiene el id si es edición, así la vista sabe cuál es.
    private void cargarOpciones(Model model, Long jugadorId) {
        model.addAttribute("equipos", equipoServicio.listarParaSelector());
        model.addAttribute("posiciones", Posicion.values());
        model.addAttribute("estados", EstadoMercado.values());
        model.addAttribute("jugadorId", jugadorId);
    }

    // Enseña el formulario de edición relleno con los datos del jugador (404 si no existe)
    @GetMapping("/jugadores/{id}/editar")
    public String editarJugador(@PathVariable Long id, Model model) {
        JugadorFormulario formulario = jugadorServicio.obtenerParaEditar(id);
        model.addAttribute("formulario", formulario);
        cargarOpciones(model, id);
        return "jugadores/formulario";
    }

    // Guarda los cambios del jugador. Igual que crear: si hay errores vuelve al formulario
    @PostMapping("/jugadores/{id}/editar")
    public String editar(@Valid @ModelAttribute("formulario") JugadorFormulario formulario, BindingResult resultado, @PathVariable Long id, Model model) {
        if (resultado.hasErrors()) {
            cargarOpciones(model, id);
            return "jugadores/formulario";
        }
        jugadorServicio.actualizar(id, formulario);
        return "redirect:/jugadores?actualizado=true";
    }

    // Deja al jugador sin equipo y como agente libre. Recibe la página, el orden y los filtros
    // para volver al listado tal y como estaba.
    @PostMapping("/jugadores/{id}/liberar")
    public String liberarJugador(@PathVariable Long id, @RequestParam(name = "page", defaultValue = "0") int page, @RequestParam(name = "sort", required = false) String sort, @RequestParam(name = "texto", required = false) String texto, @RequestParam(name = "equipoId", required = false) Long equipoId, @RequestParam(name = "posicion", required = false) Posicion posicion, @RequestParam(name = "estado", required = false) EstadoMercado estado, RedirectAttributes redirect) {
        jugadorServicio.liberar(id);

        redirect.addAttribute("page", page);
        if (sort != null) redirect.addAttribute("sort", sort);
        if (texto != null && !texto.isBlank()) redirect.addAttribute("texto", texto);
        if (equipoId != null) redirect.addAttribute("equipoId", equipoId);
        if (posicion != null) redirect.addAttribute("posicion", posicion);
        if (estado != null) redirect.addAttribute("estado", estado);
        return "redirect:/jugadores";
    }

    // Borra el jugador (también se quita de las plantillas en las que esté)
    @PostMapping("/jugadores/{id}/eliminar")
    public String eliminarJugador(@PathVariable Long id) {
        jugadorServicio.eliminar(id);
        return "redirect:/jugadores?eliminado=true";
    }
}
