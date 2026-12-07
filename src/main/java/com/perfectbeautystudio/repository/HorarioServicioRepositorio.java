package com.perfectbeautystudio.repository;

import com.perfectbeautystudio.entity.HorarioServicio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HorarioServicioRepositorio extends JpaRepository<HorarioServicio, Long> {
    List<HorarioServicio> findByServicioIdOrderByDiaSemanaAsc(Long servicioId);
    List<HorarioServicio> findByServicioIdInAndDiaSemana(List<Long> servicioIds, short diaSemana);
    List<HorarioServicio> findByServicioIdInAndDiaSemanaAndActivoTrue(List<Long> servicioIds, short diaSemana);
    Optional<HorarioServicio> findByServicioIdAndDiaSemana(Long servicioId, short diaSemana);
}
