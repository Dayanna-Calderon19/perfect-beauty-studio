package com.perfectbeautystudio.service;

import com.perfectbeautystudio.entity.CategoriaServicio;
import com.perfectbeautystudio.entity.Cita;
import com.perfectbeautystudio.entity.EstadoCita;
import com.perfectbeautystudio.entity.HorarioServicio;
import com.perfectbeautystudio.entity.Servicio;
import com.perfectbeautystudio.repository.CitaRepositorio;
import com.perfectbeautystudio.repository.HorarioServicioRepositorio;
import com.perfectbeautystudio.repository.ServicioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ServicioCatalogoServicio {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");
    private final ServicioRepositorio servicioRepositorio;
    private final HorarioServicioRepositorio horarioServicioRepositorio;
    private final CitaRepositorio citaRepositorio;

    public ServicioCatalogoServicio(ServicioRepositorio servicioRepositorio,
                                   HorarioServicioRepositorio horarioServicioRepositorio,
                                   CitaRepositorio citaRepositorio) {
        this.servicioRepositorio = servicioRepositorio;
        this.horarioServicioRepositorio = horarioServicioRepositorio;
        this.citaRepositorio = citaRepositorio;
    }

    @Transactional(readOnly = true)
    public List<Servicio> obtenerTodos() {
        return servicioRepositorio.findAll();
    }

    @Transactional(readOnly = true)
    public List<Servicio> obtenerActivos() {
        return servicioRepositorio.findByActivoTrueOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public List<Servicio> obtenerPorCategoria(CategoriaServicio categoria) {
        return servicioRepositorio.findByCategoriaAndActivoTrueOrderByIdAsc(categoria);
    }

    @Transactional(readOnly = true)
    public List<Servicio> obtenerDestacados() {
        return servicioRepositorio.findByDestacadoTrueAndActivoTrueOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public Optional<Servicio> obtenerPorId(Long id) {
        return servicioRepositorio.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Servicio> obtenerPorIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return servicioRepositorio.findAllById(ids);
    }

    @Transactional
    public Servicio guardarServicio(Servicio servicio) {
        validarServicio(servicio.getNombre(), servicio.getDuracionMinutos(), servicio.getPrecio(), servicio.getId());
        return servicioRepositorio.save(servicio);
    }

    @Transactional
    public Optional<Servicio> actualizarServicio(Long id, String nombre, CategoriaServicio categoria,
                                               String descripcion, int duracionMinutos, BigDecimal precio,
                                               String urlImagen, boolean destacado) {
        return servicioRepositorio.findById(id).map(servicio -> {
            validarServicio(nombre, duracionMinutos, precio, id);
            servicio.setNombre(nombre.trim());
            servicio.setCategoria(categoria);
            servicio.setDescripcion(descripcion.trim());
            servicio.setDuracionMinutos(duracionMinutos);
            servicio.setPrecio(precio);
            if (urlImagen != null && !urlImagen.isBlank()) {
                servicio.setUrlImagen(urlImagen.trim());
            }
            servicio.setDestacado(destacado);
            return servicioRepositorio.save(servicio);
        });
    }

    @Transactional
    public Optional<Servicio> alternarActivo(Long id) {
        return servicioRepositorio.findById(id).map(servicio -> {
            servicio.setActivo(!servicio.isActivo());
            return servicioRepositorio.save(servicio);
        });
    }

    @Transactional(readOnly = true)
    public List<HorarioServicio> obtenerHorarios(Long servicioId) {
        return horarioServicioRepositorio.findByServicioIdOrderByDiaSemanaAsc(servicioId);
    }

    @Transactional
    public List<HorarioServicio> guardarHorarios(Long servicioId, List<Map<String, Object>> reglas) {
        Servicio servicio = servicioRepositorio.findById(servicioId)
                .orElseThrow(() -> new IllegalArgumentException("Servicio no encontrado."));

        if (reglas == null || reglas.size() != 7) {
            throw new IllegalArgumentException("Debes enviar la configuración de los 7 días de la semana.");
        }

        Set<Short> diasVistos = new HashSet<>();
        List<HorarioServicio> guardados = new ArrayList<>();
        for (Map<String, Object> regla : reglas) {
            short diaSemana = Short.parseShort(regla.get("diaSemana").toString());
            if (diaSemana < 1 || diaSemana > 7) {
                throw new IllegalArgumentException("Día de semana inválido (debe ser 1 a 7).");
            }
            if (!diasVistos.add(diaSemana)) {
                throw new IllegalArgumentException("Día de semana duplicado en la configuración.");
            }
            LocalTime inicio = LocalTime.parse(regla.get("horaInicio").toString());
            LocalTime fin = LocalTime.parse(regla.get("horaFin").toString());
            if (!fin.isAfter(inicio)) {
                throw new IllegalArgumentException("La hora de fin debe ser posterior a la hora de inicio.");
            }

            int[] limiteGeneral = DisponibilidadServicio.horarioAtencionDia(diaSemana);
            int iniMin = inicio.getHour() * 60 + inicio.getMinute();
            int finMin = fin.getHour() * 60 + fin.getMinute();
            if (iniMin < limiteGeneral[0] || finMin > limiteGeneral[1]) {
                throw new IllegalArgumentException(
                        "El horario del día " + nombreDia(diaSemana) + " debe estar dentro del horario general ("
                                + DisponibilidadServicio.formatearHora(limiteGeneral[0]) + " - "
                                + DisponibilidadServicio.formatearHora(limiteGeneral[1]) + ").");
            }

            int intervalo = regla.get("intervaloMinutos") != null
                    ? Integer.parseInt(regla.get("intervaloMinutos").toString())
                    : 60;
            if (intervalo < 15 || intervalo > 180) {
                throw new IllegalArgumentException("El bloque o intervalo debe estar entre 15 y 180 minutos.");
            }

            boolean activo = regla.get("activo") == null || Boolean.parseBoolean(regla.get("activo").toString());
            int capacidad = regla.get("capacidad") != null
                    ? Integer.parseInt(regla.get("capacidad").toString())
                    : 1;
            if (activo && (capacidad < 1 || capacidad > 20)) {
                throw new IllegalArgumentException("La capacidad para días activos debe estar entre 1 y 20.");
            }
            if (!activo && capacidad < 1) {
                capacidad = 1;
            }

            HorarioServicio horario = horarioServicioRepositorio
                    .findByServicioIdAndDiaSemana(servicioId, diaSemana)
                    .orElseGet(HorarioServicio::new);
            horario.setServicio(servicio);
            horario.setDiaSemana(diaSemana);
            horario.setHoraInicio(inicio);
            horario.setHoraFin(fin);
            horario.setIntervaloMinutos(intervalo);
            horario.setCapacidad(capacidad);
            horario.setActivo(activo);
            guardados.add(horarioServicioRepositorio.save(horario));
        }
        return guardados;
    }

    @Transactional(readOnly = true)
    public List<String> detectarConflictosHorarios(Long servicioId, List<HorarioServicio> reglasGuardadas) {
        LocalDate hoy = LocalDate.now(ZONA_LIMA);
        Map<Short, HorarioServicio> porDia = reglasGuardadas.stream()
                .collect(Collectors.toMap(HorarioServicio::getDiaSemana, h -> h, (a, b) -> a));

        List<Cita> futuras = citaRepositorio.findAllByOrderByIdDesc().stream()
                .filter(c -> c.getEstado() != EstadoCita.CANCELADA && c.getEstado() != EstadoCita.COMPLETADA)
                .filter(c -> c.getFechaCita() != null && !c.getFechaCita().isBefore(hoy))
                .filter(c -> c.getServicios() != null && c.getServicios().stream().anyMatch(s -> servicioId.equals(s.getId())))
                .toList();

        List<String> advertencias = new ArrayList<>();
        for (Cita c : futuras) {
            short dia = (short) c.getFechaCita().getDayOfWeek().getValue();
            HorarioServicio regla = porDia.get(dia);
            if (regla == null) continue;
            if (!regla.isActivo()) {
                advertencias.add("Cita " + c.getCodigo() + " (" + c.getFechaFormateada() + " " + c.getHoraCita() + ") queda en un día deshabilitado.");
                continue;
            }
            int cursor = DisponibilidadServicio.convertirAMinutos(c.getHoraCita());
            for (Servicio s : c.getServicios()) {
                int tramoIni = cursor;
                int tramoFin = cursor + Math.max(s.getDuracionMinutos(), 1);
                if (servicioId.equals(s.getId())) {
                    int rIni = regla.getHoraInicio().getHour() * 60 + regla.getHoraInicio().getMinute();
                    int rFin = regla.getHoraFin().getHour() * 60 + regla.getHoraFin().getMinute();
                    if (tramoIni < rIni || tramoFin > rFin) {
                        advertencias.add("Cita " + c.getCodigo() + " (" + c.getFechaFormateada() + " " + c.getHoraCita() + ") queda fuera del nuevo horario.");
                    }
                }
                cursor = tramoFin;
            }
        }
        return advertencias;
    }

    private String nombreDia(short dia) {
        return switch (dia) {
            case 1 -> "Lunes";
            case 2 -> "Martes";
            case 3 -> "Miércoles";
            case 4 -> "Jueves";
            case 5 -> "Viernes";
            case 6 -> "Sábado";
            case 7 -> "Domingo";
            default -> "Día " + dia;
        };
    }

    private void validarServicio(String nombre, int duracionMinutos, BigDecimal precio, Long idActual) {
        if (nombre == null || nombre.trim().length() < 3) {
            throw new IllegalArgumentException("El nombre del servicio debe tener al menos 3 caracteres.");
        }
        if (duracionMinutos < 10) {
            throw new IllegalArgumentException("La duración mínima del servicio es de 10 minutos.");
        }
        if (precio == null || precio.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
        boolean duplicado = servicioRepositorio.findAll().stream()
                .anyMatch(s -> s.getNombre().equalsIgnoreCase(nombre.trim())
                        && (idActual == null || !s.getId().equals(idActual)));
        if (duplicado) {
            throw new IllegalStateException("Ya existe un servicio registrado con ese nombre.");
        }
    }
}
