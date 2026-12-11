package com.example.p2proyectolibre.repositorio;

import com.example.p2proyectolibre.dto.PlantillaListadoDto;
import com.example.p2proyectolibre.modelo.Plantilla;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

// Consultas de plantillas
//
// CHECKLIST DE DEPURACIÓN
// - Falla al arrancar con un error de la consulta: mirar los nombres, en JPQL van los de
//   la clase y los atributos (Equipo, jugadores), no los de las tablas.
// - Cannot resolve constructor del DTO: el orden y los tipos del SELECT new tienen que ser
//   iguales que en el record.
// - Salen muchas SELECT seguidas (N+1): el listado tiene que sacar el DTO con LEFT JOIN.
public interface PlantillaRepositorio extends JpaRepository<Plantilla, Long> {
    @Query("""
            SELECT new com.example.p2proyectolibre.dto.PlantillaListadoDto(
                p.id, p.nombre, p.formacion, p.fechaCreacion, COUNT(j.id), SUM(j.valor))
            FROM Plantilla p
            LEFT JOIN p.jugadores j
            GROUP BY p.id, p.nombre, p.formacion, p.fechaCreacion
            ORDER BY p.nombre
            """)
    // Plantillas con el número de jugadores y la suma de su valor. LEFT JOIN para que
    // salgan también las plantillas vacías.
    List<PlantillaListadoDto> listarConTotales();

    // Todas las plantillas ordenadas por nombre
    List<Plantilla> findAllByOrderByNombreAsc();

    // true si ya existe una plantilla con ese nombre
    boolean existsByNombreIgnoreCase(String nombre);
}
