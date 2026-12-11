package com.example.p2proyectolibre.repositorio;

import com.example.p2proyectolibre.dto.EquipoListadoDto;
import com.example.p2proyectolibre.modelo.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EquipoRepositorio extends JpaRepository<Equipo, Long> {
    @Query("""
            SELECT new com.example.p2proyectolibre.dto.EquipoListadoDto(
                e.id, e.nombre, SUM(j.valor), COUNT(j.id), e.liga, e.pais)
            FROM Equipo e
            LEFT JOIN e.jugadores j
            GROUP BY e.id, e.nombre, e.liga, e.pais
            ORDER BY e.nombre
            """)
    List<EquipoListadoDto> listarConTotales();

    List<Equipo> findAllByOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);
}
