package com.example.p2proyectolibre.dto;

import com.example.p2proyectolibre.modelo.EstadoMercado;
import com.example.p2proyectolibre.modelo.Posicion;
import org.thymeleaf.util.EscapedAttributeUtils;

public record JugadorListadoDto (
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
){
}
