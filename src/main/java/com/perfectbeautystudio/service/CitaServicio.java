package com.perfectbeautystudio.service;

import com.perfectbeautystudio.dto.EstadisticasPanelDto;
import com.perfectbeautystudio.dto.SolicitudCitaDto;
import com.perfectbeautystudio.entity.Cita;
import com.perfectbeautystudio.entity.EstadoCita;
import com.perfectbeautystudio.entity.Perfil;
import com.perfectbeautystudio.entity.Servicio;
import com.perfectbeautystudio.repository.CitaRepositorio;
import com.perfectbeautystudio.repository.PerfilRepositorio;
import com.perfectbeautystudio.repository.ServicioRepositorio;
import com.perfectbeautystudio.security.UsuarioAutenticado;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class CitaServicio {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");

    private final CitaRepositorio citaRepositorio;
    private final ServicioRepositorio servicioRepositorio;
    private final PerfilRepositorio perfilRepositorio;
    private final DisponibilidadServicio disponibilidadServicio;
    private final NotificacionServicio notificacionServicio;

    public CitaServicio(CitaRepositorio citaRepositorio,
                        ServicioRepositorio servicioRepositorio,
                        PerfilRepositorio perfilRepositorio,
                        DisponibilidadServicio disponibilidadServicio) {
        this(citaRepositorio, servicioRepositorio, perfilRepositorio, disponibilidadServicio, null);
    }

    @Autowired
    public CitaServicio(CitaRepositorio citaRepositorio,
                        ServicioRepositorio servicioRepositorio,
                        PerfilRepositorio perfilRepositorio,
                        DisponibilidadServicio disponibilidadServicio,
                        NotificacionServicio notificacionServicio) {
        this.citaRepositorio = citaRepositorio;
        this.servicioRepositorio = servicioRepositorio;
        this.perfilRepositorio = perfilRepositorio;
        this.disponibilidadServicio = disponibilidadServicio;
        this.notificacionServicio = notificacionServicio;
    }

    @Transactional
    public synchronized Cita crearCita(SolicitudCitaDto dto, UsuarioAutenticado usuarioActual) {
        Map<Long, Servicio> mapaServicios = new java.util.HashMap<>();
        for (Servicio s : servicioRepositorio.findAllById(dto.getServicioIds())) {
            if (s.isActivo()) {
                mapaServicios.put(s.getId(), s);
            }
        }
        List<Servicio> servicios = dto.getServicioIds().stream()
                .map(mapaServicios::get)
                .filter(java.util.Objects::nonNull)
                .toList();
        if (servicios.isEmpty()) {
            throw new IllegalArgumentException("Los servicios seleccionados no existen o no están disponibles.");
        }

        BigDecimal total = servicios.stream()
                .map(Servicio::getPrecio)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int duracionTotal = servicios.stream()
                .mapToInt(Servicio::getDuracionMinutos)
                .sum();

        LocalDate fecha = dto.getFechaCita();
        validarVentanaUnMes(fecha);
        String horaNormalizada = DisponibilidadServicio.formatearHora(
                DisponibilidadServicio.convertirAMinutos(dto.getHoraCita()));

        if (!disponibilidadServicio.estaDisponible(fecha, horaNormalizada, duracionTotal, null, dto.getServicioIds())) {
            throw new IllegalStateException("Ese horario ya no está disponible. Por favor elige otro.");
        }

        String nombreLimpio = dto.getNombreCliente() != null ? dto.getNombreCliente().trim() : "";
        if (nombreLimpio.length() < 3 || nombreLimpio.matches("^\\d+$")) {
            throw new IllegalArgumentException("Ingresa un nombre válido de al menos 3 letras.");
        }
        String telefonoNormalizado = dto.getTelefonoCliente() != null ? dto.getTelefonoCliente().replaceAll("\\s+", "") : "";
        if (!telefonoNormalizado.matches("^9\\d{8}$")) {
            throw new IllegalArgumentException("Ingresa un celular peruano de 9 dígitos iniciando en 9 (ej. 974812390).");
        }
        String correoLimpio = dto.getCorreoCliente() != null ? dto.getCorreoCliente().trim() : "";
        if (!correoLimpio.isEmpty() && !correoLimpio.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido.");
        }

        Cita cita = new Cita();
        cita.setCodigo(generarCodigoUnico());
        cita.setNombreCliente(nombreLimpio);
        cita.setTelefonoCliente(telefonoNormalizado);
        cita.setCorreoCliente(!correoLimpio.isEmpty() ? correoLimpio : null);
        cita.setServicios(servicios);
        cita.setPrecioTotal(total);
        cita.setDuracionTotalMinutos(duracionTotal);
        cita.setFechaCita(fecha);
        cita.setHoraCita(horaNormalizada);
        cita.setNotas(dto.getNotas());
        boolean creadaPorAdmin = usuarioActual != null && usuarioActual.esAdmin();
        cita.setEstado(creadaPorAdmin ? EstadoCita.CONFIRMADA : EstadoCita.PENDIENTE);

        if (usuarioActual != null && usuarioActual.getPerfilId() != null) {
            perfilRepositorio.findById(usuarioActual.getPerfilId()).ifPresent(cita::setPerfil);
        }

        Cita guardada = citaRepositorio.save(cita);
        if (!creadaPorAdmin && notificacionServicio != null) {
            notificacionServicio.notificarNuevaReservaParaAdmin(guardada);
        }
        return guardada;
    }

    @Transactional(readOnly = true)
    public List<Cita> obtenerTodas() {
        return citaRepositorio.findAllByOrderByIdDesc();
    }

    @Transactional(readOnly = true)
    public List<Cita> obtenerCitasHoy() {
        return citaRepositorio.findByFechaCitaOrderByHoraCitaAsc(LocalDate.now(ZONA_LIMA));
    }

    @Transactional(readOnly = true)
    public List<Cita> obtenerPorPerfil(Long perfilId) {
        return citaRepositorio.findByPerfilIdOrderByIdDesc(perfilId);
    }

    @Transactional(readOnly = true)
    public List<Cita> obtenerPorTelefono(String telefono) {
        return citaRepositorio.findAllByOrderByIdDesc().stream()
                .filter(c -> telefono.equals(c.getTelefonoCliente())
                        || (c.getPerfil() != null && telefono.equals(c.getPerfil().getTelefono())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listarClientesResumen() {
        List<Cita> citas = citaRepositorio.findAllByOrderByIdDesc();
        Map<String, Map<String, Object>> mapaClientes = new LinkedHashMap<>();

        for (Cita c : citas) {
            Perfil perfil = c.getPerfil();
            String nombre = (perfil != null && perfil.getNombreCompleto() != null && !perfil.getNombreCompleto().isBlank())
                    ? perfil.getNombreCompleto()
                    : c.getNombreCliente();
            String telefono = (perfil != null && perfil.getTelefono() != null && !perfil.getTelefono().isBlank())
                    ? perfil.getTelefono()
                    : (c.getTelefonoCliente() != null && !c.getTelefonoCliente().isBlank() ? c.getTelefonoCliente() : "Sin teléfono");
            String correo = (c.getCorreoCliente() != null && !c.getCorreoCliente().isBlank())
                    ? c.getCorreoCliente()
                    : (perfil != null && perfil.getCorreo() != null && !perfil.getCorreo().isBlank()
                        ? perfil.getCorreo()
                        : "No registrado");

            mapaClientes.computeIfAbsent(telefono, k -> {
                Map<String, Object> mapa = new LinkedHashMap<>();
                mapa.put("nombre", nombre);
                mapa.put("telefono", telefono);
                mapa.put("correo", correo);
                mapa.put("totalVisitas", 0);
                mapa.put("ultimoServicio", c.getNombresServicios());
                mapa.put("ultimaFecha", c.getFechaFormateada());
                return mapa;
            });

            Map<String, Object> cliente = mapaClientes.get(telefono);
            cliente.put("totalVisitas", ((Integer) cliente.get("totalVisitas")) + 1);
        }

        return new ArrayList<>(mapaClientes.values());
    }

    @Transactional
    public boolean actualizarClienteAdmin(String telefonoActual, String nombreNuevo, String telefonoNuevo) {
        List<Cita> citas = obtenerPorTelefono(telefonoActual);
        if (citas.isEmpty()) {
            return false;
        }
        for (Cita c : citas) {
            c.setNombreCliente(nombreNuevo);
            c.setTelefonoCliente(telefonoNuevo);
            if (c.getPerfil() != null) {
                Perfil perfil = c.getPerfil();
                perfil.setNombreCompleto(nombreNuevo);
                perfil.setTelefono(telefonoNuevo);
                perfilRepositorio.save(perfil);
            }
            citaRepositorio.save(c);
        }
        return true;
    }

    @Transactional
    public Cita cancelarPorCliente(Long citaId, Long perfilId) {
        Cita cita = citaRepositorio.findById(citaId)
                .orElseThrow(() -> new IllegalStateException("Cita no encontrada."));
        if (cita.getPerfil() == null || !cita.getPerfil().getId().equals(perfilId)) {
            throw new IllegalStateException("No tienes permiso para cancelar esta cita.");
        }
        if (cita.getEstado() != EstadoCita.PENDIENTE && cita.getEstado() != EstadoCita.CONFIRMADA) {
            throw new IllegalStateException("Solo puedes cancelar citas pendientes o confirmadas.");
        }
        cita.setEstado(EstadoCita.CANCELADA);
        return citaRepositorio.save(cita);
    }

    @Transactional
    public synchronized Cita reprogramarPorCliente(Long citaId, Long perfilId, LocalDate nuevaFecha, String nuevaHora) {
        Cita cita = citaRepositorio.findById(citaId)
                .orElseThrow(() -> new IllegalStateException("Cita no encontrada."));
        if (cita.getPerfil() == null || !cita.getPerfil().getId().equals(perfilId)) {
            throw new IllegalStateException("No tienes permiso para reprogramar esta cita.");
        }
        if (cita.getEstado() == EstadoCita.CANCELADA || cita.getEstado() == EstadoCita.COMPLETADA) {
            throw new IllegalStateException("No puedes reprogramar una cita " + cita.getEstado().getEtiqueta().toLowerCase() + ".");
        }
        validarVentanaUnMes(nuevaFecha);
        String horaNormalizada = DisponibilidadServicio.formatearHora(
                DisponibilidadServicio.convertirAMinutos(nuevaHora));
        List<Long> servicioIds = cita.getServicios().stream().map(Servicio::getId).toList();
        if (!disponibilidadServicio.estaDisponible(nuevaFecha, horaNormalizada, cita.getDuracionTotalMinutos(), citaId, servicioIds)) {
            throw new IllegalStateException("Ese horario ya no está disponible. Elige otro.");
        }
        cita.setFechaCita(nuevaFecha);
        cita.setHoraCita(horaNormalizada);
        cita.setEstado(EstadoCita.REPROGRAMADA);
        return citaRepositorio.save(cita);
    }

    @Transactional(readOnly = true)
    public Optional<Cita> buscarPorId(Long id) {
        return citaRepositorio.findById(id);
    }

    @Transactional
    public Optional<Cita> actualizarEstado(Long id, EstadoCita nuevoEstado) {
        return citaRepositorio.findById(id).map(cita -> {
            EstadoCita actual = cita.getEstado();
            if (actual == EstadoCita.CANCELADA || actual == EstadoCita.COMPLETADA) {
                throw new IllegalStateException("No se puede cambiar el estado de una cita " + actual.getEtiqueta().toLowerCase() + ".");
            }
            if (actual == EstadoCita.PENDIENTE && nuevoEstado == EstadoCita.COMPLETADA) {
                throw new IllegalStateException("Confirma la cita antes de marcarla como completada.");
            }
            cita.setEstado(nuevoEstado);
            Cita guardada = citaRepositorio.save(cita);
            if (notificacionServicio != null) {
                notificacionServicio.notificarCambioCitaParaCliente(guardada);
            }
            return guardada;
        });
    }

    @Transactional
    public synchronized Optional<Cita> reprogramar(Long id, LocalDate nuevaFecha, String nuevaHora) {
        return citaRepositorio.findById(id).map(cita -> {
            if (cita.getEstado() == EstadoCita.CANCELADA || cita.getEstado() == EstadoCita.COMPLETADA) {
                throw new IllegalStateException("No se puede reprogramar una cita " + cita.getEstado().getEtiqueta().toLowerCase() + ".");
            }
            validarVentanaUnMes(nuevaFecha);
            String horaNormalizada = DisponibilidadServicio.formatearHora(
                    DisponibilidadServicio.convertirAMinutos(nuevaHora));
            List<Long> servicioIds = cita.getServicios().stream().map(Servicio::getId).toList();
            if (!disponibilidadServicio.estaDisponible(nuevaFecha, horaNormalizada, cita.getDuracionTotalMinutos(), id, servicioIds)) {
                throw new IllegalStateException("Ese horario no está disponible.");
            }
            cita.setFechaCita(nuevaFecha);
            cita.setHoraCita(horaNormalizada);
            cita.setEstado(EstadoCita.REPROGRAMADA);
            Cita guardada = citaRepositorio.save(cita);
            if (notificacionServicio != null) {
                notificacionServicio.notificarCambioCitaParaCliente(guardada);
            }
            return guardada;
        });
    }

    @Transactional
    public boolean eliminarPorId(Long id) {
        if (!citaRepositorio.existsById(id)) {
            return false;
        }
        citaRepositorio.deleteById(id);
        return true;
    }

    @Transactional(readOnly = true)
    public EstadisticasPanelDto obtenerEstadisticasPanel() {
        LocalDate hoy = LocalDate.now(ZONA_LIMA);
        List<Cita> todas = citaRepositorio.findAllByOrderByIdDesc();
        List<Cita> citasHoy = citaRepositorio.findByFechaCitaOrderByHoraCitaAsc(hoy);

        long totalHoy = citasHoy.size();
        long confirmadasHoy = citasHoy.stream()
                .filter(c -> c.getEstado() == EstadoCita.CONFIRMADA)
                .count();
        long pendientesHoy = citasHoy.stream()
                .filter(c -> c.getEstado() == EstadoCita.PENDIENTE)
                .count();

        BigDecimal ingresosHoy = citasHoy.stream()
                .filter(c -> c.getEstado() != EstadoCita.CANCELADA)
                .map(Cita::getPrecioTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int capacidadDiaria = 8;
        int ocupacion = (int) Math.min(100, Math.round(((double) totalHoy / capacidadDiaria) * 100));

        long clientesDistintos = todas.stream()
                .map(Cita::getTelefonoCliente)
                .distinct()
                .count();

        return new EstadisticasPanelDto(
                totalHoy,
                confirmadasHoy,
                pendientesHoy,
                ocupacion,
                ingresosHoy,
                clientesDistintos,
                servicioRepositorio.count()
        );
    }

    private void validarVentanaUnMes(LocalDate fecha) {
        LocalDate hoy = LocalDate.now(ZONA_LIMA);
        LocalDate limite = hoy.plusMonths(1);
        if (fecha == null || fecha.isBefore(hoy) || fecha.isAfter(limite)) {
            throw new IllegalArgumentException("Solo se permiten reservas dentro del plazo máximo de 1 mes (hasta el " + limite + ").");
        }
    }

    @Transactional
    public Cita guardar(Cita cita) {
        return citaRepositorio.save(cita);
    }

    private String generarCodigoUnico() {
        String codigo;
        do {
            String sufijo = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            codigo = "PBS-" + LocalDate.now(ZONA_LIMA).getYear() + "-" + sufijo;
        } while (citaRepositorio.existsByCodigo(codigo));
        return codigo;
    }
}
