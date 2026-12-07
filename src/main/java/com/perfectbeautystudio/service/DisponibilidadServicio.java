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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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

    public static int[] horarioAtencionDia(short diaSemana) {
        if (diaSemana == DayOfWeek.SUNDAY.getValue()) {
            return new int[]{10 * 60, 16 * 60};
        }
        if (diaSemana == DayOfWeek.SATURDAY.getValue()) {
            return new int[]{9 * 60, 19 * 60};
        }
        return new int[]{9 * 60, 20 * 60};
    }

    public int[] horarioAtencion(LocalDate fecha) {
        return horarioAtencionDia((short) fecha.getDayOfWeek().getValue());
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

    public static List<Map<String, String>> obtenerHorarioGeneralResumido() {
        int[] lv = horarioAtencionDia((short) DayOfWeek.MONDAY.getValue());
        int[] sab = horarioAtencionDia((short) DayOfWeek.SATURDAY.getValue());
        int[] dom = horarioAtencionDia((short) DayOfWeek.SUNDAY.getValue());
        return List.of(
                Map.of("dias", "Lunes - Viernes", "horas", formatearHora(lv[0]) + " - " + formatearHora(lv[1])),
                Map.of("dias", "Sábados", "horas", formatearHora(sab[0]) + " - " + formatearHora(sab[1])),
                Map.of("dias", "Domingos", "horas", formatearHora(dom[0]) + " - " + formatearHora(dom[1]))
        );
    }

    private record VentanaServicio(Long servicioId, int duracion, int inicio, int fin, int intervalo, int capacidad, boolean tieneRegla) {}
    private record TramoCita(Long servicioId, int inicio, int fin) {}

    @Transactional(readOnly = true)
    public List<Map<String, Object>> obtenerHorarios(LocalDate fecha, int duracion, Long excluirCitaId) {
        return obtenerHorarios(fecha, duracion, excluirCitaId, null);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> obtenerHorarios(LocalDate fecha, int duracion, Long excluirCitaId, List<Long> servicioIds) {
        int[] horarioGeneral = horarioAtencion(fecha);
        List<VentanaServicio> plan = construirPlanServicios(fecha, duracion, servicioIds, horarioGeneral);
        if (plan.isEmpty()) {
            return List.of();
        }

        int duracionTotal = plan.stream().mapToInt(VentanaServicio::duracion).sum();
        if (duracionTotal <= 0 || horarioGeneral[0] + duracionTotal > horarioGeneral[1]) {
            return List.of();
        }

        boolean usaReglasExplicitas = plan.stream().anyMatch(VentanaServicio::tieneRegla);
        int paso = calcularPasoGeneracion(plan, usaReglasExplicitas);

        VentanaServicio primero = plan.get(0);
        int inicioGeneracion = primero.inicio();
        int finGeneracion = Math.min(horarioGeneral[1] - duracionTotal, primero.fin() - primero.duracion());
        if (finGeneracion < inicioGeneracion) {
            return List.of();
        }

        LocalDate hoy = LocalDate.now(ZONA_LIMA);
        if (fecha == null || fecha.isBefore(hoy) || fecha.isAfter(hoy.plusMonths(1))) {
            return List.of();
        }
        int minutosAhora = minutosActualesLima();
        List<BloqueoAgenda> bloqueos = bloqueoAgendaRepositorio.findByFecha(fecha);
        List<Cita> citasActivas = obtenerCitasActivas(fecha, excluirCitaId);
        List<List<TramoCita>> tramosCitas = citasActivas.stream().map(this::extraerTramosCita).toList();

        TreeSet<Integer> candidatos = new TreeSet<>();
        for (int t = inicioGeneracion; t <= finGeneracion; t += paso) {
            candidatos.add(t);
        }
        if (!usaReglasExplicitas || paso <= PASO_DINAMICO_MINUTOS) {
            for (Cita c : citasActivas) {
                int finCita = convertirAMinutos(c.getHoraCita()) + Math.max(c.getDuracionTotalMinutos(), 1);
                if (finCita >= inicioGeneracion && finCita <= finGeneracion) {
                    candidatos.add(finCita);
                }
            }
            for (BloqueoAgenda b : bloqueos) {
                if (!b.isTodoElDia() && b.getHoraFin() != null) {
                    int bFin = b.getHoraFin().getHour() * 60 + b.getHoraFin().getMinute();
                    if (bFin >= inicioGeneracion && bFin <= finGeneracion) {
                        candidatos.add(bFin);
                    }
                }
            }
        }

        List<Map<String, Object>> resultado = new ArrayList<>();
        for (int inicioBloque : candidatos) {
            int finBloque = inicioBloque + duracionTotal;
            String motivo = evaluarDisponibilidadPlan(
                    fecha, inicioBloque, finBloque, horarioGeneral, plan, hoy, minutosAhora, bloqueos, tramosCitas);

            Map<String, Object> bloque = new LinkedHashMap<>();
            bloque.put("hora", formatearHora(inicioBloque));
            bloque.put("horaFin", formatearHora(finBloque));
            bloque.put("duracionMinutos", duracionTotal);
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
            int[] horarioGeneral = horarioAtencion(fecha);
            List<VentanaServicio> plan = construirPlanServicios(fecha, duracion, servicioIds, horarioGeneral);
            if (plan.isEmpty()) {
                return false;
            }
            int duracionTotal = plan.stream().mapToInt(VentanaServicio::duracion).sum();
            if (duracionTotal <= 0) {
                return false;
            }
            int inicioBloque = convertirAMinutos(hora);
            int finBloque = inicioBloque + duracionTotal;
            if (inicioBloque < horarioGeneral[0] || finBloque > horarioGeneral[1]) {
                return false;
            }
            LocalDate hoy = LocalDate.now(ZONA_LIMA);
            int minutosAhora = minutosActualesLima();
            List<BloqueoAgenda> bloqueos = bloqueoAgendaRepositorio.findByFecha(fecha);
            List<List<TramoCita>> tramosCitas = obtenerCitasActivas(fecha, excluirCitaId).stream()
                    .map(this::extraerTramosCita)
                    .toList();
            return evaluarDisponibilidadPlan(
                    fecha, inicioBloque, finBloque, horarioGeneral, plan, hoy, minutosAhora, bloqueos, tramosCitas).isEmpty();
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private List<VentanaServicio> construirPlanServicios(LocalDate fecha, int duracionSolicitada,
                                                         List<Long> servicioIds, int[] horarioGeneral) {
        if (servicioIds == null || servicioIds.isEmpty()) {
            if (duracionSolicitada <= 0) {
                return List.of();
            }
            return List.of(new VentanaServicio(null, duracionSolicitada, horarioGeneral[0], horarioGeneral[1],
                    PASO_DINAMICO_MINUTOS, capacidadPorDefecto, false));
        }

        Map<Long, Servicio> mapaServicios = new HashMap<>();
        for (Servicio s : servicioRepositorio.findAllById(servicioIds)) {
            if (s.isActivo()) {
                mapaServicios.put(s.getId(), s);
            }
        }
        List<Servicio> ordenados = servicioIds.stream()
                .map(mapaServicios::get)
                .filter(Objects::nonNull)
                .toList();
        if (ordenados.isEmpty()) {
            return List.of();
        }

        short diaSemana = (short) fecha.getDayOfWeek().getValue();
        Map<Long, HorarioServicio> mapaReglas = new HashMap<>();
        for (HorarioServicio r : horarioServicioRepositorio.findByServicioIdInAndDiaSemana(servicioIds, diaSemana)) {
            if (r.getServicio() != null && r.getServicio().getId() != null) {
                mapaReglas.put(r.getServicio().getId(), r);
            }
        }

        List<VentanaServicio> plan = new ArrayList<>();
        for (Servicio s : ordenados) {
            HorarioServicio regla = mapaReglas.get(s.getId());
            if (regla != null && !regla.isActivo()) {
                return List.of();
            }
            int ini = horarioGeneral[0];
            int fin = horarioGeneral[1];
            int intervalo = PASO_DINAMICO_MINUTOS;
            int capacidad = capacidadPorDefecto;
            boolean tieneRegla = false;
            if (regla != null) {
                int rIni = regla.getHoraInicio().getHour() * 60 + regla.getHoraInicio().getMinute();
                int rFin = regla.getHoraFin().getHour() * 60 + regla.getHoraFin().getMinute();
                ini = Math.max(horarioGeneral[0], rIni);
                fin = Math.min(horarioGeneral[1], rFin);
                intervalo = Math.max(5, regla.getIntervaloMinutos());
                capacidad = Math.max(1, regla.getCapacidad());
                tieneRegla = true;
            }
            if (fin - ini < s.getDuracionMinutos()) {
                return List.of();
            }
            plan.add(new VentanaServicio(s.getId(), s.getDuracionMinutos(), ini, fin, intervalo, capacidad, tieneRegla));
        }
        return plan;
    }

    private int calcularPasoGeneracion(List<VentanaServicio> plan, boolean usaReglasExplicitas) {
        if (!usaReglasExplicitas) {
            return PASO_DINAMICO_MINUTOS;
        }
        int paso = 0;
        for (VentanaServicio v : plan) {
            if (v.tieneRegla()) {
                paso = (paso == 0) ? v.intervalo() : mcd(paso, v.intervalo());
            }
        }
        return Math.max(5, paso == 0 ? PASO_DINAMICO_MINUTOS : paso);
    }

    private int mcd(int a, int b) {
        int x = Math.abs(a);
        int y = Math.abs(b);
        while (y != 0) {
            int tmp = x % y;
            x = y;
            y = tmp;
        }
        return Math.max(1, x);
    }

    private List<TramoCita> extraerTramosCita(Cita cita) {
        int cursor = convertirAMinutos(cita.getHoraCita());
        List<Servicio> srvs = cita.getServicios();
        if (srvs == null || srvs.isEmpty()) {
            int dur = Math.max(cita.getDuracionTotalMinutos(), 1);
            return List.of(new TramoCita(null, cursor, cursor + dur));
        }
        List<TramoCita> tramos = new ArrayList<>();
        for (Servicio s : srvs) {
            int dur = Math.max(s.getDuracionMinutos(), 1);
            tramos.add(new TramoCita(s.getId(), cursor, cursor + dur));
            cursor += dur;
        }
        return tramos;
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

    private String evaluarDisponibilidadPlan(LocalDate fecha,
                                            int inicioBloque,
                                            int finBloque,
                                            int[] horarioGeneral,
                                            List<VentanaServicio> plan,
                                            LocalDate hoy,
                                            int minutosAhora,
                                            List<BloqueoAgenda> bloqueos,
                                            List<List<TramoCita>> tramosCitas) {
        if (fecha.isBefore(hoy) || (fecha.equals(hoy) && inicioBloque <= minutosAhora)) {
            return "Horario pasado";
        }
        if (inicioBloque < horarioGeneral[0] || finBloque > horarioGeneral[1]) {
            return "Fuera de horario general";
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
        int cursor = inicioBloque;
        for (VentanaServicio v : plan) {
            int tramoInicio = cursor;
            int tramoFin = cursor + v.duracion();
            if (tramoInicio < v.inicio() || tramoFin > v.fin()) {
                return "Fuera de horario del servicio";
            }
            long traslapes = tramosCitas.stream()
                    .filter(lista -> lista.stream().anyMatch(t ->
                            (t.servicioId() == null || v.servicioId() == null || t.servicioId().equals(v.servicioId()))
                                    && tramoInicio < t.fin() && t.inicio() < tramoFin))
                    .count();
            if (traslapes >= v.capacidad()) {
                return "Ocupado";
            }
            cursor = tramoFin;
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
