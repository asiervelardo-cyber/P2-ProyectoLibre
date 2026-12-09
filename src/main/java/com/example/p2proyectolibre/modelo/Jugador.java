package com.example.p2proyectolibre.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipo_id")
    private Equipo equipo;

    @ManyToMany(mappedBy = "jugadores")
    private Set<Plantilla> plantillas = new HashSet<>();
}
