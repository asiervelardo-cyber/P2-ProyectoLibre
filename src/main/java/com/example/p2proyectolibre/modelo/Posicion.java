package com.example.p2proyectolibre.modelo;

public enum Posicion {
    PORTERO("Portero"),
    DEFENSA_CENTRAL("Defensa central"),
    LATERAL_IZQUIERDO("Lateral izquierdo"),
    CARRILERO_IZQUIERDO("Carrilero izquierdo"),
    LATERAL_DERECHO("Lateral derecho"),
    CARRILERO_DERECHO("Carrilero derecho"),
    MEDIOCENTRO_DEFENSIVO("Mediocentro defensivo"),
    MEDIOCENTRO("Mediocentro"),
    MEDIOCENTRO_OFENSIVO("Mediocentro ofensivo"),
    MEDIOCENTRO_IZQUIERDO("Mediocentro izquierdo"),
    MEDIOCENTRO_DERECHO("Mediocentro derecho"),
    EXTREMO_IZQUIERDO("Extremo izquierdo"),
    EXTREMO_DERECHO("Extremo derecho"),
    DELANTERO("Delantero");

    private final String etiqueta;

    Posicion(String etiqueta) { this.etiqueta = etiqueta; }

    public String getEtiqueta() { return etiqueta; }
}
