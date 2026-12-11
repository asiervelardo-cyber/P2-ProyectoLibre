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

// Datos del formulario de plantilla con sus validaciones.
//
// CHECKLIST DE DEPURACIÓN
// - La validación no hace nada: en el controlador falta @Valid.
// - Un campo llega null: el name del input (th:field) tiene que llamarse igual que el atributo.
@Getter
@Setter
@NoArgsConstructor
public class PlantillaFormulario {
    @NotBlank(message = "Escribe el nombre de la plantilla.")
    @Size(max = 80, message = "Máximo 80 caracteres.")
    private String nombre;

    @NotNull(message = "Elige una formación.")
    private Formacion formacion;

    // Ids de los jugadores marcados en las casillas (puede ir vacía)
    private List<Long> jugadorIds = new ArrayList<>();
}
