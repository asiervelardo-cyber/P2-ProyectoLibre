package com.example.p2proyectolibre.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

// Tabla jugador.
//
// CHECKLIST DE DEPURACIÓN (comprobado)
// - El equipo es LAZY y en el listado no sale una consulta de equipo por cada jugador:
//   se usa el DTO con LEFT JOIN y es una sola consulta.
@Entity
@Table(name = "jugador")
@Getter
@Setter
@NoArgsConstructor
public class Jugador {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false)
    private int edad;

    @Column(nullable = false)
    private int media;

    @Column(nullable = false)
    private int potencial;

    // BigDecimal para que la altura se guarde exacta (1.85), con 3 cifras y 2 decimales
    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal altura;

    @Column(nullable = false, length = 80)
    private String seleccion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 80)
    private Posicion posicion;

    @Column(nullable = false)
    private Long valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 80)
    private EstadoMercado estadoMercado;

    // Muchos jugadores en un equipo. LAZY para que no cargue el equipo si no hace falta,
    // y puede ser null (agente libre).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipo_id")
    private Equipo equipo;

    // Lado inverso: la relación la lleva Plantilla
    @ManyToMany(mappedBy = "jugadores")
    private Set<Plantilla> plantillas = new HashSet<>();
}
