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

@Controller
public class JugadorControlador {
    private final JugadorServicio jugadorServicio;
    private final EquipoServicio equipoServicio;

    public JugadorControlador(JugadorServicio jugadorServicio, EquipoServicio equipoServicio) {
        this.jugadorServicio = jugadorServicio;
        this.equipoServicio = equipoServicio;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/jugadores";
    }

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

        Sort.Order orden = pageable.getSort().stream()
                .findFirst()
                .orElse(Sort.Order.desc("media"));

        model.addAttribute("pagina", pagina);

        model.addAttribute("equipos", equipoServicio.listarParaSelector());
        model.addAttribute("posiciones", Posicion.values());
        model.addAttribute("estados", EstadoMercado.values());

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

    @GetMapping("/jugadores/nuevo")
    public String nuevoJugador(Model model) {
        model.addAttribute("formulario", new JugadorFormulario());
        cargarOpciones(model, null);
        return "jugadores/formulario";
    }

    @PostMapping("/jugadores")
    public String crear(@Valid @ModelAttribute("formulario") JugadorFormulario formulario, BindingResult resultado, Model model) {
        if (resultado.hasErrors()) {
            cargarOpciones(model, null);
            return "jugadores/formulario";
        }
        jugadorServicio.crear(formulario);
        return "redirect:/jugadores?creado=true";
    }

    private void cargarOpciones(Model model, Long jugadorId) {
        model.addAttribute("equipos", equipoServicio.listarParaSelector());
        model.addAttribute("posiciones", Posicion.values());
        model.addAttribute("estados", EstadoMercado.values());
        model.addAttribute("jugadorId", jugadorId);
    }

    @GetMapping("/jugadores/{id}/editar")
    public String editarJugador(@PathVariable Long id, Model model) {
        JugadorFormulario formulario = jugadorServicio.obtenerParaEditar(id);
        model.addAttribute("formulario", formulario);
        cargarOpciones(model, id);
        return "jugadores/formulario";
    }

    @PostMapping("/jugadores/{id}/editar")
    public String editar(@Valid @ModelAttribute("formulario") JugadorFormulario formulario, BindingResult resultado, @PathVariable Long id, Model model) {
        if (resultado.hasErrors()) {
            cargarOpciones(model, id);
            return "jugadores/formulario";
        }
        jugadorServicio.actualizar(id, formulario);
        return "redirect:/jugadores?actualizado=true";
    }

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

    @PostMapping("/jugadores/{id}/eliminar")
    public String eliminarJugador(@PathVariable Long id) {
        jugadorServicio.eliminar(id);
        return "redirect:/jugadores?eliminado=true";
    }
}
