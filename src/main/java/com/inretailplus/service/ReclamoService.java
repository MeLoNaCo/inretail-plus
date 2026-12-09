package com.inretailplus.service;

import com.inretailplus.entity.ReclamoEntity;
import com.inretailplus.repository.ReclamoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReclamoService {

    public static final String REGISTRADO = "REGISTRADO";
    public static final String EN_REVISION = "EN_REVISION";
    public static final String RESUELTO = "RESUELTO";

    private final ReclamoRepository reclamoRepository;

    public ReclamoService(ReclamoRepository reclamoRepository) {
        this.reclamoRepository = reclamoRepository;
    }

    @Transactional
    public String registrar(Long idUsuario, Long idVenta, String motivo) {
        if (idUsuario == null) {
            return "Usuario no válido";
        }
        if (motivo == null || motivo.isBlank()) {
            return "Describe el motivo de tu queja o reclamo";
        }
        if (idVenta != null) {
            boolean yaReclamado = reclamoRepository.findByIdUsuarioOrderByFechaCreacionDesc(idUsuario)
                    .stream()
                    .anyMatch(r -> idVenta.equals(r.getIdVenta()));
            if (yaReclamado) {
                return "Ya registraste un reclamo para el pedido #IN-" + idVenta;
            }
        }

        ReclamoEntity reclamo = new ReclamoEntity();
        reclamo.setIdUsuario(idUsuario);
        reclamo.setIdVenta(idVenta);
        reclamo.setMotivo(motivo.trim());
        reclamo.setEstado(REGISTRADO);
        reclamo.setFechaCreacion(LocalDateTime.now());
        reclamoRepository.save(reclamo);
        return null;
    }

    @Transactional(readOnly = true)
    public List<ReclamoEntity> listarPorUsuario(Long idUsuario) {
        return reclamoRepository.findByIdUsuarioOrderByFechaCreacionDesc(idUsuario);
    }

    @Transactional(readOnly = true)
    public List<ReclamoEntity> listarTodos() {
        return reclamoRepository.findAllByOrderByFechaCreacionDesc();
    }

    @Transactional(readOnly = true)
    public ReclamoEntity buscarPorId(Long id) {
        return reclamoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reclamo no encontrado: " + id));
    }

    @Transactional
    public String asignarResponsable(Long id, String responsable) {
        if (responsable == null || responsable.isBlank()) {
            return "El responsable es obligatorio";
        }
        ReclamoEntity reclamo = buscarPorId(id);
        if (RESUELTO.equals(reclamo.getEstado())) {
            return "Un reclamo resuelto ya no admite cambios";
        }
        reclamo.setResponsable(responsable.trim());
        reclamo.setEstado(EN_REVISION);
        reclamoRepository.save(reclamo);
        return null;
    }

    @Transactional
    public String resolver(Long id, String respuesta) {
        if (respuesta == null || respuesta.isBlank()) {
            return "Escribe la respuesta antes de cerrar el reclamo";
        }
        ReclamoEntity reclamo = buscarPorId(id);
        if (RESUELTO.equals(reclamo.getEstado())) {
            return "Este reclamo ya fue resuelto";
        }
        reclamo.setRespuesta(respuesta.trim());
        reclamo.setEstado(RESUELTO);
        reclamo.setFechaCierre(LocalDateTime.now());
        reclamoRepository.save(reclamo);
        return null;
    }
}