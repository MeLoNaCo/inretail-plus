package com.inretailplus.repository;

import com.inretailplus.entity.ResenaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResenaRepository extends JpaRepository<ResenaEntity, Long> {

    Optional<ResenaEntity> findByProductoIdAndUsuarioId(Long idProducto, Long idUsuario);

    List<ResenaEntity> findByProductoIdAndOcultaFalseOrderByFechaCreacionDesc(Long idProducto);

    List<ResenaEntity> findAllByOrderByFechaCreacionDesc();

    List<ResenaEntity> findByOcultaOrderByFechaCreacionDesc(boolean oculta);

    // [calificación, cantidad] solo de reseñas visibles
    @Query("SELECT r.calificacion, COUNT(r) FROM Resena r " +
            "WHERE r.producto.id = :idProducto AND r.oculta = false GROUP BY r.calificacion")
    List<Object[]> distribucionVisible(@Param("idProducto") Long idProducto);

    // [idProducto, promedio, cantidad] de todos los productos (para el catálogo)
    @Query("SELECT r.producto.id, AVG(r.calificacion), COUNT(r) FROM Resena r " +
            "WHERE r.oculta = false GROUP BY r.producto.id")
    List<Object[]> resumenPorProducto();

    // Validación de compra: el usuario tiene un pedido no cancelado que incluye el producto
    @Query("SELECT COUNT(d) FROM DetalleVenta d WHERE d.producto.id = :idProducto " +
            "AND d.venta.usuario.id = :idUsuario " +
            "AND (d.venta.estado IS NULL OR d.venta.estado <> 'CANCELADO')")
    long contarCompras(@Param("idProducto") Long idProducto, @Param("idUsuario") Long idUsuario);
}
