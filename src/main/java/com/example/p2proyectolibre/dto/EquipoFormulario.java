package com.example.p2proyectolibre.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// Datos del formulario de equipo con sus validaciones (DTO de entrada).
@Getter
@Setter
@NoArgsConstructor
public class EquipoFormulario {
    @NotBlank(message = "Escribe el nombre del equipo.")
    @Size(max = 80, message = "Máximo 80 caracteres.")
    private String nombre;

    @NotBlank(message = "Escribe la liga.")
    @Size(max = 80, message = "Máximo 80 caracteres.")
    private String liga;

    @NotBlank(message = "Escribe el país.")
    @Size(max = 80, message = "Máximo 80 caracteres.")
    private String pais;

    @Size(max = 80, message = "Máximo 80 caracteres.")
    private String estadio;

    @PastOrPresent(message = "La fecha de fundación no puede ser futura.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaFundacion;
}
