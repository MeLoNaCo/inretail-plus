package com.inretailplus.repository;

import com.inretailplus.entity.MembresiaVipEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MembresiaVipRepository extends JpaRepository<MembresiaVipEntity, Long> {

    Optional<MembresiaVipEntity> findByIdUsuario(Long idUsuario);

    boolean existsByIdUsuario(Long idUsuario);

    List<MembresiaVipEntity> findAllByOrderByMontoAcumuladoDesc();
}
