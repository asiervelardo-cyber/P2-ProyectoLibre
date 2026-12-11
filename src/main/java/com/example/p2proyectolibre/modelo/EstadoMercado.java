package com.example.p2proyectolibre.modelo;

// Estados de mercado de un jugador. Cada uno tiene su etiqueta en español para enseñarla en la web.
public enum EstadoMercado {
    AGENTE_LIBRE("Agente libre"),
    PERTENECE_CLUB("Pertenece a un club"),
    CEDIDO("Está cedido a un club");

    private final String etiqueta;

    EstadoMercado(String etiqueta) { this.etiqueta = etiqueta; }

    // Devuelve el texto para la vista
    public String getEtiqueta() { return etiqueta; }
}
