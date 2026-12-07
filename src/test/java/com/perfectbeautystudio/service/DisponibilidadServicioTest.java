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
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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

    private final LocalDate fechaFuturaLunes = LocalDate.now().plusWeeks(2).with(java.time.DayOfWeek.MONDAY);
    private final LocalDate fechaFuturaDomingo = LocalDate.now().plusWeeks(2).with(java.time.DayOfWeek.SUNDAY);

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

        when(horarioServicioRepositorio.findByServicioIdInAndDiaSemanaAndActivoTrue(any(), any(Short.class)))
                .thenReturn(List.of());
        when(bloqueoAgendaRepositorio.findByFecha(any())).thenReturn(List.of());
        when(citaRepositorio.findByFechaCitaOrderByHoraCitaAsc(any())).thenReturn(List.of());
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

    @Test
    void servicio20MinutosCalculaFinExactoYSiguienteTurnoDesdeFinReal() {
        Servicio cejas = crearServicio(6L, "Diseño de cejas", 20, 20.0);
        when(servicioRepositorio.findAllById(List.of(6L))).thenReturn(List.of(cejas));

        List<Map<String, Object>> libres = disponibilidadServicio.obtenerHorarios(fechaFuturaLunes, 20, null, List.of(6L));
        assertFalse(libres.isEmpty());
        assertEquals("09:00 a.m.", libres.get(0).get("hora"));
        assertEquals("09:20 a.m.", libres.get(0).get("horaFin"));
        assertEquals(20, libres.get(0).get("duracionMinutos"));

        // Simulamos una cita de 20 min reservada a las 09:00 a.m.
        Cita existente = new Cita();
        existente.setHoraCita("09:00 a.m.");
        existente.setDuracionTotalMinutos(20);
        existente.setEstado(EstadoCita.CONFIRMADA);
        when(citaRepositorio.findByFechaCitaOrderByHoraCitaAsc(fechaFuturaLunes)).thenReturn(List.of(existente));

        assertFalse(disponibilidadServicio.estaDisponible(fechaFuturaLunes, "09:00 a.m.", 20, null, List.of(6L)));
        assertFalse(disponibilidadServicio.estaDisponible(fechaFuturaLunes, "09:15 a.m.", 20, null, List.of(6L)));
        assertTrue(disponibilidadServicio.estaDisponible(fechaFuturaLunes, "09:20 a.m.", 20, null, List.of(6L)));
    }

    @Test
    void servicios45y90y180MinutosRespetanDuracionYCierre() {
        Servicio corte = crearServicio(1L, "Corte de cabello", 45, 45.0);
        Servicio retoque = crearServicio(8L, "Retoque de raíz", 90, 90.0);
        Servicio balayage = crearServicio(9L, "Balayage", 180, 250.0);

        when(servicioRepositorio.findAllById(List.of(1L))).thenReturn(List.of(corte));
        when(servicioRepositorio.findAllById(List.of(8L))).thenReturn(List.of(retoque));
        when(servicioRepositorio.findAllById(List.of(9L))).thenReturn(List.of(balayage));

        List<Map<String, Object>> slots45 = disponibilidadServicio.obtenerHorarios(fechaFuturaLunes, 45, null, List.of(1L));
        assertEquals("09:45 a.m.", slots45.get(0).get("horaFin"));

        List<Map<String, Object>> slots90 = disponibilidadServicio.obtenerHorarios(fechaFuturaLunes, 90, null, List.of(8L));
        assertEquals("10:30 a.m.", slots90.get(0).get("horaFin"));

        // Domingo cierra a las 16:00 (04:00 p.m.): último inicio válido para 180 min es 01:00 p.m.
        List<Map<String, Object>> slots180Domingo = disponibilidadServicio.obtenerHorarios(fechaFuturaDomingo, 180, null, List.of(9L));
        String ultimaHora = (String) slots180Domingo.get(slots180Domingo.size() - 1).get("hora");
        assertEquals("01:00 p.m.", ultimaHora);
        assertFalse(disponibilidadServicio.estaDisponible(fechaFuturaDomingo, "01:15 p.m.", 180, null, List.of(9L)));
    }

    @Test
    void multiplesServiciosSumanDuracionesYCalculanHoraFin135Minutos() {
        Servicio corte = crearServicio(1L, "Corte de cabello", 45, 45.0);
        Servicio lavado = crearServicio(2L, "Lavado y secado", 30, 25.0);
        Servicio peinado = crearServicio(3L, "Peinado para evento", 60, 60.0);
        List<Long> ids = List.of(1L, 2L, 3L);

        when(servicioRepositorio.findAllById(ids)).thenReturn(List.of(corte, lavado, peinado));

        List<Map<String, Object>> slots = disponibilidadServicio.obtenerHorarios(fechaFuturaLunes, 135, null, ids);
        assertEquals("09:00 a.m.", slots.get(0).get("hora"));
        assertEquals("11:15 a.m.", slots.get(0).get("horaFin"));
        assertEquals(135, slots.get(0).get("duracionMinutos"));
    }

    @Test
    void bloqueosDeAgendaImpidenReservarEnFranjaODiaCompleto() {
        Servicio masaje = crearServicio(11L, "Masaje relajante", 60, 90.0);
        when(servicioRepositorio.findAllById(List.of(11L))).thenReturn(List.of(masaje));

        BloqueoAgenda bloqueoParcial = new BloqueoAgenda();
        bloqueoParcial.setFecha(fechaFuturaLunes);
        bloqueoParcial.setTodoElDia(false);
        bloqueoParcial.setHoraInicio(LocalTime.of(12, 0));
        bloqueoParcial.setHoraFin(LocalTime.of(14, 0));
        bloqueoParcial.setMotivo("Almuerzo");
        when(bloqueoAgendaRepositorio.findByFecha(fechaFuturaLunes)).thenReturn(List.of(bloqueoParcial));

        // 11:30 a 12:30 cruza el bloqueo de 12:00-14:00
        assertFalse(disponibilidadServicio.estaDisponible(fechaFuturaLunes, "11:30 a.m.", 60, null, List.of(11L)));
        // 02:00 p.m. ya está libre
        assertTrue(disponibilidadServicio.estaDisponible(fechaFuturaLunes, "02:00 p.m.", 60, null, List.of(11L)));

        // Bloqueo día completo
        BloqueoAgenda bloqueoDia = new BloqueoAgenda();
        bloqueoDia.setFecha(fechaFuturaLunes);
        bloqueoDia.setTodoElDia(true);
        bloqueoDia.setMotivo("Feriado");
        when(bloqueoAgendaRepositorio.findByFecha(fechaFuturaLunes)).thenReturn(List.of(bloqueoDia));
        assertFalse(disponibilidadServicio.estaDisponible(fechaFuturaLunes, "09:00 a.m.", 60, null, List.of(11L)));
    }

    @Test
    void reservaAdminYClienteCompartenMismaDisponibilidadYEvitanCruces() {
        Servicio tinte = crearServicio(7L, "Tinte completo", 120, 120.0);
        Servicio corte = crearServicio(1L, "Corte de cabello", 45, 45.0);
        when(servicioRepositorio.findAllById(List.of(7L))).thenReturn(List.of(tinte));
        when(servicioRepositorio.findAllById(List.of(1L))).thenReturn(List.of(corte));

        List<Cita> citasGuardadas = new ArrayList<>();
        when(citaRepositorio.findByFechaCitaOrderByHoraCitaAsc(fechaFuturaLunes)).thenAnswer(inv -> List.copyOf(citasGuardadas));
        when(citaRepositorio.save(any(Cita.class))).thenAnswer(inv -> {
            Cita c = inv.getArgument(0);
            citasGuardadas.add(c);
            return c;
        });

        UsuarioAutenticado admin = new UsuarioAutenticado(1L, UUID.randomUUID(), "admin@test.com", "Admin", "999111222", RolUsuario.ADMIN, true, "t");
        UsuarioAutenticado cliente = new UsuarioAutenticado(2L, UUID.randomUUID(), "cli@test.com", "Cliente", "999333444", RolUsuario.CLIENTE, true, "t");

        SolicitudCitaDto dtoAdmin = new SolicitudCitaDto();
        dtoAdmin.setNombreCliente("Camila");
        dtoAdmin.setTelefonoCliente("974000111");
        dtoAdmin.setServicioIds(List.of(7L));
        dtoAdmin.setFechaCita(fechaFuturaLunes);
        dtoAdmin.setHoraCita("09:00 a.m.");

        Cita creadaAdmin = citaServicio.crearCita(dtoAdmin, admin);
        assertEquals(120, creadaAdmin.getDuracionTotalMinutos());
        assertEquals(EstadoCita.CONFIRMADA, creadaAdmin.getEstado());

        // Cliente intenta reservar a las 10:00 a.m. (se cruza con 09:00-11:00) -> debe fallar
        SolicitudCitaDto dtoClienteConflicto = new SolicitudCitaDto();
        dtoClienteConflicto.setNombreCliente("Lucia");
        dtoClienteConflicto.setTelefonoCliente("974000222");
        dtoClienteConflicto.setServicioIds(List.of(1L));
        dtoClienteConflicto.setFechaCita(fechaFuturaLunes);
        dtoClienteConflicto.setHoraCita("10:00 a.m.");
        assertThrows(IllegalStateException.class, () -> citaServicio.crearCita(dtoClienteConflicto, cliente));

        // Cliente reserva a las 11:00 a.m. (justo al terminar tinte) -> éxito
        dtoClienteConflicto.setHoraCita("11:00 a.m.");
        Cita creadaCliente = citaServicio.crearCita(dtoClienteConflicto, cliente);
        assertEquals(45, creadaCliente.getDuracionTotalMinutos());
        assertEquals(EstadoCita.PENDIENTE, creadaCliente.getEstado());

        // Admin ya no puede reservar a las 11:15 a.m. (se cruza con 11:00-11:45)
        assertFalse(disponibilidadServicio.estaDisponible(fechaFuturaLunes, "11:15 a.m.", 45, null, List.of(1L)));
    }
}
