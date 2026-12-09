package com.inretailplus.service;

import com.inretailplus.entity.MembresiaVipEntity;
import com.inretailplus.repository.MembresiaVipRepository;
import com.inretailplus.repository.UsuarioRepository;
import com.inretailplus.repository.VentaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MembresiaVipService {

    private final MembresiaVipRepository membresiaVipRepository;
    private final VentaRepository ventaRepository;
    private final UsuarioRepository usuarioRepository;

    private final double nivel1;
    private final double nivel2;
    private final double nivel3;

    public MembresiaVipService(MembresiaVipRepository membresiaVipRepository,
                               VentaRepository ventaRepository,
                               UsuarioRepository usuarioRepository,
                               @Value("${inretailplus.vip.nivel1:2000.00}") double nivel1,
                               @Value("${inretailplus.vip.nivel2:5000.00}") double nivel2,
                               @Value("${inretailplus.vip.nivel3:10000.00}") double nivel3) {
        this.membresiaVipRepository = membresiaVipRepository;
        this.ventaRepository = ventaRepository;
        this.usuarioRepository = usuarioRepository;
        this.nivel1 = nivel1;
        this.nivel2 = nivel2;
        this.nivel3 = nivel3;
    }

    public String nivelSegunGasto(double gasto) {
        if (gasto >= nivel3) {
            return "vip3";
        }
        if (gasto >= nivel2) {
            return "vip2";
        }
        if (gasto >= nivel1) {
            return "vip1";
        }
        return null;
    }

    @Transactional
    public void evaluarYActualizarNivel(Long idUsuario) {
        if (idUsuario == null) {
            return;
        }
        double gasto = ventaRepository.sumarComprasPagadasPorUsuario(idUsuario);
        String nivelCalculado = nivelSegunGasto(gasto);

        MembresiaVipEntity membresia = membresiaVipRepository.findByIdUsuario(idUsuario).orElse(null);

        if (nivelCalculado == null) {
            return;
        }

        if (membresia == null) {
            membresia = new MembresiaVipEntity();
            membresia.setIdUsuario(idUsuario);
            membresia.setNivel(nivelCalculado);
            membresia.setFechaAlta(LocalDateTime.now());
            membresia.setMontoAcumulado(gasto);
            membresiaVipRepository.save(membresia);
            return;
        }

        membresia.setMontoAcumulado(gasto);

        int actual = numeroDeNivel(membresia.getNivel());
        int calculado = numeroDeNivel(nivelCalculado);
        if (calculado > actual) {
            membresia.setNivel(nivelCalculado);
            membresia.setFechaActualizacion(LocalDateTime.now());
        }
        membresiaVipRepository.save(membresia);
    }

    public int numeroDeNivel(String nivel) {
        if (nivel == null || nivel.isBlank()) {
            return 0;
        }
        return switch (nivel) {
            case "vip1" -> 1;
            case "vip2" -> 2;
            case "vip3" -> 3;
            default -> 0;
        };
    }

    @Transactional(readOnly = true)
    public double gastoAcumulado(Long idUsuario) {
        return ventaRepository.sumarComprasPagadasPorUsuario(idUsuario);
    }

    @Transactional(readOnly = true)
    public double montoParaSiguienteNivel(Long idUsuario) {
        double gasto = gastoAcumulado(idUsuario);
        MembresiaVipEntity membresia = membresiaVipRepository.findByIdUsuario(idUsuario).orElse(null);
        int actual = membresia == null ? 0 : numeroDeNivel(membresia.getNivel());

        return switch (actual) {
            case 0 -> nivel1 - gasto;
            case 1 -> nivel2 - gasto;
            case 2 -> nivel3 - gasto;
            default -> 0.0;
        };
    }

    @Transactional(readOnly = true)
    public boolean esVip(Long idUsuario) {
        return membresiaVipRepository.existsByIdUsuario(idUsuario);
    }

    @Transactional(readOnly = true)
    public MembresiaVipEntity buscarPorUsuario(Long idUsuario) {
        return membresiaVipRepository.findByIdUsuario(idUsuario).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<MembresiaVipEntity> listarTodas() {
        return membresiaVipRepository.findAllByOrderByMontoAcumuladoDesc();
    }

    @Transactional
    public List<MembresiaVipEntity> listarTodasSincronizadas() {
        usuarioRepository.findAll().forEach(u -> evaluarYActualizarNivel(u.getId()));
        return membresiaVipRepository.findAllByOrderByMontoAcumuladoDesc();
    }

    @Transactional(readOnly = true)
    public String nombreUsuario(Long idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .map(u -> u.getNombre())
                .orElse("Usuario " + idUsuario);
    }

    
    public int descuentoPorNivel(String nivel) {
    if (nivel == null) {
        return 0;
    }
    return switch (nivel) {
        case "vip1" -> 5;
        case "vip2" -> 10;
        case "vip3" -> 15;
        default -> 0;
    };
    }

// Todos los VIP (vip1, vip2 y vip3) tienen envio gratis
    public boolean envioGratis(String nivel) {
    return nivel != null;
    }

// Devuelve "vip1", "vip2", "vip3", o null si es cliente regular
    @Transactional
    public String nivelDeUsuario(Long idUsuario) {
    evaluarYActualizarNivel(idUsuario);
    MembresiaVipEntity m = membresiaVipRepository.findByIdUsuario(idUsuario).orElse(null);
    return m == null ? null : m.getNivel();
    }

    public double getNivel1() { return nivel1; }
    public double getNivel2() { return nivel2; }
    public double getNivel3() { return nivel3; }

    /**
     * Recalcula monto acumulado y nivel (permite bajar de nivel) tras cancelar o modificar un pedido.
     */
    @Transactional
    public void sincronizarNivel(Long idUsuario) {
        if (idUsuario == null) {
            return;
        }
        double gasto = ventaRepository.sumarComprasPagadasPorUsuario(idUsuario);
        String nivelCalculado = nivelSegunGasto(gasto);
        MembresiaVipEntity membresia = membresiaVipRepository.findByIdUsuario(idUsuario).orElse(null);

        if (nivelCalculado == null) {
            if (membresia != null) {
                membresiaVipRepository.delete(membresia);
            }
            return;
        }

        if (membresia == null) {
            membresia = new MembresiaVipEntity();
            membresia.setIdUsuario(idUsuario);
            membresia.setNivel(nivelCalculado);
            membresia.setFechaAlta(LocalDateTime.now());
        } else if (!nivelCalculado.equals(membresia.getNivel())) {
            membresia.setFechaActualizacion(LocalDateTime.now());
        }
        membresia.setNivel(nivelCalculado);
        membresia.setMontoAcumulado(gasto);
        membresiaVipRepository.save(membresia);
    }
}