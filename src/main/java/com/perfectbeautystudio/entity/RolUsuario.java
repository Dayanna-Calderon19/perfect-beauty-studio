package com.perfectbeautystudio.entity;

public enum RolUsuario {
    ADMIN("Administrador"),
    CLIENTE("Cliente");

    private final String etiqueta;

    RolUsuario(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
