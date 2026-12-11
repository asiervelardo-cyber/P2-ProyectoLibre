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
        // Precarga idempotente: si ya hay equipos, no se vuelve a insertar nada.
        if (equipoRepositorio.count() > 0) {
            return;
        }

        // ===== EQUIPOS =====
        Equipo madrid = crearEquipo("Real Madrid", "LALIGA EA SPORTS", "España",
                "Santiago Bernabéu", LocalDate.of(1902, 3, 6));
        Equipo barcelona = crearEquipo("FC Barcelona", "LALIGA EA SPORTS", "España",
                "Spotify Camp Nou", LocalDate.of(1899, 11, 29));
        Equipo psg = crearEquipo("Paris Saint-Germain", "Ligue 1", "Francia",
                "Parc des Princes", LocalDate.of(1970, 8, 12));
        Equipo como = crearEquipo("Como 1907", "Serie A", "Italia",
                "Giuseppe Sinigaglia", LocalDate.of(1907, 5, 30));
        Equipo betis = crearEquipo("Real Betis", "LALIGA EA SPORTS", "España",
                "Benito Villamarín", LocalDate.of(1907, 9, 12));
        Equipo dortmund = crearEquipo("Borussia Dortmund", "Bundesliga", "Alemania",
                "Signal Iduna Park", LocalDate.of(1909, 12, 19));
        // Equipo sin jugadores: para probar un borrado correcto (sin 409).
        crearEquipo("Sevilla FC", "LALIGA EA SPORTS", "España",
                "Ramón Sánchez-Pizjuán", LocalDate.of(1890, 1, 25));

        // ===== REAL MADRID (Arsenal 2-4 Real Madrid, 9/12/2026) =====
        Jugador courtois = crearJugador("Thibaut Courtois", 34, 88, 88, "1.99", "Bélgica", Posicion.PORTERO, 20_000_000L, EstadoMercado.PERTENECE_CLUB, madrid);
        Jugador valverde = crearJugador("Federico Valverde", 28, 89, 89, "1.82", "Uruguay", Posicion.LATERAL_DERECHO, 120_000_000L, EstadoMercado.PERTENECE_CLUB, madrid);
        Jugador konate = crearJugador("Ibrahima Konaté", 27, 85, 86, "1.94", "Francia", Posicion.DEFENSA_CENTRAL, 55_000_000L, EstadoMercado.PERTENECE_CLUB, madrid);
        Jugador huijsen = crearJugador("Dean Huijsen", 21, 83, 88, "1.97", "España", Posicion.DEFENSA_CENTRAL, 70_000_000L, EstadoMercado.PERTENECE_CLUB, madrid);
        Jugador cucurella = crearJugador("Marc Cucurella", 28, 85, 85, "1.72", "España", Posicion.LATERAL_IZQUIERDO, 50_000_000L, EstadoMercado.PERTENECE_CLUB, madrid);
        Jugador tchouameni = crearJugador("Aurélien Tchouaméni", 26, 86, 88, "1.87", "Francia", Posicion.MEDIOCENTRO_DEFENSIVO, 75_000_000L, EstadoMercado.PERTENECE_CLUB, madrid);
        Jugador camavinga = crearJugador("Eduardo Camavinga", 24, 84, 88, "1.82", "Francia", Posicion.MEDIOCENTRO, 60_000_000L, EstadoMercado.PERTENECE_CLUB, madrid);
        Jugador guler = crearJugador("Arda Güler", 21, 84, 90, "1.75", "Turquía", Posicion.MEDIOCENTRO_OFENSIVO, 80_000_000L, EstadoMercado.PERTENECE_CLUB, madrid);
        Jugador diomande = crearJugador("Yan Diomande", 20, 80, 89, "1.78", "Costa de Marfil", Posicion.EXTREMO_DERECHO, 60_000_000L, EstadoMercado.PERTENECE_CLUB, madrid);
        Jugador bellingham = crearJugador("Jude Bellingham", 23, 90, 92, "1.86", "Inglaterra", Posicion.MEDIOCENTRO_OFENSIVO, 160_000_000L, EstadoMercado.PERTENECE_CLUB, madrid);
        Jugador mbappe = crearJugador("Kylian Mbappé", 27, 91, 92, "1.78", "Francia", Posicion.DELANTERO, 170_000_000L, EstadoMercado.PERTENECE_CLUB, madrid);

        // ===== FC BARCELONA (Barcelona 2-1 Manchester City, 8/12/2026) =====
        Jugador joanGarcia = crearJugador("Joan García", 25, 85, 88, "1.94", "España", Posicion.PORTERO, 40_000_000L, EstadoMercado.PERTENECE_CLUB, barcelona);
        Jugador kounde = crearJugador("Jules Koundé", 28, 86, 86, "1.80", "Francia", Posicion.LATERAL_DERECHO, 50_000_000L, EstadoMercado.PERTENECE_CLUB, barcelona);
        Jugador cubarsi = crearJugador("Pau Cubarsí", 19, 84, 91, "1.84", "España", Posicion.DEFENSA_CENTRAL, 90_000_000L, EstadoMercado.PERTENECE_CLUB, barcelona);
        Jugador ericGarcia = crearJugador("Eric García", 25, 81, 83, "1.82", "España", Posicion.DEFENSA_CENTRAL, 30_000_000L, EstadoMercado.PERTENECE_CLUB, barcelona);
        Jugador gerardMartin = crearJugador("Gerard Martín", 24, 78, 82, "1.85", "España", Posicion.LATERAL_IZQUIERDO, 20_000_000L, EstadoMercado.PERTENECE_CLUB, barcelona);
        Jugador fermin = crearJugador("Fermín López", 23, 84, 88, "1.72", "España", Posicion.MEDIOCENTRO_OFENSIVO, 70_000_000L, EstadoMercado.PERTENECE_CLUB, barcelona);
        Jugador rodri = crearJugador("Rodri", 30, 89, 89, "1.91", "España", Posicion.MEDIOCENTRO_DEFENSIVO, 60_000_000L, EstadoMercado.PERTENECE_CLUB, barcelona);
        Jugador olmo = crearJugador("Dani Olmo", 28, 85, 85, "1.79", "España", Posicion.MEDIOCENTRO, 50_000_000L, EstadoMercado.PERTENECE_CLUB, barcelona);
        Jugador adeyemi = crearJugador("Karim Adeyemi", 24, 82, 85, "1.80", "Alemania", Posicion.EXTREMO_DERECHO, 45_000_000L, EstadoMercado.PERTENECE_CLUB, barcelona);
        Jugador raphinha = crearJugador("Raphinha", 29, 88, 88, "1.76", "Brasil", Posicion.DELANTERO, 70_000_000L, EstadoMercado.PERTENECE_CLUB, barcelona);
        Jugador gordon = crearJugador("Anthony Gordon", 25, 84, 86, "1.82", "Inglaterra", Posicion.EXTREMO_IZQUIERDO, 65_000_000L, EstadoMercado.PERTENECE_CLUB, barcelona);

        // ===== PARIS SAINT-GERMAIN (Aston Villa 1-1 PSG, 8/12/2026) =====
        Jugador safonov = crearJugador("Matvey Safonov", 27, 82, 84, "1.92", "Rusia", Posicion.PORTERO, 20_000_000L, EstadoMercado.PERTENECE_CLUB, psg);
        Jugador hakimi = crearJugador("Achraf Hakimi", 28, 88, 88, "1.81", "Marruecos", Posicion.LATERAL_DERECHO, 70_000_000L, EstadoMercado.PERTENECE_CLUB, psg);
        Jugador zabarnyi = crearJugador("Illia Zabarnyi", 24, 83, 86, "1.89", "Ucrania", Posicion.DEFENSA_CENTRAL, 55_000_000L, EstadoMercado.PERTENECE_CLUB, psg);
        Jugador pacho = crearJugador("Willian Pacho", 25, 85, 87, "1.87", "Ecuador", Posicion.DEFENSA_CENTRAL, 65_000_000L, EstadoMercado.PERTENECE_CLUB, psg);
        Jugador nunoMendes = crearJugador("Nuno Mendes", 24, 87, 89, "1.76", "Portugal", Posicion.LATERAL_IZQUIERDO, 80_000_000L, EstadoMercado.PERTENECE_CLUB, psg);
        Jugador zaireEmery = crearJugador("Warren Zaïre-Emery", 20, 82, 89, "1.78", "Francia", Posicion.MEDIOCENTRO, 60_000_000L, EstadoMercado.PERTENECE_CLUB, psg);
        Jugador vitinha = crearJugador("Vitinha", 26, 89, 89, "1.72", "Portugal", Posicion.MEDIOCENTRO, 110_000_000L, EstadoMercado.PERTENECE_CLUB, psg);
        Jugador joaoNeves = crearJugador("João Neves", 22, 87, 91, "1.74", "Portugal", Posicion.MEDIOCENTRO, 120_000_000L, EstadoMercado.PERTENECE_CLUB, psg);
        Jugador akliouche = crearJugador("Maghnes Akliouche", 24, 81, 85, "1.80", "Francia", Posicion.EXTREMO_DERECHO, 40_000_000L, EstadoMercado.PERTENECE_CLUB, psg);
        Jugador dembele = crearJugador("Ousmane Dembélé", 29, 89, 89, "1.78", "Francia", Posicion.DELANTERO, 80_000_000L, EstadoMercado.PERTENECE_CLUB, psg);
        Jugador mayulu = crearJugador("Senny Mayulu", 20, 77, 86, "1.82", "Francia", Posicion.EXTREMO_IZQUIERDO, 25_000_000L, EstadoMercado.PERTENECE_CLUB, psg);

        // ===== COMO 1907 (Real Betis 0-0 Como, 9/12/2026) =====
        Jugador butez = crearJugador("Jean Butez", 31, 80, 80, "1.88", "Francia", Posicion.PORTERO, 10_000_000L, EstadoMercado.PERTENECE_CLUB, como);
        Jugador yanCouto = crearJugador("Yan Couto", 24, 80, 84, "1.68", "Brasil", Posicion.LATERAL_DERECHO, 25_000_000L, EstadoMercado.PERTENECE_CLUB, como);
        Jugador kempf = crearJugador("Marc-Oliver Kempf", 31, 78, 78, "1.86", "Alemania", Posicion.DEFENSA_CENTRAL, 5_000_000L, EstadoMercado.PERTENECE_CLUB, como);
        Jugador jacoboRamon = crearJugador("Jacobo Ramón", 21, 79, 86, "1.97", "España", Posicion.DEFENSA_CENTRAL, 25_000_000L, EstadoMercado.PERTENECE_CLUB, como);
        Jugador alexValle = crearJugador("Álex Valle", 22, 79, 84, "1.79", "España", Posicion.LATERAL_IZQUIERDO, 20_000_000L, EstadoMercado.PERTENECE_CLUB, como);
        Jugador chalobah = crearJugador("Trevoh Chalobah", 27, 81, 82, "1.90", "Inglaterra", Posicion.MEDIOCENTRO_DEFENSIVO, 25_000_000L, EstadoMercado.PERTENECE_CLUB, como);
        Jugador perrone = crearJugador("Máximo Perrone", 23, 81, 86, "1.76", "Argentina", Posicion.MEDIOCENTRO_DEFENSIVO, 35_000_000L, EstadoMercado.PERTENECE_CLUB, como);
        Jugador caqueret = crearJugador("Maxence Caqueret", 26, 80, 82, "1.74", "Francia", Posicion.MEDIOCENTRO_OFENSIVO, 20_000_000L, EstadoMercado.PERTENECE_CLUB, como);
        Jugador nicoPaz = crearJugador("Nico Paz", 22, 85, 90, "1.86", "Argentina", Posicion.MEDIOCENTRO_OFENSIVO, 70_000_000L, EstadoMercado.PERTENECE_CLUB, como);
        Jugador daCunha = crearJugador("Lucas Da Cunha", 25, 79, 81, "1.81", "Francia", Posicion.MEDIOCENTRO_OFENSIVO, 15_000_000L, EstadoMercado.PERTENECE_CLUB, como);
        Jugador diao = crearJugador("Assane Diao", 21, 79, 86, "1.80", "Senegal", Posicion.DELANTERO, 30_000_000L, EstadoMercado.PERTENECE_CLUB, como);

        // ===== REAL BETIS (Real Betis 0-0 Como, 9/12/2026) =====
        Jugador valles = crearJugador("Álvaro Vallés", 29, 79, 79, "1.86", "España", Posicion.PORTERO, 6_000_000L, EstadoMercado.PERTENECE_CLUB, betis);
        Jugador ruibal = crearJugador("Aitor Ruibal", 30, 77, 77, "1.76", "España", Posicion.LATERAL_DERECHO, 5_000_000L, EstadoMercado.PERTENECE_CLUB, betis);
        Jugador llorente = crearJugador("Diego Llorente", 33, 78, 78, "1.86", "España", Posicion.DEFENSA_CENTRAL, 3_000_000L, EstadoMercado.PERTENECE_CLUB, betis);
        Jugador natan = crearJugador("Natan", 25, 80, 83, "1.88", "Brasil", Posicion.DEFENSA_CENTRAL, 20_000_000L, EstadoMercado.PERTENECE_CLUB, betis);
        Jugador franGarcia = crearJugador("Fran García", 27, 80, 81, "1.69", "España", Posicion.LATERAL_IZQUIERDO, 15_000_000L, EstadoMercado.PERTENECE_CLUB, betis);
        Jugador bernal = crearJugador("Facundo Bernal", 23, 77, 83, "1.80", "Uruguay", Posicion.MEDIOCENTRO_DEFENSIVO, 15_000_000L, EstadoMercado.PERTENECE_CLUB, betis);
        Jugador ceballos = crearJugador("Dani Ceballos", 30, 81, 81, "1.79", "España", Posicion.MEDIOCENTRO, 10_000_000L, EstadoMercado.PERTENECE_CLUB, betis);
        Jugador antony = crearJugador("Antony", 26, 81, 82, "1.72", "Brasil", Posicion.EXTREMO_DERECHO, 25_000_000L, EstadoMercado.PERTENECE_CLUB, betis);
        Jugador isco = crearJugador("Isco", 34, 81, 81, "1.76", "España", Posicion.MEDIOCENTRO_OFENSIVO, 4_000_000L, EstadoMercado.PERTENECE_CLUB, betis);
        Jugador abde = crearJugador("Abde Ezzalzouli", 25, 81, 83, "1.70", "Marruecos", Posicion.EXTREMO_IZQUIERDO, 25_000_000L, EstadoMercado.PERTENECE_CLUB, betis);
        Jugador parrott = crearJugador("Troy Parrott", 24, 78, 81, "1.85", "Irlanda", Posicion.DELANTERO, 15_000_000L, EstadoMercado.PERTENECE_CLUB, betis);

        // ===== BORUSSIA DORTMUND (Dortmund 2-1 Inter, 9/12/2026) =====
        Jugador kobel = crearJugador("Gregor Kobel", 29, 86, 86, "1.94", "Suiza", Posicion.PORTERO, 35_000_000L, EstadoMercado.PERTENECE_CLUB, dortmund);
        Jugador gadou = crearJugador("Joane Gadou", 19, 76, 87, "1.97", "Francia", Posicion.DEFENSA_CENTRAL, 25_000_000L, EstadoMercado.PERTENECE_CLUB, dortmund);
        Jugador mane = crearJugador("Filippo Mané", 21, 76, 84, "1.85", "Italia", Posicion.DEFENSA_CENTRAL, 15_000_000L, EstadoMercado.PERTENECE_CLUB, dortmund);
        Jugador schlotterbeck = crearJugador("Nico Schlotterbeck", 27, 85, 86, "1.91", "Alemania", Posicion.DEFENSA_CENTRAL, 50_000_000L, EstadoMercado.PERTENECE_CLUB, dortmund);
        Jugador ryerson = crearJugador("Julian Ryerson", 29, 79, 79, "1.83", "Noruega", Posicion.CARRILERO_DERECHO, 12_000_000L, EstadoMercado.PERTENECE_CLUB, dortmund);
        Jugador nmecha = crearJugador("Felix Nmecha", 26, 82, 84, "1.90", "Alemania", Posicion.MEDIOCENTRO, 40_000_000L, EstadoMercado.PERTENECE_CLUB, dortmund);
        Jugador veerman = crearJugador("Joey Veerman", 28, 80, 80, "1.84", "Países Bajos", Posicion.MEDIOCENTRO, 20_000_000L, EstadoMercado.PERTENECE_CLUB, dortmund);
        Jugador bensebaini = crearJugador("Ramy Bensebaini", 31, 78, 78, "1.87", "Argelia", Posicion.CARRILERO_IZQUIERDO, 5_000_000L, EstadoMercado.PERTENECE_CLUB, dortmund);
        Jugador nwaneri = crearJugador("Ethan Nwaneri", 19, 81, 89, "1.76", "Inglaterra", Posicion.MEDIOCENTRO_OFENSIVO, 55_000_000L, EstadoMercado.PERTENECE_CLUB, dortmund);
        Jugador chukwuemeka = crearJugador("Carney Chukwuemeka", 23, 78, 83, "1.87", "Austria", Posicion.MEDIOCENTRO_OFENSIVO, 25_000_000L, EstadoMercado.PERTENECE_CLUB, dortmund);
        Jugador guirassy = crearJugador("Serhou Guirassy", 30, 85, 85, "1.87", "Guinea", Posicion.DELANTERO, 40_000_000L, EstadoMercado.PERTENECE_CLUB, dortmund);

        // ===== AGENTES LIBRES (inventados): sin equipo =====
        crearJugador("Iván Robledo", 29, 74, 74, "1.83", "España", Posicion.MEDIOCENTRO, 3_000_000L, EstadoMercado.AGENTE_LIBRE, null);
        crearJugador("Luca Ferraro", 19, 66, 84, "1.80", "Italia", Posicion.EXTREMO_DERECHO, 2_500_000L, EstadoMercado.AGENTE_LIBRE, null);

        // ===== PLANTILLAS =====
        crearPlantilla("Mi modo Carrera", Formacion.F_4_3_3_ATAQUE,
                joanGarcia, hakimi, cubarsi, pacho, nunoMendes,
                vitinha, joaoNeves, bellingham, diomande, mbappe, nicoPaz);
        crearPlantilla("Jóvenes promesas", Formacion.F_4_2_3_1,
                gadou, cubarsi, huijsen, zaireEmery, guler, nwaneri, diomande, mayulu, diao);
        // Plantilla sin jugadores.
        crearPlantilla("Plantilla nueva", Formacion.F_4_4_2_PLANA);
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

    private Plantilla crearPlantilla(String nombre, Formacion formacion, Jugador... jugadores) {
        Plantilla plantilla = new Plantilla();
        plantilla.setNombre(nombre);
        plantilla.setFormacion(formacion);
        plantilla.setFechaCreacion(LocalDate.now());
        for (Jugador jugador : jugadores) {
            plantilla.getJugadores().add(jugador);
        }
        return plantillaRepositorio.save(plantilla);
    }
}

