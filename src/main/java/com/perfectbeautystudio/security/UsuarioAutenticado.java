package com.perfectbeautystudio.security;

import com.perfectbeautystudio.entity.RolUsuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class UsuarioAutenticado implements UserDetails {

    private final Long perfilId;
    private final UUID authUserId;
    private final String correo;
    private final String nombreCompleto;
    private final String telefono;
    private final RolUsuario rol;
    private final boolean activo;
    private final String accessToken;

    public UsuarioAutenticado(Long perfilId, UUID authUserId, String correo, String nombreCompleto,
                              String telefono, RolUsuario rol, boolean activo, String accessToken) {
        this.perfilId = perfilId;
        this.authUserId = authUserId;
        this.correo = correo;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.rol = rol;
        this.activo = activo;
        this.accessToken = accessToken;
    }

    public Long getPerfilId() {
        return perfilId;
    }

    public UUID getAuthUserId() {
        return authUserId;
    }

    public String getCorreo() {
        return correo;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public boolean esAdmin() {
        return rol == RolUsuario.ADMIN;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return correo;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return activo;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}
