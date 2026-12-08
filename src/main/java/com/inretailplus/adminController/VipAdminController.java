package com.inretailplus.adminController;

import com.inretailplus.model.Usuario;
import com.inretailplus.service.MembresiaVipService;
import com.inretailplus.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/clientes-vip")
public class VipAdminController {

    public record FilaVip(Long idUsuario, String nombre, String nivel, Double monto,
                          String fechaAlta, String fechaActualizacion) {}

    private final MembresiaVipService membresiaVipService;
    private final UsuarioService usuarioService;

    public VipAdminController(MembresiaVipService membresiaVipService,
                              UsuarioService usuarioService) {
        this.membresiaVipService = membresiaVipService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(Model model) {
        List<FilaVip> filas = new ArrayList<>();

        membresiaVipService.listarTodasSincronizadas().forEach(m -> {
            Usuario u = usuarioService.buscarPorId(m.getIdUsuario());
            filas.add(new FilaVip(
                    m.getIdUsuario(),
                    u != null ? u.getNombre() : "Usuario " + m.getIdUsuario(),
                    m.getNivel(),
                    m.getMontoAcumulado() != null ? m.getMontoAcumulado() : 0.0,
                    m.getFechaAlta() != null ? m.getFechaAlta().toString() : "-",
                    m.getFechaActualizacion() != null ? m.getFechaActualizacion().toString() : "-"
            ));
        });

        model.addAttribute("filas", filas);
        model.addAttribute("nivel1", membresiaVipService.getNivel1());
        model.addAttribute("nivel2", membresiaVipService.getNivel2());
        model.addAttribute("nivel3", membresiaVipService.getNivel3());
        return "admin/clientes-vip";
    }
}