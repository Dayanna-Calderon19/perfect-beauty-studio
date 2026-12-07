package com.perfectbeautystudio.service;

import com.perfectbeautystudio.entity.Cita;
import com.perfectbeautystudio.entity.EstadoCita;
import com.perfectbeautystudio.entity.Notificacion;
import com.perfectbeautystudio.repository.NotificacionRepositorio;
import com.perfectbeautystudio.security.UsuarioAutenticado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificacionServicio {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");
    private final NotificacionRepositorio notificacionRepositorio;

    public NotificacionServicio(NotificacionRepositorio notificacionRepositorio) {
        this.notificacionRepositorio = notificacionRepositorio;
    }

    @Transactional
    public void notificarNuevaReservaParaAdmin(Cita cita) {
        if (cita == null) return;
        Notificacion n = new Notificacion();
        n.setDestinatarioRol("ADMIN");
        n.setCitaId(cita.getId());
        n.setCitaCodigo(cita.getCodigo());
        n.setTipo("NUEVA_RESERVA");
        n.setTitulo("Nueva reserva: " + cita.getCodigo());
        n.setMensaje(cita.getNombreCliente() + " reservó " + cita.getNombresServicios()
                + " para el " + cita.getFechaFormateada() + " a las " + cita.getHoraCita() + ".");
        n.setDetalle("Clienta: " + cita.getNombreCliente()
                + " (" + cita.getTelefonoCliente() + ") · Servicios: " + cita.getNombresServicios()
                + " · Fecha: " + cita.getFechaFormateada() + " · Hora: " + cita.getHoraCita()
                + " · Total: " + cita.getPrecioTotalFormateado());
        n.setLeida(false);
        n.setCreadoEn(OffsetDateTime.now(ZONA_LIMA));
        notificacionRepositorio.save(n);
    }

    @Transactional
    public void notificarCambioCitaParaCliente(Cita cita) {
        if (cita == null || cita.getPerfil() == null) return;
        EstadoCita estado = cita.getEstado();
        String tipo;
        String titulo;
        String mensaje;

        if (estado == EstadoCita.CONFIRMADA) {
            tipo = "CITA_CONFIRMADA";
            titulo = "Cita confirmada · " + cita.getCodigo();
            mensaje = "Tu reserva para el " + cita.getFechaFormateada() + " a las " + cita.getHoraCita()
                    + " ha sido confirmada por el estudio.";
        } else if (estado == EstadoCita.REPROGRAMADA) {
            tipo = "CITA_REPROGRAMADA";
            titulo = "Cita reprogramada · " + cita.getCodigo();
            mensaje = "Tu cita fue reprogramada para el " + cita.getFechaFormateada() + " a las "
                    + cita.getHoraCita() + ".";
        } else if (estado == EstadoCita.CANCELADA) {
            tipo = "CITA_CANCELADA";
            titulo = "Cita cancelada · " + cita.getCodigo();
            mensaje = "Tu cita del " + cita.getFechaFormateada() + " (" + cita.getHoraCita()
                    + ") fue cancelada por el estudio.";
        } else {
            return;
        }

        Notificacion n = new Notificacion();
        n.setDestinatarioRol("CLIENTE");
        n.setPerfil(cita.getPerfil());
        n.setCitaId(cita.getId());
        n.setCitaCodigo(cita.getCodigo());
        n.setTipo(tipo);
        n.setTitulo(titulo);
        n.setMensaje(mensaje);
        n.setDetalle("Servicios: " + cita.getNombresServicios()
                + " · Fecha: " + cita.getFechaFormateada()
                + " · Hora: " + cita.getHoraCita()
                + " · Total: " + cita.getPrecioTotalFormateado());
        n.setLeida(false);
        n.setCreadoEn(OffsetDateTime.now(ZONA_LIMA));
        notificacionRepositorio.save(n);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> obtenerResumenParaUsuario(UsuarioAutenticado usuario) {
        if (usuario == null) {
            return Map.of("noLeidas", 0L, "notificaciones", List.of());
        }
        List<Notificacion> lista;
        long noLeidas;
        if (usuario.esAdmin()) {
            lista = notificacionRepositorio.findTop30ByDestinatarioRolOrderByCreadoEnDesc("ADMIN");
            noLeidas = notificacionRepositorio.countByDestinatarioRolAndLeidaFalse("ADMIN");
        } else {
            lista = notificacionRepositorio.findTop30ByDestinatarioRolAndPerfilIdOrderByCreadoEnDesc("CLIENTE", usuario.getPerfilId());
            noLeidas = notificacionRepositorio.countByDestinatarioRolAndPerfilIdAndLeidaFalse("CLIENTE", usuario.getPerfilId());
        }

        List<Map<String, Object>> items = lista.stream().map(n -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", n.getId());
            m.put("tipo", n.getTipo());
            m.put("titulo", n.getTitulo());
            m.put("mensaje", n.getMensaje());
            m.put("detalle", n.getDetalle());
            m.put("citaId", n.getCitaId());
            m.put("citaCodigo", n.getCitaCodigo());
            m.put("leida", n.isLeida());
            m.put("fecha", n.getFechaFormateada());
            return m;
        }).toList();

        return Map.of("noLeidas", noLeidas, "notificaciones", items);
    }

    @Transactional
    public void marcarComoLeida(Long id, UsuarioAutenticado usuario) {
        if (usuario == null || id == null) return;
        notificacionRepositorio.findById(id).ifPresent(n -> {
            boolean autorizado = usuario.esAdmin()
                    ? "ADMIN".equals(n.getDestinatarioRol())
                    : "CLIENTE".equals(n.getDestinatarioRol())
                    && n.getPerfil() != null
                    && n.getPerfil().getId().equals(usuario.getPerfilId());
            if (autorizado && !n.isLeida()) {
                n.setLeida(true);
                notificacionRepositorio.save(n);
            }
        });
    }

    @Transactional
    public void marcarTodasComoLeidas(UsuarioAutenticado usuario) {
        if (usuario == null) return;
        if (usuario.esAdmin()) {
            notificacionRepositorio.marcarTodasLeidasAdmin("ADMIN");
        } else if (usuario.getPerfilId() != null) {
            notificacionRepositorio.marcarTodasLeidasCliente("CLIENTE", usuario.getPerfilId());
        }
    }
}
