package com.perfectbeautystudio.controller;

import com.perfectbeautystudio.security.UsuarioAutenticado;
import com.perfectbeautystudio.service.CitaServicio;
import com.perfectbeautystudio.service.PerfilServicio;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PerfilControlador {

    private final PerfilServicio perfilServicio;
    private final CitaServicio citaServicio;

    public PerfilControlador(PerfilServicio perfilServicio, CitaServicio citaServicio) {
        this.perfilServicio = perfilServicio;
        this.citaServicio = citaServicio;
    }

    @GetMapping("/mi-perfil")
    public String mostrarMiPerfil(@AuthenticationPrincipal UsuarioAutenticado usuarioActual, Model model) {
        model.addAttribute("usuarioActual", usuarioActual);
        model.addAttribute("perfil", perfilServicio.obtenerPerfil(usuarioActual.getPerfilId()));
        return "pages/mi-perfil";
    }

    @PostMapping("/mi-perfil")
    public String actualizarMiPerfil(@AuthenticationPrincipal UsuarioAutenticado usuarioActual,
                                     @RequestParam String nombreCompleto,
                                     @RequestParam String telefono,
                                     HttpServletRequest request,
                                     HttpServletResponse response,
                                     RedirectAttributes redirectAttributes) {
        try {
            perfilServicio.actualizarDatos(usuarioActual, nombreCompleto, telefono, request, response);
            redirectAttributes.addFlashAttribute("mensajeExito", "Tus datos de perfil se actualizaron correctamente.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/mi-perfil";
    }

    @PostMapping("/mi-perfil/contrasena")
    public String cambiarContrasena(@AuthenticationPrincipal UsuarioAutenticado usuarioActual,
                                    @RequestParam String nuevaContrasena,
                                    @RequestParam String confirmarContrasena,
                                    RedirectAttributes redirectAttributes) {
        try {
            perfilServicio.cambiarContrasena(usuarioActual, nuevaContrasena, confirmarContrasena);
            redirectAttributes.addFlashAttribute("mensajeExito", "Tu contraseña se actualizó en Supabase Auth.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/mi-perfil";
    }

    @PostMapping("/mis-citas/{id}/cancelar")
    public String cancelarMiCita(@PathVariable Long id,
                                 @AuthenticationPrincipal UsuarioAutenticado usuarioActual,
                                 RedirectAttributes redirectAttributes) {
        try {
            citaServicio.cancelarPorCliente(id, usuarioActual.getPerfilId());
            redirectAttributes.addFlashAttribute("mensajeExito", "Tu cita fue cancelada correctamente.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/mis-citas";
    }
}
