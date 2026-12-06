package com.perfectbeautystudio.service;

import com.perfectbeautystudio.entity.BloqueoAgenda;
import com.perfectbeautystudio.entity.Cita;
import com.perfectbeautystudio.entity.EstadoCita;
import com.perfectbeautystudio.entity.HorarioServicio;
import com.perfectbeautystudio.repository.BloqueoAgendaRepositorio;
import com.perfectbeautystudio.repository.CitaRepositorio;
import com.perfectbeautystudio.repository.HorarioServicioRepositorio;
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

@Service
public class DisponibilidadServicio {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");
    private final CitaRepositorio citaRepositorio;
    private final HorarioServicioRepositorio horarioServicioRepositorio;
    private final BloqueoAgendaRepositorio bloqueoAgendaRepositorio;

    @Value("${booking.capacity:1}")
    private int capacidadPorDefecto;

    @Value("${booking.slot-minutes:60}")
    private int minutosBloquePorDefecto;

    public DisponibilidadServicio(CitaRepositorio citaRepositorio,
                                  HorarioServicioRepositorio horarioServicioRepositorio,
                                  BloqueoAgendaRepositorio bloqueoAgendaRepositorio) {
        this.citaRepositorio = citaRepositorio;
        this.horarioServicioRepositorio = horarioServicioRepositorio;
        this.bloqueoAgendaRepositorio = bloqueoAgendaRepositorio;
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
        int[] horario = horarioAtencion(fecha);
        int intervalo = minutosBloquePorDefecto;
        int capacidad = capacidadPorDefecto;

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
                intervalo = reglas.stream().mapToInt(HorarioServicio::getIntervaloMinutos).min().orElse(intervalo);
                capacidad = reglas.stream().mapToInt(HorarioServicio::getCapacidad).min().orElse(capacidad);
            }
        }

        if (horario[1] <= horario[0]) {
            return List.of();
        }

        int duracionEfectiva = Math.max(duracion, intervalo);
        final int intervaloEfectivo = intervalo;
        LocalDate hoy = LocalDate.now(ZONA_LIMA);
        LocalTime ahora = LocalTime.now(ZONA_LIMA);
        int minutosAhora = ahora.getHour() * 60 + ahora.getMinute();

        List<BloqueoAgenda> bloqueos = bloqueoAgendaRepositorio.findByFecha(fecha);

        List<Cita> citasActivas = citaRepositorio.findByFechaCitaOrderByHoraCitaAsc(fecha).stream()
                .filter(c -> c.getEstado() != EstadoCita.CANCELADA)
                .filter(c -> c.getHoraCita() != null)
                .filter(c -> excluirCitaId == null || !excluirCitaId.equals(c.getId()))
                .toList();

        List<Map<String, Object>> resultado = new ArrayList<>();
        for (int inicio = horario[0]; inicio + duracionEfectiva <= horario[1]; inicio += intervalo) {
            final int inicioBloque = inicio;
            final int finBloque = inicio + duracionEfectiva;
            String motivo = "";

            if (fecha.isBefore(hoy) || (fecha.equals(hoy) && inicioBloque <= minutosAhora)) {
                motivo = "Horario pasado";
            } else {
                OptionalBloqueo: {
                    for (BloqueoAgenda b : bloqueos) {
                        if (b.isTodoElDia()) {
                            motivo = "Bloqueado: " + b.getMotivo();
                            break OptionalBloqueo;
                        }
                        if (b.getHoraInicio() != null && b.getHoraFin() != null) {
                            int bIni = b.getHoraInicio().getHour() * 60 + b.getHoraInicio().getMinute();
                            int bFin = b.getHoraFin().getHour() * 60 + b.getHoraFin().getMinute();
                            if (inicioBloque < bFin && bIni < finBloque) {
                                motivo = "Bloqueado: " + b.getMotivo();
                                break OptionalBloqueo;
                            }
                        }
                    }
                    long traslapes = citasActivas.stream().filter(c -> {
                        int inicioCita = convertirAMinutos(c.getHoraCita());
                        int finCita = inicioCita + Math.max(c.getDuracionTotalMinutos(), intervaloEfectivo);
                        return inicioBloque < finCita && inicioCita < finBloque;
                    }).count();
                    if (traslapes >= capacidad) {
                        motivo = "Ocupado";
                    }
                }
            }

            Map<String, Object> bloque = new LinkedHashMap<>();
            bloque.put("hora", formatearHora(inicioBloque));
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
            String horaNormalizada = formatearHora(convertirAMinutos(hora));
            return obtenerHorarios(fecha, duracion, excluirCitaId, servicioIds).stream()
                    .anyMatch(b -> horaNormalizada.equals(b.get("hora")) && Boolean.TRUE.equals(b.get("disponible")));
        } catch (RuntimeException ex) {
            return false;
        }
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
