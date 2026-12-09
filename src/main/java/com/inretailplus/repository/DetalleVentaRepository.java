package com.inretailplus.repository;

import com.inretailplus.entity.DetalleVentaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.domain.Pageable;
import java.util.List;


public interface DetalleVentaRepository extends JpaRepository<DetalleVentaEntity, Long> {

    // [categoría, unidades, ingresos] (excluye pedidos cancelados)
    @Query("SELECT d.producto.categoria.nombre, SUM(d.cantidad), SUM(d.cantidad * d.precioUnitario) " +
            "FROM DetalleVenta d WHERE d.venta.estado IS NULL OR d.venta.estado <> 'CANCELADO' " +
            "GROUP BY d.producto.categoria.nombre " +
            "ORDER BY SUM(d.cantidad * d.precioUnitario) DESC")
    List<Object[]> ventasPorCategoria();

    // [producto, unidades] (excluye pedidos cancelados)
    @Query("SELECT d.producto.nombre, SUM(d.cantidad) FROM DetalleVenta d " +
            "WHERE d.venta.estado IS NULL OR d.venta.estado <> 'CANCELADO' " +
            "GROUP BY d.producto.nombre ORDER BY SUM(d.cantidad) DESC")
    List<Object[]> productosMasVendidos(Pageable pageable);
}