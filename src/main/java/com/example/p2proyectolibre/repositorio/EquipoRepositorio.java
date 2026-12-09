package com.example.p2proyectolibre.repositorio;

import com.example.p2proyectolibre.dto.EquipoListadoDto;
import com.example.p2proyectolibre.modelo.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EquipoRepositorio extends JpaRepository<Equipo, Long> {
    @Query(
            value = """
					SELECT new com.example.p2proyectolibre.dto.EquipoListadoDto(
						e.id,
            			e.nombre,
          				SUM(j.valor),
          				COUNT(j.id),
          				e.liga,
          				e.pais
					)
					FROM Equipo e
					LEFT JOIN e.jugadores j
					GROUP BY e.id, e.nombre, e.liga, e.pais
					ORDER BY e.nombre
					"""
    )
    List<EquipoListadoDto> listarConTotales();

	// Derived Query: equipos ordenados de la A a la Z, para el <select> del jugador.
	List<Equipo> findAllByOrderByNombreAsc();

	// Derived Query: comprueba si ya existe un equipo con ese nombre, sin distinguir mayúsculas.
	boolean existsByNombreIgnoreCase(String nombre);
}
