package com.example.p2proyectolibre.config;

import com.example.p2proyectolibre.dto.JugadorFormulario;
import com.example.p2proyectolibre.modelo.*;
import com.example.p2proyectolibre.repositorio.EquipoRepositorio;
import com.example.p2proyectolibre.repositorio.JugadorRepositorio;
import com.example.p2proyectolibre.repositorio.PlantillaRepositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Carga datos iniciales al arrancar la aplicación para poder probar desde el primer
 * minuto la paginación, la ordenación y el filtrado sin tener que insertar 30 filas a mano.
 *
 * ¿Por qué CommandLineRunner en lugar de data.sql?
 * Con spring.jpa.hibernate.ddl-auto=update, la base de datos conserva los registros entre
 * reinicios. Un script data.sql con INSERT fijos fallaría en el segundo arranque por
 * duplicar claves únicas. Comprobar count() == 0 hace que la precarga sea idempotente:
 * solo se ejecuta la primera vez que la tabla está vacía.
 */
@Component
public class DatosInicialesRunner implements CommandLineRunner {

    private final EquipoRepositorio equipoRepositorio;
    private final JugadorRepositorio jugadorRepositorio;
    private final PlantillaRepositorio plantillaRepositorio;

    public DatosInicialesRunner(EquipoRepositorio equipoRepositorio, JugadorRepositorio jugadorRepositorio, PlantillaRepositorio plantillaRepositorio) {
        this.equipoRepositorio = equipoRepositorio;
        this.jugadorRepositorio = jugadorRepositorio;
        this.plantillaRepositorio = plantillaRepositorio;
    }

    @Override
    @Transactional
    public void run(String... args) {

    }

    private Equipo crearEquipo(String nombre, String liga, String pais, String estadio, LocalDate fecha) {
        Equipo equipo = new Equipo();

        equipo.setNombre(nombre.trim());
        equipo.setLiga(liga.trim());
        equipo.setPais(pais.trim());
        equipo.setEstadio(estadio.trim());
        equipo.setFechaFundacion(fecha);
        return equipoRepositorio.save(equipo);
    }

    private Jugador crearJugador(String nombre, int edad, int media, int potencial, String altura, String seleccion, Posicion posicion, long valor, EstadoMercado estado, Equipo equipo) {
        Jugador jugador = new Jugador();
        jugador.setNombre(nombre);
        jugador.setEdad(edad);
        jugador.setMedia(media);
        jugador.setPotencial(potencial);
        jugador.setAltura(new BigDecimal(altura));
        jugador.setSeleccion(seleccion);
        jugador.setPosicion(posicion);
        jugador.setValor(valor);
        jugador.setEstadoMercado(estado);
        jugador.setEquipo(equipo);
        return jugadorRepositorio.save(jugador);
    }
}

