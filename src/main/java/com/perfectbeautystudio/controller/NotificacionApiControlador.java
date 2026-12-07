package com.perfectbeautystudio.controller;

import com.perfectbeautystudio.security.UsuarioAutenticado;
import com.perfectbeautystudio.service.NotificacionServicio;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionApiControlador {

    private final NotificacionServicio notificacionServicio;

    public NotificacionApiControlador(NotificacionServicio notificacionServicio) {
        this.notificacionServicio = notificacionServicio;
    }

    @GetMapping
    public ResponseEntity<?> listar(@AuthenticationPrincipal UsuarioAutenticado usuarioActual) {
        if (usuarioActual == null) {
            return ResponseEntity.ok(Map.of("noLeidas", 0, "notificaciones", java.util.List.of()));
        }
        return ResponseEntity.ok(notificacionServicio.obtenerResumenParaUsuario(usuarioActual));
    }

    @PostMapping("/{id}/leer")
    public ResponseEntity<?> marcarLeida(@PathVariable Long id,
                                         @AuthenticationPrincipal UsuarioAutenticado usuarioActual) {
        notificacionServicio.marcarComoLeida(id, usuarioActual);
        return ResponseEntity.ok(Map.of("exito", true));
    }

    @PostMapping("/leer-todas")
    public ResponseEntity<?> marcarTodasLeidas(@AuthenticationPrincipal UsuarioAutenticado usuarioActual) {
        notificacionServicio.marcarTodasComoLeidas(usuarioActual);
        return ResponseEntity.ok(Map.of("exito", true));
    }
}
