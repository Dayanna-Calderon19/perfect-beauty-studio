package com.perfectbeautystudio.controller;

import com.perfectbeautystudio.dto.InicioSesionDto;
import com.perfectbeautystudio.dto.RegistroUsuarioDto;
import com.perfectbeautystudio.security.UsuarioAutenticado;
import com.perfectbeautystudio.service.AutenticacionServicio;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AutenticacionControlador {

    private final AutenticacionServicio autenticacionServicio;

    public AutenticacionControlador(AutenticacionServicio autenticacionServicio) {
        this.autenticacionServicio = autenticacionServicio;
    }

    @GetMapping("/iniciar-sesion")
    public String mostrarIniciarSesion(@AuthenticationPrincipal UsuarioAutenticado usuarioActual,
                                       @RequestParam(required = false) String requerido,
                                       @RequestParam(required = false) String registrado,
                                       HttpServletRequest request,
                                       CsrfToken csrfToken,
                                       Model model) {
        if (usuarioActual != null) {
            return usuarioActual.esAdmin() ? "redirect:/admin" : "redirect:/";
        }
        request.getSession(true);
        if (csrfToken != null) {
            csrfToken.getToken();
        }
        model.addAttribute("inicioSesionDto", new InicioSesionDto());
        if (requerido != null) {
            model.addAttribute("mensajeInfo", "Inicia sesión para continuar.");
        }
        if (registrado != null) {
            model.addAttribute("mensajeExito", "Cuenta creada correctamente. Ya puedes iniciar sesión.");
        }
        return "pages/iniciar-sesion";
    }

    @PostMapping("/iniciar-sesion")
    public String procesarIniciarSesion(@Valid @ModelAttribute("inicioSesionDto") InicioSesionDto dto,
                                        BindingResult resultado,
                                        HttpServletRequest request,
                                        HttpServletResponse response,
                                        Model model) {
        if (resultado.hasErrors()) {
            return "pages/iniciar-sesion";
        }
        try {
            UsuarioAutenticado usuario = autenticacionServicio.iniciarSesion(
                    dto.getCorreo(), dto.getContrasena(), request, response);
            return usuario.esAdmin() ? "redirect:/admin" : "redirect:/";
        } catch (IllegalStateException ex) {
            model.addAttribute("errorAutenticacion", ex.getMessage());
            return "pages/iniciar-sesion";
        }
    }

    @GetMapping("/registro")
    public String mostrarRegistro(@AuthenticationPrincipal UsuarioAutenticado usuarioActual,
                                  HttpServletRequest request,
                                  CsrfToken csrfToken,
                                  Model model) {
        if (usuarioActual != null) {
            return usuarioActual.esAdmin() ? "redirect:/admin" : "redirect:/";
        }
        request.getSession(true);
        if (csrfToken != null) {
            csrfToken.getToken();
        }
        model.addAttribute("registroDto", new RegistroUsuarioDto());
        return "pages/registro";
    }

    @PostMapping("/registro")
    public String procesarRegistro(@Valid @ModelAttribute("registroDto") RegistroUsuarioDto dto,
                                   BindingResult resultado,
                                   HttpServletRequest request,
                                   HttpServletResponse response,
                                   Model model) {
        if (resultado.hasErrors()) {
            return "pages/registro";
        }
        try {
            UsuarioAutenticado usuario = autenticacionServicio.registrarCliente(dto, request, response);
            if (usuario.getAccessToken() != null && !usuario.getAccessToken().isBlank()) {
                return "redirect:/";
            }
            return "redirect:/iniciar-sesion?registrado=true";
        } catch (IllegalStateException ex) {
            model.addAttribute("errorRegistro", ex.getMessage());
            return "pages/registro";
        }
    }

    @PostMapping("/cerrar-sesion")
    public String cerrarSesion(HttpServletRequest request, HttpServletResponse response) {
        autenticacionServicio.cerrarSesion(request, response);
        return "redirect:/iniciar-sesion";
    }
}
