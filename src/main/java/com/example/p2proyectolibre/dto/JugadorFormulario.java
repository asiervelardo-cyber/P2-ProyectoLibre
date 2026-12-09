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

/**
 * DTO de entrada del formulario de alta y edición de jugadores.
 * El equipo llega como id (equipoId): el servicio busca la entidad Equipo.
 * Si equipoId es null, el jugador es agente libre.
 */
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

    // En metros, por ejemplo 1.85. Encaja con la columna decimal(3,2).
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

    // Valor de mercado en euros.
    @NotNull(message = "Escribe el valor de mercado.")
    @PositiveOrZero(message = "El valor no puede ser negativo.")
    private Long valor;

    @NotNull(message = "Elige el estado de mercado.")
    private EstadoMercado estadoMercado;

    // Puede quedar vacío: agente libre.
    private Long equipoId;

    // Regla del modo Carrera: el potencial nunca es menor que la media.
    @AssertTrue(message = "El potencial no puede ser menor que la media.")
    public boolean isPotencialValido() {
        return media == null || potencial == null || potencial >= media;
    }

    // Un agente libre no tiene equipo, y un jugador con equipo no puede ser agente libre.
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
