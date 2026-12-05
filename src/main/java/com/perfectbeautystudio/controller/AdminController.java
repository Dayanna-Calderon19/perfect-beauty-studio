package com.perfectbeautystudio.controller;

import com.perfectbeautystudio.dto.DashboardStatsDto;
import com.perfectbeautystudio.model.Appointment;
import com.perfectbeautystudio.model.AppointmentStatus;
import com.perfectbeautystudio.service.AppointmentService;
import com.perfectbeautystudio.service.ServiceCatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AppointmentService appointmentService;
    private final ServiceCatalogService serviceCatalogService;

    public AdminController(AppointmentService appointmentService, ServiceCatalogService serviceCatalogService) {
        this.appointmentService = appointmentService;
        this.serviceCatalogService = serviceCatalogService;
    }

    @GetMapping
    public String dashboard(Model model) {
        DashboardStatsDto stats = appointmentService.getDashboardStats();
        List<Appointment> appointments = appointmentService.getAllAppointments();

        model.addAttribute("stats", stats);
        model.addAttribute("appointments", appointments);
        model.addAttribute("services", serviceCatalogService.getAllServices());
        model.addAttribute("statuses", AppointmentStatus.values());
        model.addAttribute("currentDateFormatted", LocalDate.now().format(DateTimeFormatter.ofPattern("d 'de' MMMM, yyyy")));

        return "pages/admin";
    }
}
