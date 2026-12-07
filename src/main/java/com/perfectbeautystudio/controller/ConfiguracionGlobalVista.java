package com.perfectbeautystudio.controller;

import com.perfectbeautystudio.service.DisponibilidadServicio;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;
import java.util.Map;

@ControllerAdvice
public class ConfiguracionGlobalVista {

    @ModelAttribute("horarioGeneralEstudio")
    public List<Map<String, String>> horarioGeneralEstudio() {
        return DisponibilidadServicio.obtenerHorarioGeneralResumido();
    }
}
