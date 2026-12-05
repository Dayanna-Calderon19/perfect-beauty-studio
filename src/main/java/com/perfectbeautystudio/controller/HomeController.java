package com.perfectbeautystudio.controller;

import com.perfectbeautystudio.model.ServiceCategory;
import com.perfectbeautystudio.service.AppointmentService;
import com.perfectbeautystudio.service.ServiceCatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class HomeController {

    private final ServiceCatalogService serviceCatalogService;
    private final AppointmentService appointmentService;

    public HomeController(ServiceCatalogService serviceCatalogService, AppointmentService appointmentService) {
        this.serviceCatalogService = serviceCatalogService;
        this.appointmentService = appointmentService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("allServices", serviceCatalogService.getAllServices());
        model.addAttribute("featuredServices", serviceCatalogService.getFeatured());
        model.addAttribute("categories", ServiceCategory.values());
        model.addAttribute("todayDate", LocalDate.now());
        model.addAttribute("corteServices", serviceCatalogService.getByCategory(ServiceCategory.CORTE_PEINADO));
        model.addAttribute("maquillajeServices", serviceCatalogService.getByCategory(ServiceCategory.MAQUILLAJE));
        model.addAttribute("coloracionServices", serviceCatalogService.getByCategory(ServiceCategory.COLORACION));
        model.addAttribute("spaServices", serviceCatalogService.getByCategory(ServiceCategory.SPA_TRATAMIENTOS));
        return "pages/index";
    }

    @GetMapping("/design-system")
    public String designSystem(Model model) {
        model.addAttribute("categories", ServiceCategory.values());
        model.addAttribute("sampleServices", serviceCatalogService.getAllServices().stream().limit(4).toList());
        return "pages/design-system";
    }
}
