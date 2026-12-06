package com.perfectbeautystudio.service;

import com.perfectbeautystudio.entity.Perfil;
import com.perfectbeautystudio.repository.PerfilRepositorio;
import com.perfectbeautystudio.security.UsuarioAutenticado;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PerfilServicio {

    private final PerfilRepositorio perfilRepositorio;
    private final SupabaseAuthCliente supabaseAuthCliente;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public PerfilServicio(PerfilRepositorio perfilRepositorio, SupabaseAuthCliente supabaseAuthCliente) {
        this.perfilRepositorio = perfilRepositorio;
        this.supabaseAuthCliente = supabaseAuthCliente;
    }

    @Transactional(readOnly = true)
    public Perfil obtenerPerfil(Long perfilId) {
        return perfilRepositorio.findById(perfilId)
                .orElseThrow(() -> new IllegalStateException("Perfil no encontrado."));
    }

    @Transactional
    public UsuarioAutenticado actualizarDatos(UsuarioAutenticado usuarioActual, String nombreCompleto, String telefono,
                                              HttpServletRequest request, HttpServletResponse response) {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
            throw new IllegalArgumentException("El nombre completo debe tener al menos 3 caracteres.");
        }
        if (telefono == null || telefono.trim().length() < 6) {
            throw new IllegalArgumentException("Ingresa un teléfono válido.");
        }

        Perfil perfil = obtenerPerfil(usuarioActual.getPerfilId());
        perfil.setNombreCompleto(nombreCompleto.trim());
        perfil.setTelefono(telefono.trim());
        perfil = perfilRepositorio.save(perfil);

        UsuarioAutenticado actualizado = new UsuarioAutenticado(
                perfil.getId(),
                perfil.getAuthUserId(),
                perfil.getCorreo(),
                perfil.getNombreCompleto(),
                perfil.getTelefono(),
                perfil.getRol(),
                perfil.isActivo(),
                usuarioActual.getAccessToken()
        );

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                actualizado, null, actualizado.getAuthorities());
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(auth);
        SecurityContextHolder.setContext(contexto);
        securityContextRepository.saveContext(contexto, request, response);

        return actualizado;
    }

    public void cambiarContrasena(UsuarioAutenticado usuarioActual, String nuevaContrasena, String confirmarContrasena) {
        if (nuevaContrasena == null || nuevaContrasena.length() < 6) {
            throw new IllegalArgumentException("La nueva contraseña debe tener al menos 6 caracteres.");
        }
        if (!nuevaContrasena.equals(confirmarContrasena)) {
            throw new IllegalArgumentException("Las contraseñas no coinciden.");
        }
        supabaseAuthCliente.actualizarContrasena(usuarioActual.getAccessToken(), nuevaContrasena);
    }
}
