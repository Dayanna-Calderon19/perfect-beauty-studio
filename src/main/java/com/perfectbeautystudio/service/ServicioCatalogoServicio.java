package com.perfectbeautystudio.service;

import com.perfectbeautystudio.entity.CategoriaServicio;
import com.perfectbeautystudio.entity.HorarioServicio;
import com.perfectbeautystudio.entity.Servicio;
import com.perfectbeautystudio.repository.HorarioServicioRepositorio;
import com.perfectbeautystudio.repository.ServicioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ServicioCatalogoServicio {

    private final ServicioRepositorio servicioRepositorio;
    private final HorarioServicioRepositorio horarioServicioRepositorio;

    public ServicioCatalogoServicio(ServicioRepositorio servicioRepositorio,
                                   HorarioServicioRepositorio horarioServicioRepositorio) {
        this.servicioRepositorio = servicioRepositorio;
        this.horarioServicioRepositorio = horarioServicioRepositorio;
    }

    @Transactional(readOnly = true)
    public List<Servicio> obtenerTodos() {
        return servicioRepositorio.findAll();
    }

    @Transactional(readOnly = true)
    public List<Servicio> obtenerActivos() {
        return servicioRepositorio.findByActivoTrueOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public List<Servicio> obtenerPorCategoria(CategoriaServicio categoria) {
        return servicioRepositorio.findByCategoriaAndActivoTrueOrderByIdAsc(categoria);
    }

    @Transactional(readOnly = true)
    public List<Servicio> obtenerDestacados() {
        return servicioRepositorio.findByDestacadoTrueAndActivoTrueOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public Optional<Servicio> obtenerPorId(Long id) {
        return servicioRepositorio.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Servicio> obtenerPorIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return servicioRepositorio.findAllById(ids);
    }

    @Transactional
    public Servicio guardarServicio(Servicio servicio) {
        validarServicio(servicio.getNombre(), servicio.getDuracionMinutos(), servicio.getPrecio(), servicio.getId());
        return servicioRepositorio.save(servicio);
    }

    @Transactional
    public Optional<Servicio> actualizarServicio(Long id, String nombre, CategoriaServicio categoria,
                                               String descripcion, int duracionMinutos, BigDecimal precio,
                                               String urlImagen, boolean destacado) {
        return servicioRepositorio.findById(id).map(servicio -> {
            validarServicio(nombre, duracionMinutos, precio, id);
            servicio.setNombre(nombre.trim());
            servicio.setCategoria(categoria);
            servicio.setDescripcion(descripcion.trim());
            servicio.setDuracionMinutos(duracionMinutos);
            servicio.setPrecio(precio);
            if (urlImagen != null && !urlImagen.isBlank()) {
                servicio.setUrlImagen(urlImagen.trim());
            }
            servicio.setDestacado(destacado);
            return servicioRepositorio.save(servicio);
        });
    }

    @Transactional
    public Optional<Servicio> alternarActivo(Long id) {
        return servicioRepositorio.findById(id).map(servicio -> {
            servicio.setActivo(!servicio.isActivo());
            return servicioRepositorio.save(servicio);
        });
    }

    @Transactional(readOnly = true)
    public List<HorarioServicio> obtenerHorarios(Long servicioId) {
        return horarioServicioRepositorio.findByServicioIdOrderByDiaSemanaAsc(servicioId);
    }

    @Transactional
    public List<HorarioServicio> guardarHorarios(Long servicioId, List<Map<String, Object>> reglas) {
        Servicio servicio = servicioRepositorio.findById(servicioId)
                .orElseThrow(() -> new IllegalArgumentException("Servicio no encontrado."));

        List<HorarioServicio> guardados = new ArrayList<>();
        for (Map<String, Object> regla : reglas) {
            short diaSemana = Short.parseShort(regla.get("diaSemana").toString());
            if (diaSemana < 1 || diaSemana > 7) {
                throw new IllegalArgumentException("Día de semana inválido (debe ser 1 a 7).");
            }
            LocalTime inicio = LocalTime.parse(regla.get("horaInicio").toString());
            LocalTime fin = LocalTime.parse(regla.get("horaFin").toString());
            if (!fin.isAfter(inicio)) {
                throw new IllegalArgumentException("La hora de fin debe ser posterior a la hora de inicio.");
            }
            int intervalo = regla.get("intervaloMinutos") != null
                    ? Integer.parseInt(regla.get("intervaloMinutos").toString())
                    : 60;
            int capacidad = regla.get("capacidad") != null
                    ? Integer.parseInt(regla.get("capacidad").toString())
                    : 1;
            boolean activo = regla.get("activo") == null || Boolean.parseBoolean(regla.get("activo").toString());

            HorarioServicio horario = horarioServicioRepositorio
                    .findByServicioIdAndDiaSemana(servicioId, diaSemana)
                    .orElseGet(HorarioServicio::new);
            horario.setServicio(servicio);
            horario.setDiaSemana(diaSemana);
            horario.setHoraInicio(inicio);
            horario.setHoraFin(fin);
            horario.setIntervaloMinutos(intervalo);
            horario.setCapacidad(capacidad);
            horario.setActivo(activo);
            guardados.add(horarioServicioRepositorio.save(horario));
        }
        return guardados;
    }

    private void validarServicio(String nombre, int duracionMinutos, BigDecimal precio, Long idActual) {
        if (nombre == null || nombre.trim().length() < 3) {
            throw new IllegalArgumentException("El nombre del servicio debe tener al menos 3 caracteres.");
        }
        if (duracionMinutos < 10) {
            throw new IllegalArgumentException("La duración mínima del servicio es de 10 minutos.");
        }
        if (precio == null || precio.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
        boolean duplicado = servicioRepositorio.findAll().stream()
                .anyMatch(s -> s.getNombre().equalsIgnoreCase(nombre.trim())
                        && (idActual == null || !s.getId().equals(idActual)));
        if (duplicado) {
            throw new IllegalStateException("Ya existe un servicio registrado con ese nombre.");
        }
    }
}
