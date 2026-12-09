package com.inretailplus.adminController;

import com.inretailplus.service.TiendaService;
import com.inretailplus.service.VentaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PedidoAdminController {

    private final VentaService ventaService;
    private final TiendaService tiendaService;

    public PedidoAdminController(VentaService ventaService, TiendaService tiendaService) {
        this.ventaService = ventaService;
        this.tiendaService = tiendaService;
    }

    @GetMapping("/admin/pedidos")
    public String listar(@RequestParam(required = false) String estado,
                         @RequestParam(required = false) Long idTienda,
                         Model model) {
        model.addAttribute("pedidos", ventaService.listarPedidos(estado, idTienda));
        model.addAttribute("tiendas", tiendaService.listarTodas());
        model.addAttribute("estados", VentaService.ESTADOS);
        model.addAttribute("estadoFiltro", estado);
        model.addAttribute("tiendaFiltro", idTienda);
        return "admin/pedidos";
    }

    @PostMapping("/admin/pedidos/{id}/avanzar")
    public String avanzar(@PathVariable Long id, RedirectAttributes redirect) {
        String error = ventaService.avanzarEstado(id);
        if (error != null) {
            redirect.addFlashAttribute("error", error);
        } else {
            redirect.addFlashAttribute("ok", "Estado del pedido actualizado");
        }
        return "redirect:/admin/pedidos";
    }
}
