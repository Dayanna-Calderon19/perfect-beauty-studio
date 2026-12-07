package com.perfectbeautystudio.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegistroUsuarioDto {

    @NotBlank(message = "El nombre completo es obligatorio.")
    @Size(min = 3, max = 150, message = "El nombre debe tener entre 3 y 150 caracteres.")
    private String nombreCompleto;

    @NotBlank(message = "El teléfono celular es obligatorio.")
    @Pattern(regexp = "^\\s*9(\\s*\\d){8}\\s*$", message = "Ingresa un celular peruano de 9 dígitos iniciando en 9 (ej. 974812390).")
    private String telefono;

    @NotBlank(message = "El correo electrónico es obligatorio.")
    @Email(message = "Ingresa un correo electrónico válido.")
    private String correo;

    @NotBlank(message = "La contraseña es obligatoria.")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres.")
    private String contrasena;

    @NotBlank(message = "Confirma tu contraseña.")
    private String confirmarContrasena;

    @AssertTrue(message = "Debes aceptar la Política de Privacidad para continuar.")
    private boolean aceptaPoliticaPrivacidad;

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getConfirmarContrasena() {
        return confirmarContrasena;
    }

    public void setConfirmarContrasena(String confirmarContrasena) {
        this.confirmarContrasena = confirmarContrasena;
    }

    public boolean isAceptaPoliticaPrivacidad() {
        return aceptaPoliticaPrivacidad;
    }

    public void setAceptaPoliticaPrivacidad(boolean aceptaPoliticaPrivacidad) {
        this.aceptaPoliticaPrivacidad = aceptaPoliticaPrivacidad;
    }
}
