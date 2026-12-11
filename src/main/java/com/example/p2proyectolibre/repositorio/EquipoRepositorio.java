package com.example.p2proyectolibre.repositorio;

import com.example.p2proyectolibre.dto.EquipoListadoDto;
import com.example.p2proyectolibre.modelo.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

// Consultas de equipos. Patrón Repositorio: Spring Data JPA crea la implementación.
// Aquí hay consultas derivadas (Spring las saca del nombre del método) y una @Query JPQL con DTO.
//
// CHECKLIST DE DEPURACIÓN (comprobado con show-sql=true)
// - /equipos hace una sola consulta:
//     select e.id, e.nombre, sum(j.valor), count(j.id), e.liga, e.pais from equipo e
//       left join jugador j on e.id=j.equipo_id group by e.id, e.nombre, e.liga, e.pais order by e.nombre
// - findAllByOrderByNombreAsc(): select ... from equipo order by nombre (al cargar los select).
public interface EquipoRepositorio extends JpaRepository<Equipo, Long> {
    @Query("""
            SELECT new com.example.p2proyectolibre.dto.EquipoListadoDto(
                e.id, e.nombre, SUM(j.valor), COUNT(j.id), e.liga, e.pais)
            FROM Equipo e
            LEFT JOIN e.jugadores j
            GROUP BY e.id, e.nombre, e.liga, e.pais
            ORDER BY e.nombre
            """)
    // Equipos con la suma del valor y el número de jugadores. LEFT JOIN para que salgan
    // también los equipos sin jugadores (con valor null, que en la vista sale como 0).
    List<EquipoListadoDto> listarConTotales();

    // Todos los equipos ordenados por nombre
    List<Equipo> findAllByOrderByNombreAsc();

    // true si ya existe un equipo con ese nombre
    boolean existsByNombreIgnoreCase(String nombre);
}
