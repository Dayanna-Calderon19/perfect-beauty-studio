package com.perfectbeautystudio.controller;

import com.perfectbeautystudio.dto.AppointmentRequestDto;
import com.perfectbeautystudio.dto.DashboardStatsDto;
import com.perfectbeautystudio.dto.StatusUpdateDto;
import com.perfectbeautystudio.model.Appointment;
import com.perfectbeautystudio.model.AppointmentStatus;
import com.perfectbeautystudio.model.ServiceCategory;
import com.perfectbeautystudio.model.ServiceItem;
import com.perfectbeautystudio.service.AppointmentService;
import com.perfectbeautystudio.service.AvailabilityService;
import com.perfectbeautystudio.service.ServiceCatalogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AppointmentApiController {

    private final AppointmentService appointmentService;
    private final ServiceCatalogService serviceCatalogService;
    private final AvailabilityService availabilityService;

    public AppointmentApiController(AppointmentService appointmentService, ServiceCatalogService serviceCatalogService,
                                    AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
        this.appointmentService = appointmentService;
        this.serviceCatalogService = serviceCatalogService;
    }

    @PostMapping("/citas")
    public ResponseEntity<?> createAppointment(@RequestBody AppointmentRequestDto request) {
        try {
            if (request.getClientName() == null || request.getClientName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "El nombre es obligatorio."));
            }
            if (request.getClientPhone() == null || request.getClientPhone().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "El teléfono celular es obligatorio."));
            }
            if (request.getServiceIds() == null || request.getServiceIds().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Debe seleccionar al menos un servicio."));
            }

            Appointment created = appointmentService.createAppointment(request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "¡Tu cita ha sido reservada con éxito!");
            response.put("appointment", created);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error al procesar la reserva: " + e.getMessage()));
        }
    }

    @GetMapping("/citas")
    public List<Appointment> getAllAppointments() {
        return appointmentService.getAllAppointments();
    }

    @PatchMapping("/citas/{id}/status")
    public ResponseEntity<?> updateAppointmentStatus(@PathVariable Long id, @RequestBody StatusUpdateDto dto) {
        try {
            AppointmentStatus newStatus = AppointmentStatus.valueOf(dto.getStatus().toUpperCase());
            Optional<Appointment> updated = appointmentService.updateStatus(id, newStatus);
            if (updated.isPresent()) {
                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "Estado actualizado a " + newStatus.getLabel(),
                        "appointment", updated.get()
                ));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Estado no válido"));
        }
    }

    @PutMapping("/citas/{id}/reschedule")
    public ResponseEntity<?> rescheduleAppointment(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        try {
            String dateStr = payload.get("newDate");
            String newTime = payload.get("newTime");
            LocalDate newDate = LocalDate.parse(dateStr);

            Optional<Appointment> updated = appointmentService.reschedule(id, newDate, newTime);
            if (updated.isPresent()) {
                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "Cita reprogramada con éxito para el " + updated.get().getFormattedDate() + " a las " + newTime,
                        "appointment", updated.get()
                ));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Datos de reprogramación inválidos: " + e.getMessage()));
        }
    }

    @DeleteMapping("/citas/{id}")
    public ResponseEntity<?> deleteAppointment(@PathVariable Long id) {
        boolean deleted = appointmentService.deleteById(id);
        if (deleted) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Cita eliminada correctamente."));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/disponibilidad")
    public List<Map<String, Object>> getAvailability(@RequestParam String date,
                                                     @RequestParam(defaultValue = "60") int duration) {
        return availabilityService.slots(LocalDate.parse(date), duration, null);
    }

    @GetMapping("/disponibilidad/dias")
    public List<Map<String, Object>> getAvailableDays(@RequestParam String from,
                                                      @RequestParam(defaultValue = "30") int days,
                                                      @RequestParam(defaultValue = "60") int duration) {
        return availabilityService.days(LocalDate.parse(from), Math.min(days, 90), duration);
    }

    @GetMapping("/stats")
    public DashboardStatsDto getStats() {
        return appointmentService.getDashboardStats();
    }

    @GetMapping("/servicios")
    public List<ServiceItem> getServices() {
        return serviceCatalogService.getAllServices();
    }

    @PostMapping("/servicios")
    public ResponseEntity<?> createService(@RequestBody Map<String, Object> payload) {
        try {
            String name = (String) payload.get("name");
            String categoryStr = (String) payload.get("category");
            String description = (String) payload.get("description");
            int duration = Integer.parseInt(payload.get("durationMinutes").toString());
            BigDecimal price = new BigDecimal(payload.get("price").toString());

            ServiceCategory category = ServiceCategory.valueOf(categoryStr);
            ServiceItem item = new ServiceItem(null, name, category, description, duration, price,
                    "https://images.unsplash.com/photo-1560066984-138dadb4c035?auto=format&fit=crop&w=600&q=80",
                    true, false);

            ServiceItem saved = serviceCatalogService.saveService(item);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("success", true, "service", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Error al crear servicio: " + e.getMessage()));
        }
    }

    @PatchMapping("/servicios/{id}/toggle")
    public ResponseEntity<?> toggleServiceActive(@PathVariable Long id) {
        Optional<ServiceItem> updated = serviceCatalogService.toggleActive(id);
        if (updated.isPresent()) {
            return ResponseEntity.ok(Map.of("success", true, "active", updated.get().isActive()));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/clientes")
    public List<Map<String, Object>> getClients() {
        List<Appointment> apps = appointmentService.getAllAppointments();
        Map<String, Map<String, Object>> clientMap = new LinkedHashMap<>();

        for (Appointment a : apps) {
            String phone = a.getClientPhone() != null ? a.getClientPhone() : "Sin teléfono";
            clientMap.computeIfAbsent(phone, k -> {
                Map<String, Object> map = new HashMap<>();
                map.put("name", a.getClientName());
                map.put("phone", phone);
                map.put("email", a.getClientEmail() != null ? a.getClientEmail() : "No registrado");
                map.put("totalVisits", 0);
                map.put("lastService", a.getServiceNames());
                map.put("lastDate", a.getFormattedDate());
                return map;
            });

            Map<String, Object> c = clientMap.get(phone);
            c.put("totalVisits", ((Integer) c.get("totalVisits")) + 1);
        }

        return new ArrayList<>(clientMap.values());
    }
}
