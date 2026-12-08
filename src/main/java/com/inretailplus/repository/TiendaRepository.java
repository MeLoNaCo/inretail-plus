package com.inretailplus.repository;

import com.inretailplus.entity.TiendaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TiendaRepository extends JpaRepository<TiendaEntity, Long> {

    List<TiendaEntity> findByActivoTrueOrderByNombreAsc();

    List<TiendaEntity> findAllByOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
