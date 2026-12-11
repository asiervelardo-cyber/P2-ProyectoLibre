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

// Consultas de jugadores. Patrón Repositorio: Spring Data JPA crea la implementación.
// Pila de acceso a datos: Spring Data JPA -> Hibernate (JPA) -> JDBC (driver de MariaDB).
// Uso dos estrategias: @Query JPQL con proyección a DTO (aquí) y consultas derivadas por el
// nombre del método (findAllByOrderByNombreAsc y existsByNombreIgnoreCase en los otros).
//
// CHECKLIST DE DEPURACIÓN (comprobado con show-sql=true)
// - Al cargar /jugadores solo salen 2 consultas para la tabla:
//     select j.id, j.nombre, ..., e.id, e.nombre from jugador j
//       left join equipo e on e.id=j.equipo_id where (...) order by j.media desc limit ?
//     select count(j.id) from jugador j where (...)
//   más 1 SELECT de equipos para el desplegable. No hay una consulta por jugador: sin N+1.
// - El DTO ya trae el nombre del equipo, así que la vista no toca la relación LAZY y con
//   open-in-view=false no salta LazyInitializationException.
// - Al crear un jugador sale el INSERT y al volver al listado ya aparece.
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
