package com.perfectbeautystudio.repository;

import com.perfectbeautystudio.entity.BloqueoAgenda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BloqueoAgendaRepositorio extends JpaRepository<BloqueoAgenda, Long> {
    List<BloqueoAgenda> findByFecha(LocalDate fecha);
    List<BloqueoAgenda> findByFechaGreaterThanEqualOrderByFechaAscHoraInicioAsc(LocalDate fecha);
}
