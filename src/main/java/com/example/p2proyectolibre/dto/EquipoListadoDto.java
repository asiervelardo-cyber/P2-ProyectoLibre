package com.example.p2proyectolibre.dto;

public record EquipoListadoDto(
        Long id,
        String nombre,
        Long valorTotal,
        Long totalJugadores,
        String liga,
        String pais
) {
}
