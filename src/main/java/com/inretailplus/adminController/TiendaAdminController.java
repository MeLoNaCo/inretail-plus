package com.inretailplus.adminController;

import com.inretailplus.entity.TiendaEntity;
import com.inretailplus.service.TiendaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class TiendaAdminController {

    private final TiendaService tiendaService;

    public TiendaAdminController(TiendaService tiendaService) {
        this.tiendaService = tiendaService;
    }

    @GetMapping("/admin/tiendas")
    public String listar(Model model) {
        model.addAttribute("tiendas", tiendaService.listarTodas());
        return "admin/tiendas";
    }

    @GetMapping("/admin/tiendas/nuevo")
    public String nueva(Model model) {
        model.addAttribute("tienda", new TiendaEntity());
        return "admin/tienda-form";
    }

    @GetMapping("/admin/tiendas/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("tienda", tiendaService.buscarPorId(id));
        return "admin/tienda-form";
    }

    @PostMapping("/admin/tiendas/guardar")
    public String guardar(@ModelAttribute TiendaEntity tienda, Model model) {
        String error = tiendaService.guardar(tienda);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("tienda", tienda);
            return "admin/tienda-form";
        }
        return "redirect:/admin/tiendas";
    }

    @PostMapping("/admin/tiendas/{id}/desactivar")
    public String desactivar(@PathVariable Long id) {
        tiendaService.desactivar(id);
        return "redirect:/admin/tiendas";
    }

    @PostMapping("/admin/tiendas/{id}/activar")
    public String activar(@PathVariable Long id) {
        tiendaService.activar(id);
        return "redirect:/admin/tiendas";
    }
}
