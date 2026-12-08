package com.inretailplus.repository;

import com.inretailplus.entity.VehiculoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehiculoRepository extends JpaRepository<VehiculoEntity, Long> {

    List<VehiculoEntity> findAllByOrderByIdDesc();

    List<VehiculoEntity> findByActivoTrueOrderByIdAsc();

    boolean existsByPlacaIgnoreCase(String placa);
}