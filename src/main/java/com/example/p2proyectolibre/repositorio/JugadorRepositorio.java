package com.example.p2proyectolibre.repositorio;

import com.example.p2proyectolibre.dto.JugadorListadoDto;
import com.example.p2proyectolibre.modelo.EstadoMercado;
import com.example.p2proyectolibre.modelo.Jugador;
import com.example.p2proyectolibre.modelo.Posicion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JugadorRepositorio extends JpaRepository<Jugador, Long> {

	// Listado paginado con filtros opcionales: si un filtro llega null, no limita.
	// LEFT JOIN para que también salgan los agentes libres (sin equipo).
	@Query(
			value = """
            SELECT new com.example.p2proyectolibre.dto.JugadorListadoDto(
                j.id, j.nombre, j.media, j.posicion, j.potencial, j.edad,
                j.valor, j.estadoMercado, e.id, e.nombre)
            FROM Jugador j
            LEFT JOIN j.equipo e
            WHERE (:texto IS NULL OR LOWER(j.nombre) LIKE LOWER(CONCAT('%', :texto, '%')))
              AND (:equipoId IS NULL OR e.id = :equipoId)
              AND (:posicion IS NULL OR j.posicion = :posicion)
              AND (:estado IS NULL OR j.estadoMercado = :estado)
            """,
			countQuery = """
            SELECT COUNT(j)
            FROM Jugador j
            WHERE (:texto IS NULL OR LOWER(j.nombre) LIKE LOWER(CONCAT('%', :texto, '%')))
              AND (:equipoId IS NULL OR j.equipo.id = :equipoId)
              AND (:posicion IS NULL OR j.posicion = :posicion)
              AND (:estado IS NULL OR j.estadoMercado = :estado)
            """)
	Page<JugadorListadoDto> buscarConFiltros(
			@Param("texto") String texto,
			@Param("equipoId") Long equipoId,
			@Param("posicion") Posicion posicion,
			@Param("estado") EstadoMercado estado,
			Pageable pageable);

	@Query("SELECT new com.example.p2proyectolibre.dto.JugadorListadoDto(" +
			"j.id, j.nombre, j.media, j.posicion, j.potencial, j.edad, j.valor, j.estadoMercado, e.id, e.nombre) " +
			"FROM Jugador j LEFT JOIN j.equipo e ORDER BY j.nombre")
	List<JugadorListadoDto> listarParaSelector();
}