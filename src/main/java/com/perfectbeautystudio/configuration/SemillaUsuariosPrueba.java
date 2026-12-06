package com.perfectbeautystudio.configuration;

import com.perfectbeautystudio.entity.Perfil;
import com.perfectbeautystudio.entity.RolUsuario;
import com.perfectbeautystudio.repository.PerfilRepositorio;
import com.perfectbeautystudio.service.SupabaseAuthCliente;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SemillaUsuariosPrueba implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SemillaUsuariosPrueba.class);

    private final PerfilRepositorio perfilRepositorio;
    private final SupabaseAuthCliente supabaseAuthCliente;

    public SemillaUsuariosPrueba(PerfilRepositorio perfilRepositorio, SupabaseAuthCliente supabaseAuthCliente) {
        this.perfilRepositorio = perfilRepositorio;
        this.supabaseAuthCliente = supabaseAuthCliente;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        asegurarUsuario(
                "admin@perfectbeautystudio.pe",
                "AdminBeauty2026!",
                "Administradora Perfect Beauty",
                "974000111",
                RolUsuario.ADMIN
        );
        asegurarUsuario(
                "cliente@perfectbeautystudio.pe",
                "ClienteBeauty2026!",
                "Luciana Torres",
                "974812390",
                RolUsuario.CLIENTE
        );
    }

    private void asegurarUsuario(String correo, String contrasena, String nombreCompleto,
                                 String telefono, RolUsuario rol) {
        if (perfilRepositorio.existsByCorreoIgnoreCase(correo)) {
            return;
        }
        try {
            SupabaseAuthCliente.ResultadoAuth resultado = supabaseAuthCliente.crearUsuarioSeed(
                    correo, contrasena, nombreCompleto, telefono, rol.name());

            Perfil perfil = perfilRepositorio.findByAuthUserId(resultado.authUserId())
                    .orElseGet(Perfil::new);
            perfil.setAuthUserId(resultado.authUserId());
            perfil.setCorreo(correo);
            perfil.setNombreCompleto(nombreCompleto);
            perfil.setTelefono(telefono);
            perfil.setRol(rol);
            perfil.setActivo(true);
            perfilRepositorio.save(perfil);

            log.info("Usuario de prueba asegurado en Supabase Auth y perfiles: {} ({})", correo, rol);
        } catch (Exception ex) {
            log.warn("No se pudo crear automáticamente el usuario semilla {}: {}", correo, ex.getMessage());
        }
    }
}
