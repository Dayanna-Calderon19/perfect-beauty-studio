package com.perfectbeautystudio.dto;

import java.math.BigDecimal;

public class EstadisticasPanelDto {
    private long totalHoy;
    private long confirmadasHoy;
    private long pendientesHoy;
    private int porcentajeOcupacion;
    private BigDecimal ingresosHoy;
    private long totalClientes;
    private long totalServicios;

    public EstadisticasPanelDto() {
    }

    public EstadisticasPanelDto(long totalHoy, long confirmadasHoy, long pendientesHoy,
                                int porcentajeOcupacion, BigDecimal ingresosHoy,
                                long totalClientes, long totalServicios) {
        this.totalHoy = totalHoy;
        this.confirmadasHoy = confirmadasHoy;
        this.pendientesHoy = pendientesHoy;
        this.porcentajeOcupacion = porcentajeOcupacion;
        this.ingresosHoy = ingresosHoy;
        this.totalClientes = totalClientes;
        this.totalServicios = totalServicios;
    }

    public long getTotalHoy() {
        return totalHoy;
    }

    public long getConfirmadasHoy() {
        return confirmadasHoy;
    }

    public long getPendientesHoy() {
        return pendientesHoy;
    }

    public int getPorcentajeOcupacion() {
        return porcentajeOcupacion;
    }

    public BigDecimal getIngresosHoy() {
        return ingresosHoy;
    }

    public String getIngresosHoyFormateado() {
        return "S/ " + (ingresosHoy != null ? ingresosHoy.setScale(2, java.math.RoundingMode.HALF_UP) : "0.00");
    }

    public long getTotalClientes() {
        return totalClientes;
    }

    public long getTotalServicios() {
        return totalServicios;
    }
}
