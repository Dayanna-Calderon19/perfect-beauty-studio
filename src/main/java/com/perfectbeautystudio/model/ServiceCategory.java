package com.perfectbeautystudio.model;

public enum ServiceCategory {
    CORTE_PEINADO("Corte & Peinado", "Tijeras y estilismo profesional", "scissors"),
    MAQUILLAJE("Maquillaje", "Luces radiante en tus momentos más importantes", "sparkles"),
    COLORACION("Coloración", "Técnicas avanzadas y tonos que realzan tu belleza", "palette"),
    SPA_TRATAMIENTOS("Spa & tratamientos", "Relájate y renueva tu piel con tratamientos faciales y corporales", "flower");

    private final String displayName;
    private final String description;
    private final String icon;

    ServiceCategory(String displayName, String description, String icon) {
        this.displayName = displayName;
        this.description = description;
        this.icon = icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public String getIcon() {
        return icon;
    }
}
