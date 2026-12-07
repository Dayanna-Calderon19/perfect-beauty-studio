package com.perfectbeautystudio.controller;

import com.perfectbeautystudio.service.DisponibilidadServicio;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

@ControllerAdvice
public class ConfiguracionGlobalVista {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");

    @ModelAttribute("horarioGeneralEstudio")
    public List<Map<String, String>> horarioGeneralEstudio() {
        return DisponibilidadServicio.obtenerHorarioGeneralResumido();
    }

    @ModelAttribute("fechaMaxReserva")
    public String fechaMaxReserva() {
        return LocalDate.now(ZONA_LIMA).plusMonths(1).toString();
    }
}
