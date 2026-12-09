package com.inretailplus.adapter;

import com.inretailplus.entity.DetalleVentaEntity;
import com.inretailplus.entity.UsuarioEntity;
import com.inretailplus.entity.VentaEntity;
import com.inretailplus.model.Venta;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class VentaAdapter {

    private final DetalleVentaAdapter detalleAdapter;

    public VentaAdapter(DetalleVentaAdapter detalleAdapter) {
        this.detalleAdapter = detalleAdapter;
    }

    public Venta toModel(VentaEntity entity) {
        if (entity == null) {
            return null;
        }

        Venta venta = new Venta();
        venta.setId(entity.getId());
        venta.setFecha(entity.getFecha());
        venta.setIdUsuario(entity.getUsuario() != null ? entity.getUsuario().getId() : null);
        venta.setNombreComprador(entity.getNombreComprador());
        venta.setDireccion(entity.getDireccion());
        venta.setEnvio(entity.getEnvio());
        venta.setEstado(entity.getEstado());
        venta.setDescuento(entity.getDescuento());
        venta.setIgv(entity.getIgv());
        venta.setTotalPagar(entity.getTotalPagar());
        venta.setIdTienda(entity.getTienda() != null ? entity.getTienda().getId() : null);
        venta.setTiendaNombre(entity.getTienda() != null ? entity.getTienda().getNombre() : null);
        venta.setModalidad(entity.getModalidad());
        venta.setCodigoRetiro(entity.getCodigoRetiro());
        venta.setRetiroAsistido(entity.isRetiroAsistido());
        venta.setFechaEstimadaRetiro(entity.getFechaEstimadaRetiro());

        venta.setDetalles(
                entity.getDetalles() != null
                        ? entity.getDetalles().stream()
                        .map(detalleAdapter::toModel)
                        .collect(Collectors.toList())
                        : List.of()
        );

        return venta;
    }

    public VentaEntity toEntity(Venta model) {
        if (model == null) {
            return null;
        }

        VentaEntity entity = new VentaEntity();
        entity.setId(model.getId());
        entity.setFecha(model.getFecha());
        entity.setNombreComprador(model.getNombreComprador());
        entity.setDireccion(model.getDireccion());
        entity.setEnvio(model.getEnvio());

        String estadoFinal = (model.getEstado() != null && !model.getEstado().isBlank())
                ? model.getEstado()
                : "RECIBIDO";
        entity.setEstado(estadoFinal);
        entity.setModalidad(model.getModalidad());
        entity.setCodigoRetiro(model.getCodigoRetiro());
        entity.setRetiroAsistido(model.isRetiroAsistido());
        entity.setFechaEstimadaRetiro(model.getFechaEstimadaRetiro());

        if (model.getIdTienda() != null) {
            com.inretailplus.entity.TiendaEntity tienda = new com.inretailplus.entity.TiendaEntity();
            tienda.setId(model.getIdTienda());
            entity.setTienda(tienda);
        }

        entity.setTotal(model.getTotal());
        entity.setDescuento(model.getDescuento());
        entity.setIgv(model.getIgv());
        entity.setTotalPagar(model.getTotalPagar());

        List<DetalleVentaEntity> detalles = model.getDetalles() != null
                ? model.getDetalles().stream()
                .map(detalleAdapter::toEntity)
                .collect(Collectors.toList())
                : List.of();

        detalles.forEach(d -> d.setVenta(entity));
        entity.setDetalles(detalles);

        if (model.getIdUsuario() != null) {
            UsuarioEntity usuario = new UsuarioEntity();
            usuario.setId(model.getIdUsuario());
            entity.setUsuario(usuario);
        }

        return entity;
    }
}