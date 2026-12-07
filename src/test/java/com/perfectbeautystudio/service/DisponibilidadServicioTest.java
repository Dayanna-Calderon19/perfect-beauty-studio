package com.perfectbeautystudio.service;

import com.perfectbeautystudio.dto.SolicitudCitaDto;
import com.perfectbeautystudio.entity.*;
import com.perfectbeautystudio.repository.BloqueoAgendaRepositorio;
import com.perfectbeautystudio.repository.CitaRepositorio;
import com.perfectbeautystudio.repository.HorarioServicioRepositorio;
import com.perfectbeautystudio.repository.PerfilRepositorio;
import com.perfectbeautystudio.repository.ServicioRepositorio;
import com.perfectbeautystudio.security.UsuarioAutenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DisponibilidadServicioTest {

    @Mock
    private CitaRepositorio citaRepositorio;
    @Mock
    private HorarioServicioRepositorio horarioServicioRepositorio;
    @Mock
    private BloqueoAgendaRepositorio bloqueoAgendaRepositorio;
    @Mock
    private ServicioRepositorio servicioRepositorio;
    @Mock
    private PerfilRepositorio perfilRepositorio;

    private DisponibilidadServicio disponibilidadServicio;
    private CitaServicio citaServicio;
    private ServicioCatalogoServicio servicioCatalogoServicio;

    private final LocalDate fechaFuturaLunes = LocalDate.now().plusWeeks(2).with(DayOfWeek.MONDAY);
    private final LocalDate fechaFuturaSabado = LocalDate.now().plusWeeks(2).with(DayOfWeek.SATURDAY);
    private final LocalDate fechaFuturaDomingo = LocalDate.now().plusWeeks(2).with(DayOfWeek.SUNDAY);

    @BeforeEach
    void setUp() {
        disponibilidadServicio = new DisponibilidadServicio(
                citaRepositorio,
                horarioServicioRepositorio,
                bloqueoAgendaRepositorio,
                servicioRepositorio
        );
        ReflectionTestUtils.setField(disponibilidadServicio, "capacidadPorDefecto", 1);

        citaServicio = new CitaServicio(
                citaRepositorio,
                servicioRepositorio,
                perfilRepositorio,
                disponibilidadServicio
        );

        servicioCatalogoServicio = new ServicioCatalogoServicio(
                servicioRepositorio,
                horarioServicioRepositorio,
                citaRepositorio
        );

        lenient().when(horarioServicioRepositorio.findByServicioIdInAndDiaSemana(any(), any(Short.class)))
                .thenReturn(List.of());
        lenient().when(bloqueoAgendaRepositorio.findByFecha(any())).thenReturn(List.of());
        lenient().when(citaRepositorio.findByFechaCitaOrderByHoraCitaAsc(any())).thenReturn(List.of());
    }

    private Servicio crearServicio(Long id, String nombre, int duracion, double precio) {
        Servicio s = new Servicio();
        ReflectionTestUtils.setField(s, "id", id);
        s.setNombre(nombre);
        s.setDuracionMinutos(duracion);
        s.setPrecio(BigDecimal.valueOf(precio));
        s.setActivo(true);
        return s;
    }

    private HorarioServicio crearRegla(Servicio s, short dia, String ini, String fin, int intervalo, int cap, boolean activo) {
        HorarioServicio h = new HorarioServicio();
        h.setServicio(s);
        h.setDiaSemana(dia);
        h.setHoraInicio(LocalTime.parse(ini));
        h.setHoraFin(LocalTime.parse(fin));
        h.setIntervaloMinutos(intervalo);
        h.setCapacidad(cap);
        h.setActivo(activo);
        return h;
    }

    @Test
    void escenarios1a3_horariosGeneralesEstablecimientoLunesSabadoDomingo() {
        assertArrayEquals(new int[]{9 * 60, 20 * 60}, disponibilidadServicio.horarioAtencion(fechaFuturaLunes));
        assertArrayEquals(new int[]{9 * 60, 19 * 60}, disponibilidadServicio.horarioAtencion(fechaFuturaSabado));
        assertArrayEquals(new int[]{10 * 60, 16 * 60}, disponibilidadServicio.horarioAtencion(fechaFuturaDomingo));

        Servicio lavado = crearServicio(2L, "Lavado y secado", 30, 25.0);
        when(servicioRepositorio.findAllById(List.of(2L))).thenReturn(List.of(lavado));

        List<Map<String, Object>> sabado = disponibilidadServicio.obtenerHorarios(fechaFuturaSabado, 30, null, List.of(2L));
        assertEquals("09:00 a.m.", sabado.get(0).get("hora"));
        assertEquals("06:30 p.m.", sabado.get(sabado.size() - 1).get("hora"));
        assertEquals("07:00 p.m.", sabado.get(sabado.size() - 1).get("horaFin"));
    }

    @Test
    void escenarios4y5_horarioReducidoYDiaDeshabilitadoPorServicio() {
        Servicio cejas = crearServicio(6L, "Diseño de cejas", 20, 20.0);
        when(servicioRepositorio.findAllById(List.of(6L))).thenReturn(List.of(cejas));

        HorarioServicio reducido = crearRegla(cejas, (short) 1, "10:00", "13:00", 30, 1, true);
        when(horarioServicioRepositorio.findByServicioIdInAndDiaSemana(List.of(6L), (short) 1))
                .thenReturn(List.of(reducido));

        List<Map<String, Object>> slots = disponibilidadServicio.obtenerHorarios(fechaFuturaLunes, 20, null, List.of(6L));
        assertEquals("10:00 a.m.", slots.get(0).get("hora"));
        assertEquals("12:30 p.m.", slots.get(slots.size() - 1).get("hora"));
        assertFalse(disponibilidadServicio.estaDisponible(fechaFuturaLunes, "09:00 a.m.", 20, null, List.of(6L)));

        // Día deshabilitado (domingo activo = false)
        HorarioServicio deshabilitado = crearRegla(cejas, (short) 7, "10:00", "16:00", 30, 1, false);
        when(horarioServicioRepositorio.findByServicioIdInAndDiaSemana(List.of(6L), (short) 7))
                .thenReturn(List.of(deshabilitado));
        assertTrue(disponibilidadServicio.obtenerHorarios(fechaFuturaDomingo, 20, null, List.of(6L)).isEmpty());
        assertFalse(disponibilidadServicio.estaDisponible(fechaFuturaDomingo, "10:00 a.m.", 20, null, List.of(6L)));
    }

    @Test
    void escenarios6a9_serviciosConsecutivosVentanasDiferentesIntervalosYDuracionMayorAlBloque() {
        Servicio s1 = crearServicio(3L, "Peinado para evento", 60, 60.0);
        Servicio s2 = crearServicio(8L, "Retoque de raíz", 90, 90.0);
        when(servicioRepositorio.findAllById(List.of(3L, 8L))).thenReturn(List.of(s1, s2));

        // Escenario 6 & 7: S1 09:00-15:00 (bloque 60), S2 10:00-18:00 (bloque 30) -> paso MCD = 30
        HorarioServicio r1 = crearRegla(s1, (short) 1, "09:00", "15:00", 60, 1, true);
        HorarioServicio r2 = crearRegla(s2, (short) 1, "10:00", "18:00", 30, 1, true);
        when(horarioServicioRepositorio.findByServicioIdInAndDiaSemana(List.of(3L, 8L), (short) 1))
                .thenReturn(List.of(r1, r2));

        // 09:00 -> S1 [09:00-10:00] en 09:00-15:00 y S2 [10:00-11:30] en 10:00-18:00 -> VALIDO (no descartado por intersección global)
        assertTrue(disponibilidadServicio.estaDisponible(fechaFuturaLunes, "09:00 a.m.", 150, null, List.of(3L, 8L)));
        // 09:30 -> S1 [09:30-10:30], S2 [10:30-12:00] -> VALIDO (paso 30)
        assertTrue(disponibilidadServicio.estaDisponible(fechaFuturaLunes, "09:30 a.m.", 150, null, List.of(3L, 8L)));
        // 14:30 -> S1 [14:30-15:30] excede S1 fin 15:00 -> INVALIDO
        assertFalse(disponibilidadServicio.estaDisponible(fechaFuturaLunes, "02:30 p.m.", 150, null, List.of(3L, 8L)));

        // Escenario 8: bloque 60, duración 90 -> inicios cada 60 min reservando 90 min
        when(servicioRepositorio.findAllById(List.of(8L))).thenReturn(List.of(s2));
        when(horarioServicioRepositorio.findByServicioIdInAndDiaSemana(List.of(8L), (short) 1))
                .thenReturn(List.of(crearRegla(s2, (short) 1, "09:00", "20:00", 60, 1, true)));
        List<Map<String, Object>> bloque60Dur90 = disponibilidadServicio.obtenerHorarios(fechaFuturaLunes, 90, null, List.of(8L));
        assertEquals("09:00 a.m.", bloque60Dur90.get(0).get("hora"));
        assertEquals("10:30 a.m.", bloque60Dur90.get(0).get("horaFin"));
        assertEquals("10:00 a.m.", bloque60Dur90.get(1).get("hora"));

        // Escenario 9: 45 + 30 = 75 min (10:00 -> 11:15) y 180 + 45 = 225 min (10:00 -> 13:45)
        Servicio corte = crearServicio(1L, "Corte de cabello", 45, 45.0);
        Servicio lavado = crearServicio(2L, "Lavado y secado", 30, 25.0);
        Servicio balayage = crearServicio(9L, "Balayage", 180, 250.0);
        when(servicioRepositorio.findAllById(List.of(1L, 2L))).thenReturn(List.of(corte, lavado));
        when(servicioRepositorio.findAllById(List.of(9L, 1L))).thenReturn(List.of(balayage, corte));

        List<Map<String, Object>> s75 = disponibilidadServicio.obtenerHorarios(fechaFuturaLunes, 75, null, List.of(1L, 2L));
        Map<String, Object> slot10 = s75.stream().filter(m -> "10:00 a.m.".equals(m.get("hora"))).findFirst().orElseThrow();
        assertEquals("11:15 a.m.", slot10.get("horaFin"));

        List<Map<String, Object>> s225 = disponibilidadServicio.obtenerHorarios(fechaFuturaLunes, 225, null, List.of(9L, 1L));
        Map<String, Object> slot10b = s225.stream().filter(m -> "10:00 a.m.".equals(m.get("hora"))).findFirst().orElseThrow();
        assertEquals("01:45 p.m.", slot10b.get("horaFin"));
    }

    @Test
    void escenarios10a13_cierreExactoExcesoCapacidadPorServicioYSolapamientoParcial() {
        Servicio corte = crearServicio(1L, "Corte de cabello", 45, 45.0);
        Servicio lavado = crearServicio(2L, "Lavado y secado", 30, 25.0);
        Servicio balayage = crearServicio(9L, "Balayage", 180, 250.0);
        when(servicioRepositorio.findAllById(List.of(9L))).thenReturn(List.of(balayage));
        when(servicioRepositorio.findAllById(List.of(1L, 2L))).thenReturn(List.of(corte, lavado));
        when(servicioRepositorio.findAllById(List.of(1L))).thenReturn(List.of(corte));

        // Escenario 10 & 11: Domingo cierre 16:00 -> 13:00 + 180 = 16:00 exacto válido, 13:15 excede
        assertTrue(disponibilidadServicio.estaDisponible(fechaFuturaDomingo, "01:00 p.m.", 180, null, List.of(9L)));
        assertFalse(disponibilidadServicio.estaDisponible(fechaFuturaDomingo, "01:15 p.m.", 180, null, List.of(9L)));

        // Escenario 12 & 13: Corte cap 2, Lavado cap 1. Cita existente: Corte 09:00-09:45 + Lavado 09:45-10:15
        when(horarioServicioRepositorio.findByServicioIdInAndDiaSemana(any(), any(Short.class)))
                .thenReturn(List.of(
                        crearRegla(corte, (short) 1, "09:00", "20:00", 15, 2, true),
                        crearRegla(lavado, (short) 1, "09:00", "20:00", 15, 1, true)
                ));
        Cita existente = new Cita();
        existente.setHoraCita("09:00 a.m.");
        existente.setDuracionTotalMinutos(75);
        existente.setServicios(List.of(corte, lavado));
        existente.setEstado(EstadoCita.CONFIRMADA);
        when(citaRepositorio.findByFechaCitaOrderByHoraCitaAsc(fechaFuturaLunes)).thenReturn(List.of(existente));

        // Segundo Corte solo a las 09:00 -> capacidad 2 -> LIBRE
        assertTrue(disponibilidadServicio.estaDisponible(fechaFuturaLunes, "09:00 a.m.", 45, null, List.of(1L)));
        // Segundo Corte + Lavado a las 09:00 -> tramo Lavado [09:45-10:15] tiene cap 1 ocupada -> OCUPADO
        assertFalse(disponibilidadServicio.estaDisponible(fechaFuturaLunes, "09:00 a.m.", 75, null, List.of(1L, 2L)));
        // Corte + Lavado a las 09:30 -> Lavado [10:15-10:45] no se solapa con [09:45-10:15] y Corte cap 2 -> LIBRE
        assertTrue(disponibilidadServicio.estaDisponible(fechaFuturaLunes, "09:30 a.m.", 75, null, List.of(1L, 2L)));
    }

    @Test
    void escenarios14y15_modificacionHorariosAdminYConservacionCitasConfirmadas() {
        Servicio corte = crearServicio(1L, "Corte de cabello", 45, 45.0);
        when(servicioRepositorio.findById(1L)).thenReturn(Optional.of(corte));
        when(horarioServicioRepositorio.findByServicioIdAndDiaSemana(any(), any(Short.class))).thenReturn(Optional.empty());
        when(horarioServicioRepositorio.save(any(HorarioServicio.class))).thenAnswer(inv -> inv.getArgument(0));

        // Fuera de horario general (Domingo hasta 18:00 > 16:00) debe rechazar
        List<Map<String, Object>> invalido = new ArrayList<>();
        for (int d = 1; d <= 7; d++) {
            invalido.add(Map.of(
                    "diaSemana", d,
                    "horaInicio", "09:00",
                    "horaFin", d == 7 ? "18:00" : "19:00",
                    "intervaloMinutos", 30,
                    "capacidad", 1,
                    "activo", true
            ));
        }
        assertThrows(IllegalArgumentException.class, () -> servicioCatalogoServicio.guardarHorarios(1L, invalido));

        // Horario válido más reducido en Lunes (11:00 - 18:00) cuando ya hay cita confirmada a las 09:00 a.m.
        Cita confirmada = new Cita();
        confirmada.setCodigo("PBS-2026-TEST01");
        confirmada.setFechaCita(fechaFuturaLunes);
        confirmada.setHoraCita("09:00 a.m.");
        confirmada.setDuracionTotalMinutos(45);
        confirmada.setServicios(List.of(corte));
        confirmada.setEstado(EstadoCita.CONFIRMADA);
        when(citaRepositorio.findAllByOrderByIdDesc()).thenReturn(List.of(confirmada));

        List<Map<String, Object>> valido = new ArrayList<>();
        for (int d = 1; d <= 7; d++) {
            valido.add(Map.of(
                    "diaSemana", d,
                    "horaInicio", d == 1 ? "11:00" : "10:00",
                    "horaFin", d == 7 ? "16:00" : "18:00",
                    "intervaloMinutos", 30,
                    "capacidad", 1,
                    "activo", true
            ));
        }
        List<HorarioServicio> guardados = servicioCatalogoServicio.guardarHorarios(1L, valido);
        assertEquals(7, guardados.size());

        // Se detecta la advertencia sin eliminar ni modificar la cita confirmada
        List<String> advertencias = servicioCatalogoServicio.detectarConflictosHorarios(1L, guardados);
        assertFalse(advertencias.isEmpty());
        assertTrue(advertencias.get(0).contains("PBS-2026-TEST01"));
        assertEquals(EstadoCita.CONFIRMADA, confirmada.getEstado());
    }

    @Test
    void escenario16_dosSolicitudesSimultaneasUltimaCapacidadDisponible() throws Exception {
        Servicio tinte = crearServicio(7L, "Tinte completo", 120, 120.0);
        when(servicioRepositorio.findAllById(List.of(7L))).thenReturn(List.of(tinte));

        List<Cita> bdEnMemoria = new ArrayList<>();
        when(citaRepositorio.findByFechaCitaOrderByHoraCitaAsc(fechaFuturaLunes))
                .thenAnswer(inv -> List.copyOf(bdEnMemoria));
        when(citaRepositorio.save(any(Cita.class))).thenAnswer(inv -> {
            Cita c = inv.getArgument(0);
            bdEnMemoria.add(c);
            return c;
        });

        UsuarioAutenticado cli1 = new UsuarioAutenticado(10L, UUID.randomUUID(), "c1@test.com", "C1", "999000111", RolUsuario.CLIENTE, true, "t");
        UsuarioAutenticado cli2 = new UsuarioAutenticado(11L, UUID.randomUUID(), "c2@test.com", "C2", "999000222", RolUsuario.CLIENTE, true, "t");

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch listos = new CountDownLatch(2);
        CountDownLatch disparar = new CountDownLatch(1);
        AtomicInteger exitos = new AtomicInteger(0);
        AtomicInteger conflictos = new AtomicInteger(0);

        Runnable tarea1 = () -> {
            SolicitudCitaDto dto = new SolicitudCitaDto();
            dto.setNombreCliente("Cliente Uno");
            dto.setTelefonoCliente("974000111");
            dto.setServicioIds(List.of(7L));
            dto.setFechaCita(fechaFuturaLunes);
            dto.setHoraCita("10:00 a.m.");
            try {
                listos.countDown();
                disparar.await();
                citaServicio.crearCita(dto, cli1);
                exitos.incrementAndGet();
            } catch (IllegalStateException ex) {
                conflictos.incrementAndGet();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        };

        Runnable tarea2 = () -> {
            SolicitudCitaDto dto = new SolicitudCitaDto();
            dto.setNombreCliente("Cliente Dos");
            dto.setTelefonoCliente("974000222");
            dto.setServicioIds(List.of(7L));
            dto.setFechaCita(fechaFuturaLunes);
            dto.setHoraCita("10:00 a.m.");
            try {
                listos.countDown();
                disparar.await();
                citaServicio.crearCita(dto, cli2);
                exitos.incrementAndGet();
            } catch (IllegalStateException ex) {
                conflictos.incrementAndGet();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        };

        Future<?> f1 = pool.submit(tarea1);
        Future<?> f2 = pool.submit(tarea2);
        listos.await();
        disparar.countDown();
        f1.get();
        f2.get();
        pool.shutdown();

        assertEquals(1, exitos.get());
        assertEquals(1, conflictos.get());
        assertEquals(1, bdEnMemoria.size());
    }
}
