package com.example.p2proyectolibre.dto;

import com.example.p2proyectolibre.modelo.Formacion;

import java.time.LocalDate;

public record PlantillaListadoDto(
        Long id,
        String nombre,
        Formacion formacion,
        LocalDate fechaCreacion,
        Long totalJugadores,
        Long valorTotal
) {
}
