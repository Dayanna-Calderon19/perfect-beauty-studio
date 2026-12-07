package com.perfectbeautystudio.service;

import com.perfectbeautystudio.entity.BloqueoAgenda;
import com.perfectbeautystudio.entity.Cita;
import com.perfectbeautystudio.entity.EstadoCita;
import com.perfectbeautystudio.entity.HorarioServicio;
import com.perfectbeautystudio.entity.Servicio;
import com.perfectbeautystudio.repository.BloqueoAgendaRepositorio;
import com.perfectbeautystudio.repository.CitaRepositorio;
import com.perfectbeautystudio.repository.HorarioServicioRepositorio;
import com.perfectbeautystudio.repository.ServicioRepositorio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

@Service
public class DisponibilidadServicio {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");
    private static final int PASO_DINAMICO_MINUTOS = 15;
    private final CitaRepositorio citaRepositorio;
    private final HorarioServicioRepositorio horarioServicioRepositorio;
    private final BloqueoAgendaRepositorio bloqueoAgendaRepositorio;
    private final ServicioRepositorio servicioRepositorio;

    @Value("${booking.capacity:1}")
    private int capacidadPorDefecto;

    public DisponibilidadServicio(CitaRepositorio citaRepositorio,
                                  HorarioServicioRepositorio horarioServicioRepositorio,
                                  BloqueoAgendaRepositorio bloqueoAgendaRepositorio,
                                  ServicioRepositorio servicioRepositorio) {
        this.citaRepositorio = citaRepositorio;
        this.horarioServicioRepositorio = horarioServicioRepositorio;
        this.bloqueoAgendaRepositorio = bloqueoAgendaRepositorio;
        this.servicioRepositorio = servicioRepositorio;
    }

    public int[] horarioAtencion(LocalDate fecha) {
        DayOfWeek dia = fecha.getDayOfWeek();
        if (dia == DayOfWeek.SUNDAY) {
            return new int[]{10 * 60, 16 * 60};
        }
        if (dia == DayOfWeek.SATURDAY) {
            return new int[]{9 * 60, 18 * 60};
        }
        return new int[]{9 * 60, 20 * 60};
    }

    public static int convertirAMinutos(String horaTexto) {
        String[] partes = horaTexto.trim().toLowerCase().split("[:\\s]+");
        int horas = Integer.parseInt(partes[0]);
        int minutos = Integer.parseInt(partes[1]);
        boolean esPm = partes.length > 2 && partes[2].startsWith("p");
        if (horas == 12) {
            horas = 0;
        }
        if (esPm) {
            horas += 12;
        }
        return horas * 60 + minutos;
    }

    public static String formatearHora(int minutosTotales) {
        int hora24 = minutosTotales / 60;
        int hora12 = hora24 % 12 == 0 ? 12 : hora24 % 12;
        return String.format("%02d:%02d %s", hora12, minutosTotales % 60, hora24 >= 12 ? "p.m." : "a.m.");
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> obtenerHorarios(LocalDate fecha, int duracion, Long excluirCitaId) {
        return obtenerHorarios(fecha, duracion, excluirCitaId, null);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> obtenerHorarios(LocalDate fecha, int duracion, Long excluirCitaId, List<Long> servicioIds) {
        int duracionEfectiva = resolverDuracionEfectiva(duracion, servicioIds);
        if (duracionEfectiva <= 0) {
            return List.of();
        }

        int[] reglas = resolverReglasDia(fecha, servicioIds);
        int inicioDia = reglas[0];
        int finDia = reglas[1];
        int capacidad = reglas[2];
        int paso = reglas[3];

        if (finDia <= inicioDia || inicioDia + duracionEfectiva > finDia) {
            return List.of();
        }

        LocalDate hoy = LocalDate.now(ZONA_LIMA);
        int minutosAhora = minutosActualesLima();
        List<BloqueoAgenda> bloqueos = bloqueoAgendaRepositorio.findByFecha(fecha);
        List<Cita> citasActivas = obtenerCitasActivas(fecha, excluirCitaId);

        TreeSet<Integer> candidatos = new TreeSet<>();
        for (int t = inicioDia; t + duracionEfectiva <= finDia; t += paso) {
            candidatos.add(t);
        }
        for (Cita c : citasActivas) {
            int finCita = convertirAMinutos(c.getHoraCita()) + Math.max(c.getDuracionTotalMinutos(), 1);
            if (finCita >= inicioDia && finCita + duracionEfectiva <= finDia) {
                candidatos.add(finCita);
            }
        }
        for (BloqueoAgenda b : bloqueos) {
            if (!b.isTodoElDia() && b.getHoraFin() != null) {
                int bFin = b.getHoraFin().getHour() * 60 + b.getHoraFin().getMinute();
                if (bFin >= inicioDia && bFin + duracionEfectiva <= finDia) {
                    candidatos.add(bFin);
                }
            }
        }

        List<Map<String, Object>> resultado = new ArrayList<>();
        for (int inicioBloque : candidatos) {
            int finBloque = inicioBloque + duracionEfectiva;
            String motivo = evaluarDisponibilidadBloque(
                    fecha, inicioBloque, finBloque, hoy, minutosAhora, capacidad, bloqueos, citasActivas);

            Map<String, Object> bloque = new LinkedHashMap<>();
            bloque.put("hora", formatearHora(inicioBloque));
            bloque.put("horaFin", formatearHora(finBloque));
            bloque.put("duracionMinutos", duracionEfectiva);
            bloque.put("disponible", motivo.isEmpty());
            bloque.put("motivo", motivo);
            resultado.add(bloque);
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public boolean estaDisponible(LocalDate fecha, String hora, int duracion, Long excluirCitaId) {
        return estaDisponible(fecha, hora, duracion, excluirCitaId, null);
    }

    @Transactional(readOnly = true)
    public boolean estaDisponible(LocalDate fecha, String hora, int duracion, Long excluirCitaId, List<Long> servicioIds) {
        try {
            int duracionEfectiva = resolverDuracionEfectiva(duracion, servicioIds);
            if (duracionEfectiva <= 0) {
                return false;
            }
            int inicioBloque = convertirAMinutos(hora);
            int finBloque = inicioBloque + duracionEfectiva;
            int[] reglas = resolverReglasDia(fecha, servicioIds);
            if (reglas[1] <= reglas[0] || inicioBloque < reglas[0] || finBloque > reglas[1]) {
                return false;
            }
            LocalDate hoy = LocalDate.now(ZONA_LIMA);
            int minutosAhora = minutosActualesLima();
            List<BloqueoAgenda> bloqueos = bloqueoAgendaRepositorio.findByFecha(fecha);
            List<Cita> citasActivas = obtenerCitasActivas(fecha, excluirCitaId);
            return evaluarDisponibilidadBloque(
                    fecha, inicioBloque, finBloque, hoy, minutosAhora, reglas[2], bloqueos, citasActivas).isEmpty();
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private int resolverDuracionEfectiva(int duracionSolicitada, List<Long> servicioIds) {
        if (servicioIds != null && !servicioIds.isEmpty()) {
            List<Servicio> servicios = servicioRepositorio.findAllById(servicioIds);
            int suma = servicios.stream()
                    .filter(Servicio::isActivo)
                    .mapToInt(Servicio::getDuracionMinutos)
                    .sum();
            if (suma > 0) {
                return suma;
            }
        }
        return Math.max(duracionSolicitada, 0);
    }

    private int[] resolverReglasDia(LocalDate fecha, List<Long> servicioIds) {
        int[] horario = horarioAtencion(fecha);
        int capacidad = capacidadPorDefecto;
        int paso = PASO_DINAMICO_MINUTOS;

        if (servicioIds != null && !servicioIds.isEmpty()) {
            short diaSemana = (short) fecha.getDayOfWeek().getValue();
            List<HorarioServicio> reglas = horarioServicioRepositorio
                    .findByServicioIdInAndDiaSemanaAndActivoTrue(servicioIds, diaSemana);

            if (!reglas.isEmpty()) {
                int inicioMin = reglas.stream()
                        .mapToInt(r -> r.getHoraInicio().getHour() * 60 + r.getHoraInicio().getMinute())
                        .max()
                        .orElse(horario[0]);
                int finMax = reglas.stream()
                        .mapToInt(r -> r.getHoraFin().getHour() * 60 + r.getHoraFin().getMinute())
                        .min()
                        .orElse(horario[1]);
                horario = new int[]{inicioMin, finMax};
                capacidad = reglas.stream().mapToInt(HorarioServicio::getCapacidad).min().orElse(capacidad);
                int intervaloRegla = reglas.stream().mapToInt(HorarioServicio::getIntervaloMinutos).min().orElse(paso);
                paso = Math.max(5, Math.min(PASO_DINAMICO_MINUTOS, intervaloRegla));
            }
        }
        return new int[]{horario[0], horario[1], capacidad, paso};
    }

    private List<Cita> obtenerCitasActivas(LocalDate fecha, Long excluirCitaId) {
        return citaRepositorio.findByFechaCitaOrderByHoraCitaAsc(fecha).stream()
                .filter(c -> c.getEstado() != EstadoCita.CANCELADA)
                .filter(c -> c.getHoraCita() != null)
                .filter(c -> excluirCitaId == null || !excluirCitaId.equals(c.getId()))
                .toList();
    }

    private int minutosActualesLima() {
        LocalTime ahora = LocalTime.now(ZONA_LIMA);
        return ahora.getHour() * 60 + ahora.getMinute();
    }

    private String evaluarDisponibilidadBloque(LocalDate fecha,
                                               int inicioBloque,
                                               int finBloque,
                                               LocalDate hoy,
                                               int minutosAhora,
                                               int capacidad,
                                               List<BloqueoAgenda> bloqueos,
                                               List<Cita> citasActivas) {
        if (fecha.isBefore(hoy) || (fecha.equals(hoy) && inicioBloque <= minutosAhora)) {
            return "Horario pasado";
        }
        for (BloqueoAgenda b : bloqueos) {
            if (b.isTodoElDia()) {
                return "Bloqueado: " + b.getMotivo();
            }
            if (b.getHoraInicio() != null && b.getHoraFin() != null) {
                int bIni = b.getHoraInicio().getHour() * 60 + b.getHoraInicio().getMinute();
                int bFin = b.getHoraFin().getHour() * 60 + b.getHoraFin().getMinute();
                if (inicioBloque < bFin && bIni < finBloque) {
                    return "Bloqueado: " + b.getMotivo();
                }
            }
        }
        long traslapes = citasActivas.stream().filter(c -> {
            int inicioCita = convertirAMinutos(c.getHoraCita());
            int finCita = inicioCita + Math.max(c.getDuracionTotalMinutos(), 1);
            return inicioBloque < finCita && inicioCita < finBloque;
        }).count();
        if (traslapes >= capacidad) {
            return "Ocupado";
        }
        return "";
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> obtenerDiasDisponibles(LocalDate desde, int cantidadDias, int duracion, List<Long> servicioIds) {
        List<Map<String, Object>> salida = new ArrayList<>();
        for (int i = 0; i < cantidadDias; i++) {
            LocalDate dia = desde.plusDays(i);
            long libres = obtenerHorarios(dia, duracion, null, servicioIds).stream()
                    .filter(b -> Boolean.TRUE.equals(b.get("disponible")))
                    .count();
            salida.add(Map.of("fecha", dia.toString(), "disponibles", libres));
        }
        return salida;
    }
}
