package com.inretailplus.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Venta {

    private Long id;
    private LocalDateTime fecha;
    private Long idUsuario;
    private String nombreComprador;
    private String direccion;
    private double envio;
    private List<DetalleVenta> detalles = new ArrayList<>();
    private double total;
    private double descuento;
    private double igv;
    private double totalPagar;
    private String estado = "RECIBIDO";
    private Long idTienda;
    private String tiendaNombre;
    private String modalidad;
    private String codigoRetiro;
    private boolean retiroAsistido;
    private LocalDateTime fechaEstimadaRetiro;

    public Venta() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombreComprador() {
        return nombreComprador;
    }

    public void setNombreComprador(String nombreComprador) { this.nombreComprador = nombreComprador; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public double getEnvio() {
        return envio;
    }

    public void setEnvio(double envio) {
        this.envio = envio;
    }

    public List<DetalleVenta> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVenta> detalles) { this.detalles = detalles; }

    public void setTotal(double total) { this.total = total; }

    public double getDescuento() { return descuento; }
    public void setDescuento(double descuento) { this.descuento = descuento; }

    public double getIgv() { return igv; }
    public void setIgv(double igv) { this.igv = igv; }

    public double getTotalPagar() { return totalPagar; }
    public void setTotalPagar(double totalPagar) { this.totalPagar = totalPagar; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Long getIdTienda() { return idTienda; }
    public void setIdTienda(Long idTienda) { this.idTienda = idTienda; }

    public String getTiendaNombre() { return tiendaNombre; }
    public void setTiendaNombre(String tiendaNombre) { this.tiendaNombre = tiendaNombre; }

    public String getModalidad() { return modalidad; }
    public void setModalidad(String modalidad) { this.modalidad = modalidad; }

    public String getCodigoRetiro() { return codigoRetiro; }
    public void setCodigoRetiro(String codigoRetiro) { this.codigoRetiro = codigoRetiro; }

    public boolean isRetiroAsistido() { return retiroAsistido; }
    public void setRetiroAsistido(boolean retiroAsistido) { this.retiroAsistido = retiroAsistido; }

    public LocalDateTime getFechaEstimadaRetiro() { return fechaEstimadaRetiro; }
    public void setFechaEstimadaRetiro(LocalDateTime fechaEstimadaRetiro) { this.fechaEstimadaRetiro = fechaEstimadaRetiro; }

    public boolean isRetiro() { return "RETIRO_EXPRESS".equals(modalidad); }

    public String getEstadoEtiqueta() {
        if (estado == null) {
            return "";
        }
        return switch (estado) {
            case "RECIBIDO" -> "Recibido";
            case "LISTO" -> isRetiro() ? "Listo para retiro" : ("DOMICILIO".equals(modalidad) ? "En reparto" : "Listo");
            case "ENTREGADO" -> "Entregado";
            case "CANCELADO" -> "Cancelado";
            default -> estado;
        };
    }

    public int getPasoEstado() {
        if (estado == null) {
            return 0;
        }
        return switch (estado) {
            case "RECIBIDO" -> 1;
            case "LISTO" -> 2;
            case "ENTREGADO" -> 3;
            default -> 0;
        };
    }

    public String getModalidadEtiqueta() {
        return "RETIRO_EXPRESS".equals(modalidad) ? "Retiro express" : "Domicilio";
    }

    public Double getTotal() {
        if (detalles == null || detalles.isEmpty()) {
            total = 0.0;
            return total;
        }
        total = detalles.stream()
                .filter(d -> d != null)
                .mapToDouble(DetalleVenta::getSubtotal)
                .sum();
        return total;
    }
}