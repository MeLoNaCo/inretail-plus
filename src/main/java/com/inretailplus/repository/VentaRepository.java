package com.inretailplus.repository;

import com.inretailplus.entity.VentaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<VentaEntity, Long> {

    List<VentaEntity> findByUsuarioIdOrderByFechaDesc(Long idUsuario);

    @Query("SELECT COALESCE(SUM(v.total + v.envio), 0) FROM venta v " +
            "WHERE v.estado IS NULL OR v.estado <> 'CANCELADO'")
    double sumarTotalVentas();

    @Query("SELECT COALESCE(SUM(v.total), 0) FROM venta v " +
            "WHERE v.usuario.id = :idUsuario AND (v.estado IS NULL OR v.estado <> 'CANCELADO')")
    double sumarComprasPagadasPorUsuario(@Param("idUsuario") Long idUsuario);

    long countByEstadoNot(String estado);

    boolean existsByCodigoRetiro(String codigoRetiro);
}
