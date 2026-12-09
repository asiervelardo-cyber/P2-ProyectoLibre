package com.example.p2proyectolibre.dto;

import com.example.p2proyectolibre.modelo.Formacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO de entrada del formulario de plantillas.
 * La fecha de creación no viene del formulario: la pone el servicio.
 */
@Getter
@Setter
@NoArgsConstructor
public class PlantillaFormulario {

    @NotBlank(message = "Escribe el nombre de la plantilla.")
    @Size(max = 80, message = "Máximo 80 caracteres.")
    private String nombre;

    @NotNull(message = "Elige una formación.")
    private Formacion formacion;

    // Ids de los jugadores marcados en el formulario (relación N:M).
    private List<Long> jugadorIds = new ArrayList<>();
}