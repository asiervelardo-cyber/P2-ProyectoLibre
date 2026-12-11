package com.example.p2proyectolibre.dto;

// Datos de un equipo para el listado, con el valor total y el número de jugadores ya calculados.
// Se crea directamente en la consulta (SELECT new), por eso el orden de los campos
// tiene que ser el mismo que en el @Query.
public record EquipoListadoDto(
        Long id,
        String nombre,
        Long valorTotal,
        Long totalJugadores,
        String liga,
        String pais
) {
}
