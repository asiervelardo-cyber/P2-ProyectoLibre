package com.example.p2proyectolibre.dto;

import com.example.p2proyectolibre.modelo.EstadoMercado;
import com.example.p2proyectolibre.modelo.Posicion;

// Datos de un jugador para el listado, con el id y el nombre de su equipo.
// Se crea directamente en la consulta (SELECT new), por eso el orden de los campos
// tiene que ser el mismo que en el @Query.
public record JugadorListadoDto(
        Long id,
        String nombre,
        Integer media,
        Posicion posicion,
        Integer potencial,
        Integer edad,
        Long valor,
        EstadoMercado estadoMercado,
        Long equipoId,
        String equipoNombre
) {
}
