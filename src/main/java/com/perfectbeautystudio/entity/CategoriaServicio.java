package com.perfectbeautystudio.entity;

public enum CategoriaServicio {
    CORTE_PEINADO("Corte & Peinado", "Tijeras y estilismo profesional", "scissors"),
    MAQUILLAJE("Maquillaje", "Luces radiante en tus momentos más importantes", "sparkles"),
    COLORACION("Coloración", "Técnicas avanzadas y tonos que realzan tu belleza", "palette"),
    SPA_TRATAMIENTOS("Spa & tratamientos", "Relájate y renueva tu piel con tratamientos faciales y corporales", "flower");

    private final String nombreVisible;
    private final String descripcion;
    private final String icono;

    CategoriaServicio(String nombreVisible, String descripcion, String icono) {
        this.nombreVisible = nombreVisible;
        this.descripcion = descripcion;
        this.icono = icono;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getIcono() {
        return icono;
    }
}
