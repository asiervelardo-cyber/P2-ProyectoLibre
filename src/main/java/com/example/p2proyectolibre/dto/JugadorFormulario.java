package com.example.p2proyectolibre.dto;

import com.example.p2proyectolibre.modelo.EstadoMercado;
import com.example.p2proyectolibre.modelo.Posicion;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

// Datos del formulario de jugador (crear y editar) con sus validaciones.
//
// CHECKLIST DE DEPURACIÓN
// - La validación no hace nada: en el controlador falta @Valid.
// - Un campo llega null: el name del input (th:field) tiene que llamarse igual que el atributo.
// - El error de un @AssertTrue no sale: en la vista va con el nombre sin "is" (potencialValido).
@Getter
@Setter
@NoArgsConstructor
public class JugadorFormulario {
    @NotBlank(message = "Escribe el nombre del jugador.")
    @Size(max = 80, message = "Máximo 80 caracteres.")
    private String nombre;

    @NotNull(message = "Escribe la edad.")
    @Min(value = 15, message = "La edad mínima es 15.")
    @Max(value = 45, message = "La edad máxima es 45.")
    private Integer edad;

    @NotNull(message = "Escribe la media.")
    @Min(value = 1, message = "La media va de 1 a 99.")
    @Max(value = 99, message = "La media va de 1 a 99.")
    private Integer media;

    @NotNull(message = "Escribe el potencial.")
    @Min(value = 1, message = "El potencial va de 1 a 99.")
    @Max(value = 99, message = "El potencial va de 1 a 99.")
    private Integer potencial;

    @NotNull(message = "Escribe la altura.")
    @DecimalMin(value = "1.30", message = "La altura mínima es 1.30 m.")
    @DecimalMax(value = "3.00", message = "La altura máxima es 3.00 m.")
    @Digits(integer = 1, fraction = 2, message = "Usa el formato 1.85.")
    private BigDecimal altura;

    @NotBlank(message = "Escribe la selección.")
    @Size(max = 80, message = "Máximo 80 caracteres.")
    private String seleccion;

    @NotNull(message = "Elige una posición.")
    private Posicion posicion;

    @NotNull(message = "Escribe el valor de mercado.")
    @PositiveOrZero(message = "El valor no puede ser negativo.")
    private Long valor;

    @NotNull(message = "Elige el estado de mercado.")
    private EstadoMercado estadoMercado;

    private Long equipoId;

    // El potencial no puede ser menor que la media
    @AssertTrue(message = "El potencial no puede ser menor que la media.")
    public boolean isPotencialValido() {
        return media == null || potencial == null || potencial >= media;
    }

    // Si es agente libre no puede tener equipo, y si no tiene equipo tiene que ser agente libre
    @AssertTrue(message = "Un agente libre no puede tener equipo, y sin equipo tiene que ser agente libre.")
    public boolean isEstadoCoherente() {
        if (estadoMercado == null) {
            return true;
        }
        boolean esLibre = estadoMercado == EstadoMercado.AGENTE_LIBRE;
        boolean sinEquipo = equipoId == null;
        return esLibre == sinEquipo;
    }
}
