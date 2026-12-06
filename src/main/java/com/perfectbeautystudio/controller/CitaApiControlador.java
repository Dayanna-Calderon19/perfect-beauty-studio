package com.perfectbeautystudio.controller;

import com.perfectbeautystudio.dto.ActualizacionEstadoDto;
import com.perfectbeautystudio.dto.EstadisticasPanelDto;
import com.perfectbeautystudio.dto.SolicitudCitaDto;
import com.perfectbeautystudio.entity.*;
import com.perfectbeautystudio.repository.BloqueoAgendaRepositorio;
import com.perfectbeautystudio.security.UsuarioAutenticado;
import com.perfectbeautystudio.service.CitaServicio;
import com.perfectbeautystudio.service.DisponibilidadServicio;
import com.perfectbeautystudio.service.PerfilServicio;
import com.perfectbeautystudio.service.ServicioCatalogoServicio;
import com.perfectbeautystudio.service.SupabaseStorageServicio;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@RestController
@RequestMapping("/api")
public class CitaApiControlador {

    private final CitaServicio citaServicio;
    private final ServicioCatalogoServicio servicioCatalogoServicio;
    private final DisponibilidadServicio disponibilidadServicio;
    private final BloqueoAgendaRepositorio bloqueoAgendaRepositorio;
    private final PerfilServicio perfilServicio;
    private final SupabaseStorageServicio supabaseStorageServicio;

    public CitaApiControlador(CitaServicio citaServicio,
                              ServicioCatalogoServicio servicioCatalogoServicio,
                              DisponibilidadServicio disponibilidadServicio,
                              BloqueoAgendaRepositorio bloqueoAgendaRepositorio,
                              PerfilServicio perfilServicio,
                              SupabaseStorageServicio supabaseStorageServicio) {
        this.citaServicio = citaServicio;
        this.servicioCatalogoServicio = servicioCatalogoServicio;
        this.disponibilidadServicio = disponibilidadServicio;
        this.bloqueoAgendaRepositorio = bloqueoAgendaRepositorio;
        this.perfilServicio = perfilServicio;
        this.supabaseStorageServicio = supabaseStorageServicio;
    }

    @PostMapping("/citas")
    public ResponseEntity<?> crearCita(@Valid @RequestBody SolicitudCitaDto solicitud,
                                       @AuthenticationPrincipal UsuarioAutenticado usuarioActual) {
        try {
            Cita creada = citaServicio.crearCita(solicitud, usuarioActual);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "exito", true,
                    "mensaje", "Tu cita ha sido reservada con éxito.",
                    "cita", creada
            ));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/citas")
    public List<Cita> listarCitas() {
        return citaServicio.obtenerTodas();
    }

    @GetMapping("/mis-citas")
    public List<Cita> listarMisCitas(@AuthenticationPrincipal UsuarioAutenticado usuarioActual) {
        return citaServicio.obtenerPorPerfil(usuarioActual.getPerfilId());
    }

    @PostMapping("/mis-citas/{id}/cancelar")
    public ResponseEntity<?> cancelarMiCita(@PathVariable Long id,
                                            @AuthenticationPrincipal UsuarioAutenticado usuarioActual) {
        try {
            Cita cancelada = citaServicio.cancelarPorCliente(id, usuarioActual.getPerfilId());
            return ResponseEntity.ok(Map.of("exito", true, "mensaje", "Tu cita fue cancelada correctamente.", "cita", cancelada));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }
    }

    @PutMapping("/mis-citas/{id}/reprogramar")
    public ResponseEntity<?> reprogramarMiCita(@PathVariable Long id,
                                               @RequestBody Map<String, String> payload,
                                               @AuthenticationPrincipal UsuarioAutenticado usuarioActual) {
        try {
            LocalDate nuevaFecha = LocalDate.parse(payload.get("nuevaFecha"));
            String nuevaHora = payload.get("nuevaHora");
            Cita reprogramada = citaServicio.reprogramarPorCliente(id, usuarioActual.getPerfilId(), nuevaFecha, nuevaHora);
            return ResponseEntity.ok(Map.of(
                    "exito", true,
                    "mensaje", "Cita reprogramada para el " + reprogramada.getFechaFormateada() + " a las " + reprogramada.getHoraCita(),
                    "cita", reprogramada
            ));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(Map.of("error", "Datos de reprogramación inválidos."));
        }
    }

    @PatchMapping("/citas/{id}/status")
    public ResponseEntity<?> actualizarEstadoCita(@PathVariable Long id,
                                                  @Valid @RequestBody ActualizacionEstadoDto dto) {
        try {
            EstadoCita nuevoEstado = EstadoCita.valueOf(dto.getEstado().toUpperCase());
            return citaServicio.actualizarEstado(id, nuevoEstado)
                    .<ResponseEntity<?>>map(cita -> ResponseEntity.ok(Map.of(
                            "exito", true,
                            "mensaje", "Estado actualizado a " + nuevoEstado.getEtiqueta(),
                            "cita", cita
                    )))
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", "Estado no válido."));
        }
    }

    @PutMapping("/citas/{id}/reschedule")
    public ResponseEntity<?> reprogramarCita(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        try {
            LocalDate nuevaFecha = LocalDate.parse(payload.get("nuevaFecha"));
            String nuevaHora = payload.get("nuevaHora");
            return citaServicio.reprogramar(id, nuevaFecha, nuevaHora)
                    .<ResponseEntity<?>>map(cita -> ResponseEntity.ok(Map.of(
                            "exito", true,
                            "mensaje", "Cita reprogramada para el " + cita.getFechaFormateada() + " a las " + cita.getHoraCita(),
                            "cita", cita
                    )))
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(Map.of("error", "Datos de reprogramación inválidos."));
        }
    }

    @DeleteMapping("/citas/{id}")
    public ResponseEntity<?> eliminarCita(@PathVariable Long id) {
        if (citaServicio.eliminarPorId(id)) {
            return ResponseEntity.ok(Map.of("exito", true, "mensaje", "Cita eliminada correctamente."));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/disponibilidad")
    public List<Map<String, Object>> obtenerDisponibilidad(@RequestParam String date,
                                                           @RequestParam(defaultValue = "60") int duration,
                                                           @RequestParam(required = false) List<Long> servicioIds,
                                                           @RequestParam(required = false) Long excluirCitaId) {
        return disponibilidadServicio.obtenerHorarios(LocalDate.parse(date), duration, excluirCitaId, servicioIds);
    }

    @GetMapping("/disponibilidad/dias")
    public List<Map<String, Object>> obtenerDiasDisponibles(@RequestParam String from,
                                                            @RequestParam(defaultValue = "30") int days,
                                                            @RequestParam(defaultValue = "60") int duration,
                                                            @RequestParam(required = false) List<Long> servicioIds) {
        return disponibilidadServicio.obtenerDiasDisponibles(LocalDate.parse(from), Math.min(days, 90), duration, servicioIds);
    }

    @GetMapping("/stats")
    public EstadisticasPanelDto obtenerEstadisticas() {
        return citaServicio.obtenerEstadisticasPanel();
    }

    @GetMapping("/servicios")
    public List<Servicio> listarServicios() {
        return servicioCatalogoServicio.obtenerActivos();
    }

    @PostMapping("/servicios/imagen")
    public ResponseEntity<?> subirImagenServicio(@RequestParam("archivo") MultipartFile archivo) {
        try {
            String urlPublica = supabaseStorageServicio.subirImagenServicio(archivo);
            return ResponseEntity.ok(Map.of("exito", true, "url", urlPublica));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/servicios")
    public ResponseEntity<?> crearServicio(@RequestBody Map<String, Object> payload) {
        try {
            Servicio servicio = new Servicio();
            servicio.setNombre(payload.get("nombre").toString());
            servicio.setCategoria(CategoriaServicio.valueOf(payload.get("categoria").toString()));
            servicio.setDescripcion(payload.get("descripcion").toString().trim());
            servicio.setDuracionMinutos(Integer.parseInt(payload.get("duracionMinutos").toString()));
            servicio.setPrecio(new BigDecimal(payload.get("precio").toString()));
            Object img = payload.get("urlImagen");
            servicio.setUrlImagen(img != null && !img.toString().isBlank()
                    ? img.toString().trim()
                    : "https://images.unsplash.com/photo-1560066984-138dadb4c035?auto=format&fit=crop&w=600&q=80");
            servicio.setActivo(true);
            servicio.setDestacado(Boolean.parseBoolean(String.valueOf(payload.getOrDefault("destacado", false))));

            Servicio guardado = servicioCatalogoServicio.guardarServicio(servicio);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("exito", true, "servicio", guardado));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(Map.of("error", "Error al crear servicio: " + ex.getMessage()));
        }
    }

    @PutMapping("/servicios/{id}")
    public ResponseEntity<?> actualizarServicio(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        try {
            String nombre = payload.get("nombre").toString();
            CategoriaServicio categoria = CategoriaServicio.valueOf(payload.get("categoria").toString());
            String descripcion = payload.get("descripcion").toString();
            int duracion = Integer.parseInt(payload.get("duracionMinutos").toString());
            BigDecimal precio = new BigDecimal(payload.get("precio").toString());
            String urlImagen = payload.get("urlImagen") != null ? payload.get("urlImagen").toString() : null;
            boolean destacado = Boolean.parseBoolean(String.valueOf(payload.getOrDefault("destacado", false)));

            return servicioCatalogoServicio.actualizarServicio(id, nombre, categoria, descripcion, duracion, precio, urlImagen, destacado)
                    .<ResponseEntity<?>>map(s -> ResponseEntity.ok(Map.of("exito", true, "servicio", s)))
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(Map.of("error", "Error al actualizar servicio: " + ex.getMessage()));
        }
    }

    @PatchMapping("/servicios/{id}/toggle")
    public ResponseEntity<?> alternarServicioActivo(@PathVariable Long id) {
        return servicioCatalogoServicio.alternarActivo(id)
                .<ResponseEntity<?>>map(servicio -> ResponseEntity.ok(Map.of("exito", true, "activo", servicio.isActivo())))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/servicios/{id}/horarios")
    public List<HorarioServicio> obtenerHorariosServicio(@PathVariable Long id) {
        return servicioCatalogoServicio.obtenerHorarios(id);
    }

    @PutMapping("/servicios/{id}/horarios")
    public ResponseEntity<?> guardarHorariosServicio(@PathVariable Long id,
                                                     @RequestBody List<Map<String, Object>> reglas) {
        try {
            List<HorarioServicio> guardados = servicioCatalogoServicio.guardarHorarios(id, reglas);
            return ResponseEntity.ok(Map.of("exito", true, "horarios", guardados));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/bloqueos")
    public List<BloqueoAgenda> listarBloqueos() {
        return bloqueoAgendaRepositorio.findByFechaGreaterThanEqualOrderByFechaAscHoraInicioAsc(LocalDate.now());
    }

    @PostMapping("/bloqueos")
    public ResponseEntity<?> crearBloqueo(@RequestBody Map<String, Object> payload) {
        try {
            LocalDate fecha = LocalDate.parse(payload.get("fecha").toString());
            boolean todoElDia = Boolean.parseBoolean(String.valueOf(payload.getOrDefault("todoElDia", true)));
            String motivo = payload.get("motivo") != null ? payload.get("motivo").toString().trim() : "";
            if (motivo.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "El motivo del bloqueo es obligatorio."));
            }

            BloqueoAgenda bloqueo = new BloqueoAgenda();
            bloqueo.setFecha(fecha);
            bloqueo.setTodoElDia(todoElDia);
            bloqueo.setMotivo(motivo);
            if (!todoElDia) {
                LocalTime inicio = LocalTime.parse(payload.get("horaInicio").toString());
                LocalTime fin = LocalTime.parse(payload.get("horaFin").toString());
                if (!fin.isAfter(inicio)) {
                    return ResponseEntity.badRequest().body(Map.of("error", "La hora de fin debe ser posterior a la hora de inicio."));
                }
                bloqueo.setHoraInicio(inicio);
                bloqueo.setHoraFin(fin);
            }

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("exito", true, "bloqueo", bloqueoAgendaRepositorio.save(bloqueo)));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo registrar el bloqueo: " + ex.getMessage()));
        }
    }

    @DeleteMapping("/bloqueos/{id}")
    public ResponseEntity<?> eliminarBloqueo(@PathVariable Long id) {
        if (!bloqueoAgendaRepositorio.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        bloqueoAgendaRepositorio.deleteById(id);
        return ResponseEntity.ok(Map.of("exito", true));
    }

    @GetMapping("/clientes")
    public List<Map<String, Object>> listarClientes() {
        List<Cita> citas = citaServicio.obtenerTodas();
        Map<String, Map<String, Object>> mapaClientes = new LinkedHashMap<>();

        for (Cita c : citas) {
            String telefono = c.getTelefonoCliente() != null ? c.getTelefonoCliente() : "Sin teléfono";
            mapaClientes.computeIfAbsent(telefono, k -> {
                Map<String, Object> mapa = new LinkedHashMap<>();
                mapa.put("nombre", c.getNombreCliente());
                mapa.put("telefono", telefono);
                mapa.put("correo", c.getCorreoCliente() != null && !c.getCorreoCliente().isBlank() ? c.getCorreoCliente() : "No registrado");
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

    @GetMapping("/clientes/{telefono}/citas")
    public List<Cita> listarHistorialCliente(@PathVariable String telefono) {
        return citaServicio.obtenerPorTelefono(telefono);
    }

    @PutMapping("/perfil")
    public ResponseEntity<?> actualizarPerfil(@AuthenticationPrincipal UsuarioAutenticado usuarioActual,
                                              @RequestBody Map<String, String> payload,
                                              HttpServletRequest request,
                                              HttpServletResponse response) {
        try {
            UsuarioAutenticado actualizado = perfilServicio.actualizarDatos(
                    usuarioActual,
                    payload.get("nombreCompleto"),
                    payload.get("telefono"),
                    request,
                    response
            );
            return ResponseEntity.ok(Map.of(
                    "exito", true,
                    "mensaje", "Datos actualizados correctamente.",
                    "nombreCompleto", actualizado.getNombreCompleto(),
                    "telefono", actualizado.getTelefono()
            ));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PutMapping("/perfil/contrasena")
    public ResponseEntity<?> actualizarContrasena(@AuthenticationPrincipal UsuarioAutenticado usuarioActual,
                                                  @RequestBody Map<String, String> payload) {
        try {
            perfilServicio.cambiarContrasena(
                    usuarioActual,
                    payload.get("nuevaContrasena"),
                    payload.get("confirmarContrasena")
            );
            return ResponseEntity.ok(Map.of("exito", true, "mensaje", "Contraseña actualizada correctamente."));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/reportes/{tipo}")
    public ResponseEntity<byte[]> descargarReporteCsv(@PathVariable String tipo) {
        StringBuilder csv = new StringBuilder("\uFEFF");
        String nombreArchivo = "reporte-" + tipo.toLowerCase() + ".csv";

        switch (tipo.toLowerCase()) {
            case "citas" -> {
                csv.append("Codigo,Cliente,Telefono,Servicios,Fecha,Hora,DuracionMin,Total,Estado\n");
                for (Cita c : citaServicio.obtenerTodas()) {
                    csv.append(escaparCsv(c.getCodigo())).append(',')
                            .append(escaparCsv(c.getNombreCliente())).append(',')
                            .append(escaparCsv(c.getTelefonoCliente())).append(',')
                            .append(escaparCsv(c.getNombresServicios())).append(',')
                            .append(escaparCsv(c.getFechaFormateada())).append(',')
                            .append(escaparCsv(c.getHoraCita())).append(',')
                            .append(c.getDuracionTotalMinutos()).append(',')
                            .append(c.getPrecioTotal()).append(',')
                            .append(escaparCsv(c.getEstado().getEtiqueta())).append('\n');
                }
            }
            case "clientes" -> {
                csv.append("Cliente,Telefono,Correo,TotalVisitas,UltimoServicio,UltimaFecha\n");
                for (Map<String, Object> cl : listarClientes()) {
                    csv.append(escaparCsv(String.valueOf(cl.get("nombre")))).append(',')
                            .append(escaparCsv(String.valueOf(cl.get("telefono")))).append(',')
                            .append(escaparCsv(String.valueOf(cl.get("correo")))).append(',')
                            .append(cl.get("totalVisitas")).append(',')
                            .append(escaparCsv(String.valueOf(cl.get("ultimoServicio")))).append(',')
                            .append(escaparCsv(String.valueOf(cl.get("ultimaFecha")))).append('\n');
                }
            }
            case "servicios" -> {
                csv.append("ID,Nombre,Categoria,DuracionMin,Precio,Activo,Destacado\n");
                for (Servicio s : servicioCatalogoServicio.obtenerTodos()) {
                    csv.append(s.getId()).append(',')
                            .append(escaparCsv(s.getNombre())).append(',')
                            .append(escaparCsv(s.getCategoria().getNombreVisible())).append(',')
                            .append(s.getDuracionMinutos()).append(',')
                            .append(s.getPrecio()).append(',')
                            .append(s.isActivo() ? "Si" : "No").append(',')
                            .append(s.isDestacado() ? "Si" : "No").append('\n');
                }
            }
            case "ingresos" -> {
                csv.append("Fecha,Codigo,Cliente,Servicios,Estado,Monto\n");
                for (Cita c : citaServicio.obtenerTodas()) {
                    if (c.getEstado() != EstadoCita.CANCELADA) {
                        csv.append(escaparCsv(c.getFechaFormateada())).append(',')
                                .append(escaparCsv(c.getCodigo())).append(',')
                                .append(escaparCsv(c.getNombreCliente())).append(',')
                                .append(escaparCsv(c.getNombresServicios())).append(',')
                                .append(escaparCsv(c.getEstado().getEtiqueta())).append(',')
                                .append(c.getPrecioTotal()).append('\n');
                    }
                }
            }
            default -> {
                return ResponseEntity.badRequest().build();
            }
        }

        byte[] bytes = csv.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombreArchivo + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(bytes);
    }

    private String escaparCsv(String valor) {
        if (valor == null) {
            return "\"\"";
        }
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }
}
