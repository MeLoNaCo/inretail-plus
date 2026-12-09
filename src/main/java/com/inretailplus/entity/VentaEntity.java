package com.inretailplus.entity;

import com.inretailplus.model.DetalleVenta;
import com.inretailplus.model.Usuario;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity(name = "venta")
public class VentaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="fecha")
    private LocalDateTime fecha;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario", nullable = false)
    private UsuarioEntity usuario;

    @Column(columnDefinition = "DOUBLE DEFAULT 0")
    private double envio;

    private String nombreComprador;
    private String direccion;

    @ManyToOne
    @JoinColumn(name = "id_tienda")
    private TiendaEntity tienda;

    @Column(name = "modalidad")
    private String modalidad;

    @Column(name = "codigo_retiro", unique = true)
    private String codigoRetiro;

    @Column(name = "retiro_asistido")
    private boolean retiroAsistido;

    @Column(name = "fecha_estimada_retiro")
    private LocalDateTime fechaEstimadaRetiro;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleVentaEntity> detalles = new ArrayList<>();

    private double total;
    private double descuento;
    private double igv;
    private double totalPagar;
    private String estado = "RECIBIDO";

    public VentaEntity() {
    }

    public VentaEntity(Long id, LocalDateTime fecha, UsuarioEntity usuario, String nombreComprador, String direccion, List<DetalleVentaEntity> detalles, double total, String estado) {
        this.id = id;
        this.fecha = fecha;
        this.usuario = usuario;
        this.nombreComprador = nombreComprador;
        this.direccion = direccion;
        this.detalles = detalles;
        this.total = total;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public UsuarioEntity getUsuario() {
        return usuario;
    }

    public void setUsuario(UsuarioEntity usuario) {
        this.usuario = usuario;
    }

    public double getEnvio() {
        return envio;
    }

    public void setEnvio(double envio) {
        this.envio = envio;
    }

    public String getNombreComprador() {
        return nombreComprador;
    }

    public void setNombreComprador(String nombreComprador) {
        this.nombreComprador = nombreComprador;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public TiendaEntity getTienda() {
        return tienda;
    }

    public void setTienda(TiendaEntity tienda) {
        this.tienda = tienda;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        this.modalidad = modalidad;
    }

    public String getCodigoRetiro() {
        return codigoRetiro;
    }

    public void setCodigoRetiro(String codigoRetiro) {
        this.codigoRetiro = codigoRetiro;
    }

    public boolean isRetiroAsistido() {
        return retiroAsistido;
    }

    public void setRetiroAsistido(boolean retiroAsistido) {
        this.retiroAsistido = retiroAsistido;
    }

    public LocalDateTime getFechaEstimadaRetiro() {
        return fechaEstimadaRetiro;
    }

    public void setFechaEstimadaRetiro(LocalDateTime fechaEstimadaRetiro) {
        this.fechaEstimadaRetiro = fechaEstimadaRetiro;
    }

    public List<DetalleVentaEntity> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleVentaEntity> detalles) {
        this.detalles = detalles;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public double getDescuento() {
        return descuento;
    }

    public void setDescuento(double descuento) {
        this.descuento = descuento;
    }

    public double getIgv() {
        return igv;
    }

    public void setIgv(double igv) {
        this.igv = igv;
    }

    public double getTotalPagar() {
        return totalPagar;
    }

    public void setTotalPagar(double totalPagar) {
        this.totalPagar = totalPagar;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}