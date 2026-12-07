package com.perfectbeautystudio.service;

import com.perfectbeautystudio.dto.RegistroUsuarioDto;
import com.perfectbeautystudio.entity.Perfil;
import com.perfectbeautystudio.entity.RolUsuario;
import com.perfectbeautystudio.repository.PerfilRepositorio;
import com.perfectbeautystudio.security.UsuarioAutenticado;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutenticacionServicio {

    private final SupabaseAuthCliente supabaseAuthCliente;
    private final PerfilRepositorio perfilRepositorio;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public AutenticacionServicio(SupabaseAuthCliente supabaseAuthCliente, PerfilRepositorio perfilRepositorio) {
        this.supabaseAuthCliente = supabaseAuthCliente;
        this.perfilRepositorio = perfilRepositorio;
    }

    @Transactional
    public UsuarioAutenticado iniciarSesion(String correo, String contrasena,
                                            HttpServletRequest request, HttpServletResponse response) {
        SupabaseAuthCliente.ResultadoAuth resultado = supabaseAuthCliente.iniciarSesion(correo, contrasena);

        Perfil perfil = perfilRepositorio.findByAuthUserId(resultado.authUserId())
                .or(() -> perfilRepositorio.findByCorreoIgnoreCase(resultado.correo()))
                .orElseGet(() -> {
                    Perfil nuevo = new Perfil();
                    nuevo.setAuthUserId(resultado.authUserId());
                    nuevo.setCorreo(resultado.correo());
                    nuevo.setNombreCompleto(resultado.correo().split("@")[0]);
                    nuevo.setRol(RolUsuario.CLIENTE);
                    nuevo.setActivo(true);
                    return perfilRepositorio.save(nuevo);
                });

        if (!perfil.isActivo()) {
            throw new IllegalStateException("Tu cuenta está desactivada. Comunícate con el salón.");
        }

        UsuarioAutenticado usuario = construirUsuarioAutenticado(perfil, resultado.accessToken());
        guardarSesionSeguridad(usuario, request, response);
        return usuario;
    }

    @Transactional
    public UsuarioAutenticado registrarCliente(RegistroUsuarioDto dto,
                                               HttpServletRequest request, HttpServletResponse response) {
        if (!dto.getContrasena().equals(dto.getConfirmarContrasena())) {
            throw new IllegalStateException("Las contraseñas no coinciden.");
        }
        if (perfilRepositorio.existsByCorreoIgnoreCase(dto.getCorreo().trim())) {
            throw new IllegalStateException("Ya existe una cuenta registrada con ese correo.");
        }

        String telefonoNormalizado = dto.getTelefono() != null ? dto.getTelefono().replaceAll("\\s+", "") : "";
        if (!telefonoNormalizado.matches("^9\\d{8}$")) {
            throw new IllegalArgumentException("Ingresa un celular peruano de 9 dígitos iniciando en 9 (ej. 974812390).");
        }

        SupabaseAuthCliente.ResultadoAuth resultado = supabaseAuthCliente.registrarUsuario(
                dto.getCorreo(),
                dto.getContrasena(),
                dto.getNombreCompleto(),
                telefonoNormalizado
        );

        Perfil perfil = new Perfil();
        perfil.setAuthUserId(resultado.authUserId());
        perfil.setCorreo(resultado.correo());
        perfil.setNombreCompleto(dto.getNombreCompleto().trim());
        perfil.setTelefono(telefonoNormalizado);
        perfil.setRol(RolUsuario.CLIENTE);
        perfil.setActivo(true);
        perfil = perfilRepositorio.save(perfil);

        if (resultado.accessToken() != null && !resultado.accessToken().isBlank()) {
            UsuarioAutenticado usuario = construirUsuarioAutenticado(perfil, resultado.accessToken());
            guardarSesionSeguridad(usuario, request, response);
            return usuario;
        }
        return construirUsuarioAutenticado(perfil, "");
    }

    public void cerrarSesion(HttpServletRequest request, HttpServletResponse response) {
        SecurityContext contexto = SecurityContextHolder.getContext();
        if (contexto.getAuthentication() != null
                && contexto.getAuthentication().getPrincipal() instanceof UsuarioAutenticado usuario) {
            supabaseAuthCliente.cerrarSesion(usuario.getAccessToken());
        }

        SecurityContextHolder.clearContext();
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
    }

    private UsuarioAutenticado construirUsuarioAutenticado(Perfil perfil, String accessToken) {
        return new UsuarioAutenticado(
                perfil.getId(),
                perfil.getAuthUserId(),
                perfil.getCorreo(),
                perfil.getNombreCompleto(),
                perfil.getTelefono(),
                perfil.getRol(),
                perfil.isActivo(),
                accessToken
        );
    }

    private void guardarSesionSeguridad(UsuarioAutenticado usuario,
                                        HttpServletRequest request, HttpServletResponse response) {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                usuario, null, usuario.getAuthorities());
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(auth);
        SecurityContextHolder.setContext(contexto);
        securityContextRepository.saveContext(contexto, request, response);
    }
}
