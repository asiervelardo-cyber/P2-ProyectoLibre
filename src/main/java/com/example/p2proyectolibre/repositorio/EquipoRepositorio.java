package com.example.p2proyectolibre.repositorio;

import com.example.p2proyectolibre.dto.EquipoListadoDto;
import com.example.p2proyectolibre.modelo.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

// Consultas de equipos
//
// CHECKLIST DE DEPURACIÓN
// - Falla al arrancar con un error de la consulta: mirar los nombres, en JPQL van los de
//   la clase y los atributos (Equipo, jugadores), no los de las tablas.
// - Cannot resolve constructor del DTO: el orden y los tipos del SELECT new tienen que ser
//   iguales que en el record.
// - Salen muchas SELECT seguidas (N+1): el listado tiene que sacar el DTO con LEFT JOIN.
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
