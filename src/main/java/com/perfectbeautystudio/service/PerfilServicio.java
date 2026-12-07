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
    private final com.perfectbeautystudio.repository.CitaRepositorio citaRepositorio;
    private final SupabaseAuthCliente supabaseAuthCliente;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public PerfilServicio(PerfilRepositorio perfilRepositorio,
                          com.perfectbeautystudio.repository.CitaRepositorio citaRepositorio,
                          SupabaseAuthCliente supabaseAuthCliente) {
        this.perfilRepositorio = perfilRepositorio;
        this.citaRepositorio = citaRepositorio;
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
        String nombreLimpio = nombreCompleto != null ? nombreCompleto.trim() : "";
        if (nombreLimpio.length() < 3 || nombreLimpio.matches("^\\d+$")) {
            throw new IllegalArgumentException("El nombre completo debe tener al menos 3 letras.");
        }
        String telefonoNormalizado = telefono != null ? telefono.replaceAll("\\s+", "") : "";
        if (!telefonoNormalizado.matches("^9\\d{8}$")) {
            throw new IllegalArgumentException("Ingresa un celular peruano de 9 dígitos iniciando en 9 (ej. 974812390).");
        }

        Perfil perfil = obtenerPerfil(usuarioActual.getPerfilId());
        perfil.setNombreCompleto(nombreLimpio);
        perfil.setTelefono(telefonoNormalizado);
        perfil = perfilRepositorio.save(perfil);

        java.util.List<com.perfectbeautystudio.entity.Cita> citasCliente =
                citaRepositorio.findByPerfilIdOrderByFechaCitaDescHoraCitaDesc(perfil.getId());
        if (!citasCliente.isEmpty()) {
            for (com.perfectbeautystudio.entity.Cita c : citasCliente) {
                c.setNombreCliente(nombreLimpio);
                c.setTelefonoCliente(telefonoNormalizado);
            }
            citaRepositorio.saveAll(citasCliente);
        }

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
