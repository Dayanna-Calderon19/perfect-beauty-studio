package com.perfectbeautystudio.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public class SolicitudCitaDto {

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 3, max = 150, message = "El nombre debe tener entre 3 y 150 caracteres.")
    private String nombreCliente;

    @NotBlank(message = "El teléfono celular es obligatorio.")
    @Pattern(regexp = "^\\s*9(\\s*\\d){8}\\s*$", message = "Ingresa un celular peruano de 9 dígitos iniciando en 9 (ej. 974812390).")
    private String telefonoCliente;

    @Email(message = "Ingresa un correo electrónico válido.")
    private String correoCliente;

    @NotEmpty(message = "Debe seleccionar al menos un servicio.")
    private List<Long> servicioIds;

    @NotNull(message = "La fecha de la cita es obligatoria.")
    private LocalDate fechaCita;

    @NotBlank(message = "El horario de la cita es obligatorio.")
    private String horaCita;

    private String notas;

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getTelefonoCliente() {
        return telefonoCliente;
    }

    public void setTelefonoCliente(String telefonoCliente) {
        this.telefonoCliente = telefonoCliente;
    }

    public String getCorreoCliente() {
        return correoCliente;
    }

    public void setCorreoCliente(String correoCliente) {
        this.correoCliente = correoCliente;
    }

    public List<Long> getServicioIds() {
        return servicioIds;
    }

    public void setServicioIds(List<Long> servicioIds) {
        this.servicioIds = servicioIds;
    }

    public LocalDate getFechaCita() {
        return fechaCita;
    }

    public void setFechaCita(LocalDate fechaCita) {
        this.fechaCita = fechaCita;
    }

    public String getHoraCita() {
        return horaCita;
    }

    public void setHoraCita(String horaCita) {
        this.horaCita = horaCita;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }
}
