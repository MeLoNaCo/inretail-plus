package com.example.demo.repository;

import com.example.demo.entity.ReclamoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReclamoRepository extends JpaRepository<ReclamoEntity, Long> {

    List<ReclamoEntity> findByIdUsuarioOrderByFechaCreacionDesc(Long idUsuario);

    List<ReclamoEntity> findAllByOrderByFechaCreacionDesc();
}
