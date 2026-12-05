package com.perfectbeautystudio.config;

import com.perfectbeautystudio.model.Appointment;
import com.perfectbeautystudio.model.AppointmentStatus;
import com.perfectbeautystudio.model.ServiceCategory;
import com.perfectbeautystudio.model.ServiceItem;
import com.perfectbeautystudio.repository.AppointmentRepository;
import com.perfectbeautystudio.repository.ServiceItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ServiceItemRepository serviceItemRepository;
    private final AppointmentRepository appointmentRepository;

    public DataInitializer(ServiceItemRepository serviceItemRepository, AppointmentRepository appointmentRepository) {
        this.serviceItemRepository = serviceItemRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public void run(String... args) {
        // High quality curated beauty salon images
        // Category 1: Corte & Peinado
        ServiceItem s1 = new ServiceItem(null, "Corte de cabello", ServiceCategory.CORTE_PEINADO,
                "Corte moderno y estilizado adaptado a tu estilo y facciones faciales.", 45, new BigDecimal("45.00"),
                "https://images.unsplash.com/photo-1560066984-138dadb4c035?auto=format&fit=crop&w=600&q=80", true, true);
        ServiceItem s2 = new ServiceItem(null, "Lavado y secado", ServiceCategory.CORTE_PEINADO,
                "Lavado profundo con productos premium, hidratación y secado profesional.", 30, new BigDecimal("25.00"),
                "https://images.unsplash.com/photo-1522337360788-8b13dee7a37e?auto=format&fit=crop&w=600&q=80", true, false);
        ServiceItem s3 = new ServiceItem(null, "Peinado para evento", ServiceCategory.CORTE_PEINADO,
                "Ondas al agua, recogidos sofisticados y semirecogidos duraderos para ocasiones especiales.", 60, new BigDecimal("60.00"),
                "https://images.unsplash.com/photo-1527799820374-dcf8d9d4a388?auto=format&fit=crop&w=600&q=80", true, false);

        // Category 2: Maquillaje
        ServiceItem s4 = new ServiceItem(null, "Maquillaje social", ServiceCategory.MAQUILLAJE,
                "Look glamuroso con acabado natural o impactante para fiestas y eventos nocturnos.", 60, new BigDecimal("80.00"),
                "https://images.unsplash.com/photo-1487412720507-e7ab37603c6f?auto=format&fit=crop&w=600&q=80", true, true);
        ServiceItem s5 = new ServiceItem(null, "Maquillaje de novia", ServiceCategory.MAQUILLAJE,
                "Técnica HD de larga duración, prueba previa, diseño de pestañas y fijación extrema.", 120, new BigDecimal("200.00"),
                "https://images.unsplash.com/photo-1512496015851-a90fb38ba796?auto=format&fit=crop&w=600&q=80", true, false);
        ServiceItem s6 = new ServiceItem(null, "Diseño de cejas", ServiceCategory.MAQUILLAJE,
                "Visagismo de cejas, perfilado minucioso y tinte semipermanente con henna botánica.", 20, new BigDecimal("20.00"),
                "https://images.unsplash.com/photo-1516975080664-ed2fc6a32937?auto=format&fit=crop&w=600&q=80", true, false);

        // Category 3: Coloración
        ServiceItem s7 = new ServiceItem(null, "Tinte completo", ServiceCategory.COLORACION,
                "Coloración total con cobertura 100% de canas y tecnología que protege la fibra capilar.", 120, new BigDecimal("120.00"),
                "https://images.unsplash.com/photo-1607779097040-26e80aa78e66?auto=format&fit=crop&w=600&q=80", true, true);
        ServiceItem s8 = new ServiceItem(null, "Retoque de raíz", ServiceCategory.COLORACION,
                "Mantenimiento de tono en raíces para un crecimiento uniforme sin demarcaciones.", 90, new BigDecimal("90.00"),
                "https://images.unsplash.com/photo-1562322140-8baeececf3df?auto=format&fit=crop&w=600&q=80", true, false);
        ServiceItem s9 = new ServiceItem(null, "Balayage", ServiceCategory.COLORACION,
                "Degradado artesanal y luminoso estilo californiano para dar dimensión y brillo.", 180, new BigDecimal("250.00"),
                "https://images.unsplash.com/photo-1595476108010-b4d1f102b1b1?auto=format&fit=crop&w=600&q=80", true, true);

        // Category 4: Spa & tratamientos
        ServiceItem s10 = new ServiceItem(null, "Limpieza facial", ServiceCategory.SPA_TRATAMIENTOS,
                "Higiene profunda, exfoliación ultrasónica, mascarilla nutritiva y terapia LED.", 60, new BigDecimal("60.00"),
                "https://images.unsplash.com/photo-1570172619644-dfd03ed5d881?auto=format&fit=crop&w=600&q=80", true, true);
        ServiceItem s11 = new ServiceItem(null, "Masaje relajante", ServiceCategory.SPA_TRATAMIENTOS,
                "Masaje corporal descontracturante con aceites esenciales aromáticos y toallas tibias.", 60, new BigDecimal("90.00"),
                "https://images.unsplash.com/photo-1544161515-4ab6ce6db874?auto=format&fit=crop&w=600&q=80", true, false);
        ServiceItem s12 = new ServiceItem(null, "Día de spa", ServiceCategory.SPA_TRATAMIENTOS,
                "Experiencia holística que incluye exfoliación corporal, masaje, facial y aromaterapia.", 120, new BigDecimal("180.00"),
                "https://images.unsplash.com/photo-1540555700478-4be289fbecef?auto=format&fit=crop&w=600&q=80", true, true);

        serviceItemRepository.save(s1);
        serviceItemRepository.save(s2);
        serviceItemRepository.save(s3);
        serviceItemRepository.save(s4);
        serviceItemRepository.save(s5);
        serviceItemRepository.save(s6);
        serviceItemRepository.save(s7);
        serviceItemRepository.save(s8);
        serviceItemRepository.save(s9);
        serviceItemRepository.save(s10);
        serviceItemRepository.save(s11);
        serviceItemRepository.save(s12);

        // Seed Appointments from Document wireframes
        LocalDate today = LocalDate.now();

        Appointment a1 = new Appointment(null, "PBS-2026-001", "Luciana Torres", "974 812 390", "luciana.torres@gmail.com",
                List.of(s1, s3), new BigDecimal("105.00"), 105, today, "9:00 a.m.", "Preferencia por corte con capas largas.", AppointmentStatus.CONFIRMADA);

        Appointment a2 = new Appointment(null, "PBS-2026-002", "Valeria Ríos", "952 110 445", "valeria.rios@hotmail.com",
                List.of(s4), new BigDecimal("80.00"), 60, today, "10:00 a.m.", "Evento familiar de tarde.", AppointmentStatus.PENDIENTE);

        Appointment a3 = new Appointment(null, "PBS-2026-003", "Andrea Mendo", "981 723 118", "andrea.mendo@gmail.com",
                List.of(s10), new BigDecimal("60.00"), 60, today, "11:00 a.m.", "Piel sensible.", AppointmentStatus.CONFIRMADA);

        Appointment a4 = new Appointment(null, "PBS-2026-004", "Camila Flores", "944 651 092", "camila.flores@yahoo.com",
                List.of(s7), new BigDecimal("120.00"), 120, today, "2:00 p.m.", "Tono castaño cobrizo.", AppointmentStatus.PENDIENTE);

        Appointment a5 = new Appointment(null, "PBS-2026-005", "Sofía Gutiérrez", "965 238 710", "sofia.gutierrez@gmail.com",
                List.of(s2), new BigDecimal("25.00"), 30, today, "3:00 p.m.", "Canceló por imprevisto laboral.", AppointmentStatus.CANCELADA);

        Appointment a6 = new Appointment(null, "PBS-2026-006", "Carla López", "934 567 890", "carla.lopez@gmail.com",
                List.of(s11), new BigDecimal("90.00"), 60, today.plusDays(1), "10:00 a.m.", "Sesión antiestrés.", AppointmentStatus.CONFIRMADA);

        Appointment a7 = new Appointment(null, "PBS-2026-007", "Daniela Ruiz", "956 789 012", "daniela.ruiz@gmail.com",
                List.of(s5), new BigDecimal("200.00"), 120, today.plusDays(2), "12:00 p.m.", "Prueba de peinado y maquillaje.", AppointmentStatus.PENDIENTE);

        appointmentRepository.save(a1);
        appointmentRepository.save(a2);
        appointmentRepository.save(a3);
        appointmentRepository.save(a4);
        appointmentRepository.save(a5);
        appointmentRepository.save(a6);
        appointmentRepository.save(a7);
    }
}
