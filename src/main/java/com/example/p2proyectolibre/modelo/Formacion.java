package com.example.p2proyectolibre.modelo;

// Formaciones del FC 26. Cada uno tiene su etiqueta en español para enseñarla en la web.
public enum Formacion {
    F_3_1_4_2("3-1-4-2"),
    F_3_4_1_2("3-4-1-2"),
    F_3_4_2_1("3-4-2-1"),
    F_3_4_3("3-4-3"),
    F_3_4_3_PLANA("3-4-3 Plana"),
    F_3_5_2("3-5-2"),
    F_4_1_2_1_2("4-1-2-1-2"),
    F_4_1_2_1_2_CERRADA("4-1-2-1-2 Cerrada"),
    F_4_1_2_1_2_ABIERTA("4-1-2-1-2 Abierta"),
    F_4_1_3_2("4-1-3-2"),
    F_4_1_4_1("4-1-4-1"),
    F_4_2_2_2("4-2-2-2"),
    F_4_2_3_1("4-2-3-1"),
    F_4_2_3_1_CERRADA("4-2-3-1 Cerrada"),
    F_4_2_3_1_ABIERTA("4-2-3-1 Abierta"),
    F_4_2_4("4-2-4"),
    F_4_3_1_2("4-3-1-2"),
    F_4_3_2_1("4-3-2-1"),
    F_4_3_3_ATAQUE("4-3-3 Ataque"),
    F_4_3_3_DEFENSA("4-3-3 Defensa"),
    F_4_3_3_PLANA("4-3-3 Plana"),
    F_4_3_3_CONTENCION("4-3-3 Contención"),
    F_4_4_1_1_MEDIO("4-4-1-1 Mediocampo"),
    F_4_4_2_PLANA("4-4-2 Plana"),
    F_4_4_2_CONTENCION("4-4-2 Contención"),
    F_4_5_1_ATAQUE("4-5-1 Ataque"),
    F_4_5_1_PLANA("4-5-1 Plana"),
    F_5_2_1_2("5-2-1-2"),
    F_5_3_2("5-3-2"),
    F_5_3_2_CONTENCION("5-3-2 Contención"),
    F_5_4_1_PLANA("5-4-1 Plana");

    private final String etiqueta;

    Formacion(String etiqueta) { this.etiqueta = etiqueta; }

    // Devuelve el texto para la vista
    public String getEtiqueta() { return etiqueta; }
}
