package com.example.p2proyectolibre.repositorio;

import com.example.p2proyectolibre.dto.PlantillaListadoDto;
import com.example.p2proyectolibre.modelo.Plantilla;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PlantillaRepositorio extends JpaRepository<Plantilla, Long> {
	@Query(
			value = """
					SELECT new com.example.p2proyectolibre.dto.PlantillaListadoDto(
						p.id,
            			p.nombre,
						p.formacion,
						p.fechaCreacion,
					    COUNT(j.id),
          				SUM(j.valor)
					)
					FROM Plantilla p
					LEFT JOIN p.jugadores j
					GROUP BY p.id, p.nombre, p.formacion, p.fechaCreacion
					ORDER BY p.nombre
					"""
	)
	List<PlantillaListadoDto> listarConTotales();

	// Derived Query: plantillas ordenadas de la A a la Z, para los <select>.
	List<Plantilla> findAllByOrderByNombreAsc();

	// Derived Query: comprueba si ya existe una plantilla con ese nombre, sin distinguir mayúsculas.
	boolean existsByNombreIgnoreCase(String nombre);
}