package com.perfectbeautystudio.service;

import com.perfectbeautystudio.model.Appointment;
import com.perfectbeautystudio.model.AppointmentStatus;
import com.perfectbeautystudio.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;

/** Calcula qué horarios están libres u ocupados según las citas ya registradas. */
@Service
public class AvailabilityService {
    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    private final AppointmentRepository repository;

    @Value("${booking.capacity:1}")
    private int capacity;

    @Value("${booking.slot-minutes:60}")
    private int slotMinutes;

    public AvailabilityService(AppointmentRepository repository) {
        this.repository = repository;
    }

    /** Horario de atención en minutos desde medianoche: {apertura, cierre}. */
    public int[] businessHours(LocalDate d) {
        DayOfWeek w = d.getDayOfWeek();
        if (w == DayOfWeek.SUNDAY) return new int[]{10 * 60, 16 * 60};
        if (w == DayOfWeek.SATURDAY) return new int[]{9 * 60, 18 * 60};
        return new int[]{9 * 60, 20 * 60};
    }

    public static int parse(String t) {
        String[] p = t.trim().toLowerCase().split("[:\\s]+");
        int h = Integer.parseInt(p[0]);
        int m = Integer.parseInt(p[1]);
        boolean pm = p.length > 2 && p[2].startsWith("p");
        if (h == 12) h = 0;
        if (pm) h += 12;
        return h * 60 + m;
    }

    public static String format(int minutes) {
        int h24 = minutes / 60;
        int h12 = h24 % 12 == 0 ? 12 : h24 % 12;
        return String.format("%02d:%02d %s", h12, minutes % 60, h24 >= 12 ? "p.m." : "a.m.");
    }

    public List<Map<String, Object>> slots(LocalDate date, int duration, Long excludeId) {
        int dur = Math.max(duration, slotMinutes);
        int[] hours = businessHours(date);
        LocalDate today = LocalDate.now(LIMA);
        LocalTime now = LocalTime.now(LIMA);
        int nowMin = now.getHour() * 60 + now.getMinute();

        List<Appointment> active = repository.findByDate(date).stream()
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELADA)
                .filter(a -> a.getAppointmentTime() != null)
                .filter(a -> excludeId == null || !excludeId.equals(a.getId()))
                .toList();

        List<Map<String, Object>> result = new ArrayList<>();
        for (int start = hours[0]; start + dur <= hours[1]; start += slotMinutes) {
            final int s = start, e = start + dur;
            String reason = "";
            if (date.isBefore(today) || (date.equals(today) && s <= nowMin)) {
                reason = "Horario pasado";
            } else {
                long overlaps = active.stream().filter(a -> {
                    int as = parse(a.getAppointmentTime());
                    int ae = as + Math.max(a.getTotalDurationMinutes(), slotMinutes);
                    return s < ae && as < e;
                }).count();
                if (overlaps >= capacity) reason = "Ocupado";
            }
            Map<String, Object> slot = new LinkedHashMap<>();
            slot.put("time", format(s));
            slot.put("available", reason.isEmpty());
            slot.put("reason", reason);
            result.add(slot);
        }
        return result;
    }

    public boolean isAvailable(LocalDate date, String time, int duration, Long excludeId) {
        try {
            String normalized = format(parse(time));
            return slots(date, duration, excludeId).stream()
                    .anyMatch(s -> normalized.equals(s.get("time")) && Boolean.TRUE.equals(s.get("available")));
        } catch (RuntimeException ex) {
            return false;
        }
    }

    /** Disponibilidad resumida de los próximos días (para saltar al siguiente día libre). */
    public List<Map<String, Object>> days(LocalDate from, int count, int duration) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            LocalDate d = from.plusDays(i);
            long free = slots(d, duration, null).stream().filter(s -> Boolean.TRUE.equals(s.get("available"))).count();
            out.add(Map.of("date", d.toString(), "available", free));
        }
        return out;
    }
}
