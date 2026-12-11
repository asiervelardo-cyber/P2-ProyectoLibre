package com.example.p2proyectolibre.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

// Tabla equipo. Un equipo tiene muchos jugadores.
//
// CHECKLIST DE DEPURACIÓN
// - No se crea la tabla o falta una columna: mirar @Entity y que ddl-auto esté en update.
// - Error con las claves foráneas al arrancar (MariaDB 10.4): hace falta el dialecto Legacy.
// - Un enum sale como número en la base de datos: le falta @Enumerated(EnumType.STRING).
@Entity
@Table(name = "equipo")
@Getter
@Setter
@NoArgsConstructor
public class Equipo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80, unique = true)
    private String nombre;

    private LocalDate fechaFundacion;

    @Column(length = 80)
    private String estadio;

    @Column(nullable = false, length = 80)
    private String liga;

    @Column(nullable = false, length = 80)
    private String pais;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private Formacion formacion;

    // Lado inverso de la relación: la clave foránea está en jugador (equipo_id).
    // El valor total no se guarda, se calcula en la consulta del repositorio.
    @OneToMany(mappedBy = "equipo")
    private Set<Jugador> jugadores = new HashSet<>();
}
