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
// Sin CascadeType.REMOVE en jugadores: así es la base de datos la que impide borrar
// un equipo que todavía tiene jugadores.
//
// CHECKLIST DE DEPURACIÓN (comprobado)
// - Las tablas se crean con ddl-auto=update y existe la clave foránea jugador.equipo_id:
//   al borrar un equipo con jugadores MariaDB da el error 1451 (foreign key constraint fails).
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
