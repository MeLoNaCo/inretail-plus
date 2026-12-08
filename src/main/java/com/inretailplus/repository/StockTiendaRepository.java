package com.inretailplus.repository;

import com.inretailplus.entity.StockTiendaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockTiendaRepository extends JpaRepository<StockTiendaEntity, Long> {

    @EntityGraph(attributePaths = {"tienda"})
    List<StockTiendaEntity> findByProductoIdOrderByTiendaNombreAsc(Long productoId);

    @EntityGraph(attributePaths = {"tienda"})
    List<StockTiendaEntity> findByProductoIdAndTiendaActivoTrueOrderByTiendaNombreAsc(Long productoId);

    @EntityGraph(attributePaths = {"producto", "tienda"})
    List<StockTiendaEntity> findByTiendaIdOrderByProductoNombreAsc(Long tiendaId);

    Optional<StockTiendaEntity> findByProductoIdAndTiendaId(Long productoId, Long tiendaId);

    @Query("select coalesce(sum(s.cantidad), 0) from stock_tienda s where s.producto.id = :productoId")
    long sumCantidadByProductoId(@Param("productoId") Long productoId);
}
