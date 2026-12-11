package com.example.p2proyectolibre.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

// Tabla plantilla. Una plantilla tiene muchos jugadores y un jugador puede estar en muchas.
//
// CHECKLIST DE DEPURACIÓN
// - No se crea la tabla o falta una columna: mirar @Entity y que ddl-auto esté en update.
// - Error con las claves foráneas al arrancar (MariaDB 10.4): hace falta el dialecto Legacy.
// - Un enum sale como número en la base de datos: le falta @Enumerated(EnumType.STRING).
@Entity
@Table(name = "plantilla")
@Getter
@Setter
@NoArgsConstructor
public class Plantilla {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false)
    private LocalDate fechaCreacion;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private Formacion formacion;

    @ManyToMany
    @JoinTable(
            name = "plantilla_jugador",
            joinColumns = @JoinColumn(name = "plantilla_id"),
            inverseJoinColumns = @JoinColumn(name = "jugador_id")
    )
    // Relación muchos a muchos con la tabla intermedia plantilla_jugador.
    // Plantilla es la dueña, así que se cambia desde aquí.
    private Set<Jugador> jugadores = new HashSet<>();
}
