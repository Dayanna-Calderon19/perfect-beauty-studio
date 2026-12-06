package com.perfectbeautystudio.repository;

import com.perfectbeautystudio.entity.CategoriaServicio;
import com.perfectbeautystudio.entity.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServicioRepositorio extends JpaRepository<Servicio, Long> {
    List<Servicio> findByCategoriaOrderByIdAsc(CategoriaServicio categoria);
    List<Servicio> findByCategoriaAndActivoTrueOrderByIdAsc(CategoriaServicio categoria);
    List<Servicio> findByActivoTrueOrderByIdAsc();
    List<Servicio> findByDestacadoTrueAndActivoTrueOrderByIdAsc();
}
