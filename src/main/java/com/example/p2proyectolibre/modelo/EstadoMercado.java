package com.example.p2proyectolibre.modelo;

public enum EstadoMercado {
    AGENTE_LIBRE("Agente libre"),
    PERTENECE_CLUB("Pertenece a un club"),
    CEDIDO("Está cedido a un club");

    private final String etiqueta;

    EstadoMercado(String etiqueta) { this.etiqueta = etiqueta; }

    public String getEtiqueta() { return etiqueta; }
}
