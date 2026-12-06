package com.perfectbeautystudio.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "citas", schema = "public")
public class Cita {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo", nullable = false, unique = true, length = 30)
    private String codigo;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "perfil_id")
    private Perfil perfil;

    @Column(name = "nombre_cliente", nullable = false, length = 150)
    private String nombreCliente;

    @Column(name = "telefono_cliente", nullable = false, length = 30)
    private String telefonoCliente;

    @Column(name = "correo_cliente", length = 150)
    private String correoCliente;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "cita_servicios",
            schema = "public",
            joinColumns = @JoinColumn(name = "cita_id"),
            inverseJoinColumns = @JoinColumn(name = "servicio_id")
    )
    private List<Servicio> servicios = new ArrayList<>();

    @Column(name = "nombres_servicios", nullable = false, columnDefinition = "TEXT")
    private String nombresServicios;

    @Column(name = "precio_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioTotal;

    @Column(name = "duracion_total_minutos", nullable = false)
    private int duracionTotalMinutos;

    @Column(name = "fecha_cita", nullable = false)
    private LocalDate fechaCita;

    @Column(name = "hora_cita", nullable = false, length = 20)
    private String horaCita;

    @Column(name = "notas", columnDefinition = "TEXT")
    private String notas;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoCita estado = EstadoCita.PENDIENTE;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    @PrePersist
    protected void alCrear() {
        this.creadoEn = OffsetDateTime.now();
        actualizarNombresServicios();
    }

    public void actualizarNombresServicios() {
        if (servicios != null && !servicios.isEmpty()) {
            this.nombresServicios = servicios.stream()
                    .map(Servicio::getNombre)
                    .collect(Collectors.joining(", "));
        } else if (this.nombresServicios == null || this.nombresServicios.isBlank()) {
            this.nombresServicios = "Servicio general";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public void setPerfil(Perfil perfil) {
        this.perfil = perfil;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getTelefonoCliente() {
        return telefonoCliente;
    }

    public void setTelefonoCliente(String telefonoCliente) {
        this.telefonoCliente = telefonoCliente;
    }

    public String getCorreoCliente() {
        return correoCliente;
    }

    public void setCorreoCliente(String correoCliente) {
        this.correoCliente = correoCliente;
    }

    public List<Servicio> getServicios() {
        return servicios;
    }

    public void setServicios(List<Servicio> servicios) {
        this.servicios = servicios != null ? servicios : new ArrayList<>();
        actualizarNombresServicios();
    }

    public String getNombresServicios() {
        return nombresServicios;
    }

    public void setNombresServicios(String nombresServicios) {
        this.nombresServicios = nombresServicios;
    }

    public BigDecimal getPrecioTotal() {
        return precioTotal;
    }

    public void setPrecioTotal(BigDecimal precioTotal) {
        this.precioTotal = precioTotal;
    }

    public String getPrecioTotalFormateado() {
        if (precioTotal == null) {
            return "S/ 0.00";
        }
        return "S/ " + precioTotal.setScale(2, RoundingMode.HALF_UP);
    }

    public int getDuracionTotalMinutos() {
        return duracionTotalMinutos;
    }

    public void setDuracionTotalMinutos(int duracionTotalMinutos) {
        this.duracionTotalMinutos = duracionTotalMinutos;
    }

    public String getDuracionTotalFormateada() {
        if (duracionTotalMinutos < 60) {
            return duracionTotalMinutos + " min";
        }
        if (duracionTotalMinutos % 60 == 0) {
            return (duracionTotalMinutos / 60) + " h";
        }
        return (duracionTotalMinutos / 60) + " h " + (duracionTotalMinutos % 60) + " min";
    }

    public LocalDate getFechaCita() {
        return fechaCita;
    }

    public void setFechaCita(LocalDate fechaCita) {
        this.fechaCita = fechaCita;
    }

    public String getFechaFormateada() {
        return fechaCita != null ? fechaCita.format(FORMATO_FECHA) : "";
    }

    public String getHoraCita() {
        return horaCita;
    }

    public void setHoraCita(String horaCita) {
        this.horaCita = horaCita;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public void setEstado(EstadoCita estado) {
        this.estado = estado;
    }

    public OffsetDateTime getCreadoEn() {
        return creadoEn;
    }
}
