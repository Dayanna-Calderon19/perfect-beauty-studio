package com.perfectbeautystudio.repository;

import com.perfectbeautystudio.model.Appointment;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class AppointmentRepository {
    private final Map<Long, Appointment> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Appointment save(Appointment appointment) {
        if (appointment.getId() == null) {
            appointment.setId(idGenerator.getAndIncrement());
            if (appointment.getCode() == null) {
                appointment.setCode("PBS-" + String.format("%04d", appointment.getId()));
            }
        }
        storage.put(appointment.getId(), appointment);
        return appointment;
    }

    public Optional<Appointment> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<Appointment> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Appointment::getId).reversed())
                .collect(Collectors.toList());
    }

    public List<Appointment> findByDate(LocalDate date) {
        return storage.values().stream()
                .filter(a -> date.equals(a.getAppointmentDate()))
                .sorted(Comparator.comparing(Appointment::getAppointmentTime))
                .collect(Collectors.toList());
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    public long count() {
        return storage.size();
    }
}
