package com.example.p2proyectolibre.dto;

import com.example.p2proyectolibre.modelo.Formacion;

import java.time.LocalDate;

// Datos de una plantilla para el listado, con el número de jugadores y el valor total ya calculados.
// Se crea directamente en la consulta (SELECT new), por eso el orden de los campos
// tiene que ser el mismo que en el @Query.
public record PlantillaListadoDto(
        Long id,
        String nombre,
        Formacion formacion,
        LocalDate fechaCreacion,
        Long totalJugadores,
        Long valorTotal
) {
}
