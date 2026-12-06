package com.perfectbeautystudio.controller;

import com.perfectbeautystudio.entity.CategoriaServicio;
import com.perfectbeautystudio.security.UsuarioAutenticado;
import com.perfectbeautystudio.service.CitaServicio;
import com.perfectbeautystudio.service.ServicioCatalogoServicio;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class InicioControlador {

    private final ServicioCatalogoServicio servicioCatalogoServicio;
    private final CitaServicio citaServicio;

    public InicioControlador(ServicioCatalogoServicio servicioCatalogoServicio, CitaServicio citaServicio) {
        this.servicioCatalogoServicio = servicioCatalogoServicio;
        this.citaServicio = citaServicio;
    }

    @GetMapping("/")
    public String inicio(@AuthenticationPrincipal UsuarioAutenticado usuarioActual, Model model) {
        model.addAttribute("usuarioActual", usuarioActual);
        model.addAttribute("todosServicios", servicioCatalogoServicio.obtenerActivos());
        model.addAttribute("serviciosDestacados", servicioCatalogoServicio.obtenerDestacados());
        model.addAttribute("categorias", CategoriaServicio.values());
        model.addAttribute("fechaHoy", LocalDate.now());
        model.addAttribute("serviciosCorte", servicioCatalogoServicio.obtenerPorCategoria(CategoriaServicio.CORTE_PEINADO));
        model.addAttribute("serviciosMaquillaje", servicioCatalogoServicio.obtenerPorCategoria(CategoriaServicio.MAQUILLAJE));
        model.addAttribute("serviciosColoracion", servicioCatalogoServicio.obtenerPorCategoria(CategoriaServicio.COLORACION));
        model.addAttribute("serviciosSpa", servicioCatalogoServicio.obtenerPorCategoria(CategoriaServicio.SPA_TRATAMIENTOS));
        return "pages/index";
    }

    @GetMapping("/reservar")
    public String reservar(@AuthenticationPrincipal UsuarioAutenticado usuarioActual, Model model) {
        model.addAttribute("usuarioActual", usuarioActual);
        model.addAttribute("todosServicios", servicioCatalogoServicio.obtenerActivos());
        model.addAttribute("fechaHoy", LocalDate.now());
        return "pages/reservar";
    }

    @GetMapping("/mis-citas")
    public String misCitas(@AuthenticationPrincipal UsuarioAutenticado usuarioActual, Model model) {
        model.addAttribute("usuarioActual", usuarioActual);
        model.addAttribute("citas", citaServicio.obtenerPorPerfil(usuarioActual.getPerfilId()));
        return "pages/mis-citas";
    }
}
