package com.perfectbeautystudio.entity;

public enum EstadoCita {
    PENDIENTE("Pendiente", "badge-pending", "#E65100", "#FFF3E0"),
    CONFIRMADA("Confirmada", "badge-confirmed", "#2E7D32", "#E8F5E9"),
    REPROGRAMADA("Reprogramada", "badge-rescheduled", "#1565C0", "#E3F2FD"),
    CANCELADA("Cancelada", "badge-cancelled", "#C62828", "#FFEBEE"),
    COMPLETADA("Completada", "badge-completed", "#4A148C", "#F3E5F5");

    private final String etiqueta;
    private final String claseInsignia;
    private final String colorTexto;
    private final String colorFondo;

    EstadoCita(String etiqueta, String claseInsignia, String colorTexto, String colorFondo) {
        this.etiqueta = etiqueta;
        this.claseInsignia = claseInsignia;
        this.colorTexto = colorTexto;
        this.colorFondo = colorFondo;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getClaseInsignia() {
        return claseInsignia;
    }

    public String getColorTexto() {
        return colorTexto;
    }

    public String getColorFondo() {
        return colorFondo;
    }
}
