package com.perfectbeautystudio.dto;

import jakarta.validation.constraints.NotBlank;

public class ActualizacionEstadoDto {

    @NotBlank(message = "El estado es obligatorio.")
    private String estado;
    private String nota;

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getNota() {
        return nota;
    }

    public void setNota(String nota) {
        this.nota = nota;
    }
}
