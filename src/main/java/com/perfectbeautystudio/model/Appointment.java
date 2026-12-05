package com.perfectbeautystudio.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Appointment {
    private Long id;
    private String code;
    private String clientName;
    private String clientPhone;
    private String clientEmail;
    private List<ServiceItem> services = new ArrayList<>();
    private String serviceNames;
    private BigDecimal totalPrice;
    private int totalDurationMinutes;
    private LocalDate appointmentDate;
    private String appointmentTime;
    private String notes;
    private AppointmentStatus status;
    private LocalDateTime createdAt;

    public Appointment() {
        this.status = AppointmentStatus.PENDIENTE;
        this.createdAt = LocalDateTime.now();
    }

    public Appointment(Long id, String code, String clientName, String clientPhone, String clientEmail,
                       List<ServiceItem> services, BigDecimal totalPrice, int totalDurationMinutes,
                       LocalDate appointmentDate, String appointmentTime, String notes, AppointmentStatus status) {
        this.id = id;
        this.code = code;
        this.clientName = clientName;
        this.clientPhone = clientPhone;
        this.clientEmail = clientEmail;
        this.services = services != null ? services : new ArrayList<>();
        this.totalPrice = totalPrice;
        this.totalDurationMinutes = totalDurationMinutes;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.notes = notes;
        this.status = status != null ? status : AppointmentStatus.PENDIENTE;
        this.createdAt = LocalDateTime.now();
        updateServiceNames();
    }

    public void updateServiceNames() {
        if (services != null && !services.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < services.size(); i++) {
                sb.append(services.get(i).getName());
                if (i < services.size() - 1) {
                    sb.append(", ");
                }
            }
            this.serviceNames = sb.toString();
        } else if (serviceNames == null) {
            this.serviceNames = "Servicio general";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getClientPhone() {
        return clientPhone;
    }

    public void setClientPhone(String clientPhone) {
        this.clientPhone = clientPhone;
    }

    public String getClientEmail() {
        return clientEmail;
    }

    public void setClientEmail(String clientEmail) {
        this.clientEmail = clientEmail;
    }

    public List<ServiceItem> getServices() {
        return services;
    }

    public void setServices(List<ServiceItem> services) {
        this.services = services;
        updateServiceNames();
    }

    public String getServiceNames() {
        return serviceNames;
    }

    public void setServiceNames(String serviceNames) {
        this.serviceNames = serviceNames;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getFormattedPrice() {
        return totalPrice != null ? "S/ " + totalPrice.setScale(2) : "S/ 0.00";
    }

    public int getTotalDurationMinutes() {
        return totalDurationMinutes;
    }

    public void setTotalDurationMinutes(int totalDurationMinutes) {
        this.totalDurationMinutes = totalDurationMinutes;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getFormattedDate() {
        if (appointmentDate == null) return "";
        return appointmentDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public String getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(String appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
