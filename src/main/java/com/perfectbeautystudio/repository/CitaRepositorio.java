package com.perfectbeautystudio.repository;

import com.perfectbeautystudio.entity.Cita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface CitaRepositorio extends JpaRepository<Cita, Long> {
    List<Cita> findAllByOrderByIdDesc();
    List<Cita> findByFechaCitaOrderByHoraCitaAsc(LocalDate fechaCita);
    List<Cita> findByPerfilIdOrderByIdDesc(Long perfilId);
    List<Cita> findByPerfilIdOrderByFechaCitaDescHoraCitaDesc(Long perfilId);
    boolean existsByCodigo(String codigo);
}
