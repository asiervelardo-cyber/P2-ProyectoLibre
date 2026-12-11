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

// Consultas de jugadores
//
// CHECKLIST DE DEPURACIÓN
// - Falla al arrancar con un error de la consulta: mirar los nombres, en JPQL van los de
//   la clase y los atributos (Equipo, jugadores), no los de las tablas.
// - Cannot resolve constructor del DTO: el orden y los tipos del SELECT new tienen que ser
//   iguales que en el record.
// - Salen muchas SELECT seguidas (N+1): el listado tiene que sacar el DTO con LEFT JOIN.
// - La paginación cuenta mal: la countQuery tiene que tener los mismos filtros que la consulta.
public interface JugadorRepositorio extends JpaRepository<Jugador, Long> {
    @Query(value = """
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
    // Listado de jugadores con filtros opcionales: si un filtro llega null no se aplica.
    // La countQuery cuenta el total para saber cuántas páginas hay.
    Page<JugadorListadoDto> buscarConFiltros(
            @Param("texto") String texto,
            @Param("equipoId") Long equipoId,
            @Param("posicion") Posicion posicion,
            @Param("estado") EstadoMercado estado,
            Pageable pageable);

    @Query("""
            SELECT new com.example.p2proyectolibre.dto.JugadorListadoDto(
                j.id, j.nombre, j.media, j.posicion, j.potencial, j.edad,
                j.valor, j.estadoMercado, e.id, e.nombre)
            FROM Jugador j
            LEFT JOIN j.equipo e
            ORDER BY j.nombre
            """)
    // Todos los jugadores con su equipo, ordenados por nombre, para el formulario de plantillas
    List<JugadorListadoDto> listarParaSelector();
}
