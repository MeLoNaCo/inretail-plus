package com.inretailplus.service;

import com.inretailplus.entity.TiendaEntity;
import com.inretailplus.repository.TiendaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TiendaService {

    private final TiendaRepository tiendaRepository;

    public TiendaService(TiendaRepository tiendaRepository) {
        this.tiendaRepository = tiendaRepository;
    }

    @Transactional(readOnly = true)
    public List<TiendaEntity> listarTodas() {
        return tiendaRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<TiendaEntity> listarActivas() {
        return tiendaRepository.findByActivoTrueOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public TiendaEntity buscarPorId(Long id) {
        return tiendaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tienda no encontrada: " + id));
    }

    @Transactional(readOnly = true)
    public TiendaEntity buscarActiva(Long id) {
        TiendaEntity tienda = buscarPorId(id);
        if (!tienda.isActivo()) {
            throw new IllegalArgumentException("La tienda está inactiva: " + id);
        }
        return tienda;
    }

    @Transactional
    public String guardar(TiendaEntity tienda) {
        if (tienda.getNombre() == null || tienda.getNombre().isBlank()) {
            return "El nombre de la tienda es obligatorio";
        }
        if (tienda.getDireccion() == null || tienda.getDireccion().isBlank()) {
            return "La dirección es obligatoria";
        }
        if (tienda.getDistrito() == null || tienda.getDistrito().isBlank()) {
            return "El distrito es obligatorio";
        }

        tienda.setNombre(tienda.getNombre().trim());
        tienda.setDireccion(tienda.getDireccion().trim());
        tienda.setDistrito(tienda.getDistrito().trim());

        boolean duplicada = tienda.getId() == null
                ? tiendaRepository.existsByNombreIgnoreCase(tienda.getNombre())
                : tiendaRepository.existsByNombreIgnoreCaseAndIdNot(tienda.getNombre(), tienda.getId());
        if (duplicada) {
            return "Ya existe una tienda con ese nombre";
        }

        tiendaRepository.save(tienda);
        return null;
    }

    @Transactional
    public void desactivar(Long id) {
        TiendaEntity tienda = buscarPorId(id);
        tienda.setActivo(false);
        tiendaRepository.save(tienda);
    }

    @Transactional
    public void activar(Long id) {
        TiendaEntity tienda = buscarPorId(id);
        tienda.setActivo(true);
        tiendaRepository.save(tienda);
    }
}
