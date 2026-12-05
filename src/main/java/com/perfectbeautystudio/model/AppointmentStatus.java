package com.perfectbeautystudio.model;

public enum AppointmentStatus {
    PENDIENTE("Pendiente", "badge-pending", "#E65100", "#FFF3E0"),
    CONFIRMADA("Confirmada", "badge-confirmed", "#2E7D32", "#E8F5E9"),
    REPROGRAMADA("Reprogramada", "badge-rescheduled", "#1565C0", "#E3F2FD"),
    CANCELADA("Cancelada", "badge-cancelled", "#C62828", "#FFEBEE"),
    COMPLETADA("Completada", "badge-completed", "#4A148C", "#F3E5F5");

    private final String label;
    private final String badgeClass;
    private final String textColor;
    private final String bgColor;

    AppointmentStatus(String label, String badgeClass, String textColor, String bgColor) {
        this.label = label;
        this.badgeClass = badgeClass;
        this.textColor = textColor;
        this.bgColor = bgColor;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public String getTextColor() {
        return textColor;
    }

    public String getBgColor() {
        return bgColor;
    }
}
