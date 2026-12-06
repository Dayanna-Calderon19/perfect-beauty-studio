package com.perfectbeautystudio.controller;

import com.perfectbeautystudio.dto.EstadisticasPanelDto;
import com.perfectbeautystudio.entity.Cita;
import com.perfectbeautystudio.entity.EstadoCita;
import com.perfectbeautystudio.repository.BloqueoAgendaRepositorio;
import com.perfectbeautystudio.security.UsuarioAutenticado;
import com.perfectbeautystudio.service.CitaServicio;
import com.perfectbeautystudio.service.PerfilServicio;
import com.perfectbeautystudio.service.ServicioCatalogoServicio;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/admin")
public class AdminControlador {

    private final CitaServicio citaServicio;
    private final ServicioCatalogoServicio servicioCatalogoServicio;
    private final BloqueoAgendaRepositorio bloqueoAgendaRepositorio;
    private final PerfilServicio perfilServicio;

    public AdminControlador(CitaServicio citaServicio,
                            ServicioCatalogoServicio servicioCatalogoServicio,
                            BloqueoAgendaRepositorio bloqueoAgendaRepositorio,
                            PerfilServicio perfilServicio) {
        this.citaServicio = citaServicio;
        this.servicioCatalogoServicio = servicioCatalogoServicio;
        this.bloqueoAgendaRepositorio = bloqueoAgendaRepositorio;
        this.perfilServicio = perfilServicio;
    }

    @GetMapping
    public String panel(@AuthenticationPrincipal UsuarioAutenticado usuarioActual, Model model) {
        EstadisticasPanelDto estadisticas = citaServicio.obtenerEstadisticasPanel();
        List<Cita> citas = citaServicio.obtenerTodas();

        model.addAttribute("usuarioActual", usuarioActual);
        model.addAttribute("nombreCortoAdmin", extraerNombreYApellido(usuarioActual.getNombreCompleto()));
        model.addAttribute("perfil", perfilServicio.obtenerPerfil(usuarioActual.getPerfilId()));
        model.addAttribute("estadisticas", estadisticas);
        model.addAttribute("citas", citas);
        model.addAttribute("citasHoy", citaServicio.obtenerCitasHoy());
        model.addAttribute("servicios", servicioCatalogoServicio.obtenerTodos());
        model.addAttribute("estados", EstadoCita.values());
        model.addAttribute("bloqueos", bloqueoAgendaRepositorio
                .findByFechaGreaterThanEqualOrderByFechaAscHoraInicioAsc(LocalDate.now()));
        model.addAttribute("fechaActualFormateada",
                LocalDate.now().format(DateTimeFormatter.ofPattern("d 'de' MMMM, yyyy", Locale.forLanguageTag("es-PE"))));

        return "pages/admin";
    }

    private String extraerNombreYApellido(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            return "Administradora";
        }
        String[] partes = nombreCompleto.trim().split("\\s+");
        if (partes.length >= 2) {
            return partes[0] + " " + partes[1];
        }
        return partes[0];
    }
}
