package com.inretailplus.repository;

import com.inretailplus.entity.DeliveryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryRepository extends JpaRepository<DeliveryEntity, Long> {

    Optional<DeliveryEntity> findByIdVenta(Long idVenta);

    List<DeliveryEntity> findAllByOrderByFechaCreacionDesc();

    long countByEstado(String estado);
}
