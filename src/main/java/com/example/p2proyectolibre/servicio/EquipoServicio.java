package com.example.p2proyectolibre.servicio;

import com.example.p2proyectolibre.dto.EquipoFormulario;
import com.example.p2proyectolibre.dto.EquipoListadoDto;
import com.example.p2proyectolibre.excepcion.RecursoNoEncontradoException;
import com.example.p2proyectolibre.modelo.Equipo;
import com.example.p2proyectolibre.repositorio.EquipoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EquipoServicio {
    private final EquipoRepositorio equipoRepositorio;

    public EquipoServicio(EquipoRepositorio equipoRepositorio) {
        this.equipoRepositorio = equipoRepositorio;
    }

    public List<Equipo> listarParaSelector() {
        return equipoRepositorio.findAllByOrderByNombreAsc();
    }

    public List<EquipoListadoDto> listarConTotales() {
        return equipoRepositorio.listarConTotales();
    }

    public boolean nombreExiste(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return false;
        }
        return equipoRepositorio.existsByNombreIgnoreCase(nombre.trim());
    }

    @Transactional
    public Equipo crear(EquipoFormulario formulario) {
        Equipo equipo = new Equipo();
        aplicarFormulario(equipo, formulario);
        return equipoRepositorio.save(equipo);
    }

    @Transactional
    public void eliminar(Long id) {
        Equipo equipo = equipoRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ningún equipo con id " + id + "."));
        equipoRepositorio.delete(equipo);
        equipoRepositorio.flush();
    }

    private void aplicarFormulario(Equipo equipo, EquipoFormulario formulario) {
        equipo.setNombre(formulario.getNombre().trim());
        equipo.setLiga(formulario.getLiga().trim());
        equipo.setPais(formulario.getPais().trim());
        equipo.setEstadio(formulario.getEstadio());
        equipo.setFechaFundacion(formulario.getFechaFundacion());
    }
}
