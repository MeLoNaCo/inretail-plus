package com.inretailplus.controller;

import com.inretailplus.entity.DeliveryEntity;
import com.inretailplus.entity.MembresiaVipEntity;
import com.inretailplus.model.Usuario;
import com.inretailplus.model.Venta;
import com.inretailplus.service.DeliveryService;
import com.inretailplus.service.MembresiaVipService;
import com.inretailplus.service.ReclamoService;
import com.inretailplus.service.UsuarioService;
import com.inretailplus.service.VentaService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/cuenta")
public class ClienteController {

    private final UsuarioService usuarioService;
    private final VentaService ventaService;
    private final DeliveryService deliveryService;
    private final MembresiaVipService membresiaVipService;
    private final ReclamoService reclamoService;

    public ClienteController(UsuarioService usuarioService,
                             VentaService ventaService,
                             DeliveryService deliveryService,
                             MembresiaVipService membresiaVipService,
                             ReclamoService reclamoService) {
        this.usuarioService = usuarioService;
        this.ventaService = ventaService;
        this.deliveryService = deliveryService;
        this.membresiaVipService = membresiaVipService;
        this.reclamoService = reclamoService;
    }

    @GetMapping("/seguimiento")
    public String seguimiento(Authentication auth, Model model) {
        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
        List<Venta> misPedidos = ventaService.listarPorUsuario(usuario.getId());

        Map<Long, DeliveryEntity> deliveriesPorVenta = new HashMap<>();
        for (Venta pedido : misPedidos) {
            if (pedido != null && pedido.getId() != null) {
                DeliveryEntity delivery = deliveryService.buscarPorVenta(pedido.getId());
                if (delivery != null) {
                    deliveriesPorVenta.put(pedido.getId(), delivery);
                }
            }
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("misPedidos", misPedidos);
        model.addAttribute("deliveriesPorVenta", deliveriesPorVenta);
        return "auth/seguimiento";
    }

    @GetMapping("/vip")
    public String vip(Authentication auth, Model model) {
        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
        Long idUsuario = usuario.getId();

        membresiaVipService.evaluarYActualizarNivel(idUsuario);

        double gasto = membresiaVipService.gastoAcumulado(idUsuario);
        double faltante = Math.max(0.0, membresiaVipService.montoParaSiguienteNivel(idUsuario));
        MembresiaVipEntity membresia = membresiaVipService.buscarPorUsuario(idUsuario);

        double nivel1 = membresiaVipService.getNivel1();
        double nivel2 = membresiaVipService.getNivel2();
        double nivel3 = membresiaVipService.getNivel3();

        int porcentaje = 0;
        if (membresia == null) {
            porcentaje = nivel1 > 0 ? (int) Math.round((gasto / nivel1) * 100.0) : 0;
        } else if ("vip1".equals(membresia.getNivel())) {
            double tramo = nivel2 - nivel1;
            porcentaje = tramo > 0 ? (int) Math.round(((gasto - nivel1) / tramo) * 100.0) : 100;
        } else if ("vip2".equals(membresia.getNivel())) {
            double tramo = nivel3 - nivel2;
            porcentaje = tramo > 0 ? (int) Math.round(((gasto - nivel2) / tramo) * 100.0) : 100;
        } else if ("vip3".equals(membresia.getNivel())) {
            porcentaje = 100;
        }
        porcentaje = Math.max(0, Math.min(100, porcentaje));

        model.addAttribute("usuario", usuario);
        model.addAttribute("membresia", membresia);
        model.addAttribute("gasto", gasto);
        model.addAttribute("faltante", faltante);
        model.addAttribute("porcentaje", porcentaje);
        model.addAttribute("nivel1", nivel1);
        model.addAttribute("nivel2", nivel2);
        model.addAttribute("nivel3", nivel3);
        return "auth/vip";
    }

    @GetMapping("/reclamos")
    public String reclamos(Authentication auth, Model model) {
        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
        model.addAttribute("usuario", usuario);
        model.addAttribute("misPedidos", ventaService.listarPorUsuario(usuario.getId()));
        model.addAttribute("misReclamos", reclamoService.listarPorUsuario(usuario.getId()));
        return "auth/reclamos";
    }

    @PostMapping("/reclamos/registrar")
    public String registrarReclamo(@RequestParam String motivo,
                                   @RequestParam(required = false) Long idVenta,
                                   Authentication auth,
                                   RedirectAttributes redirect) {
        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
        String error = reclamoService.registrar(usuario.getId(), idVenta, motivo);
        if (error != null) {
            redirect.addFlashAttribute("error", error);
        } else {
            redirect.addFlashAttribute("ok", "Tu reclamo fue registrado");
        }
        return "redirect:/cuenta/reclamos";
    }
}