package com.inretailplus.adminController;

import com.inretailplus.service.ReclamoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/reclamos")
public class ReclamoAdminController {

    private final ReclamoService reclamoService;

    public ReclamoAdminController(ReclamoService reclamoService) {
        this.reclamoService = reclamoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("reclamos", reclamoService.listarTodos());
        return "admin/reclamos";
    }

    @PostMapping("/responsable")
    public String asignarResponsable(@RequestParam Long id,
                                     @RequestParam String responsable,
                                     RedirectAttributes redirect) {
        String error = reclamoService.asignarResponsable(id, responsable);
        if (error != null) {
            redirect.addFlashAttribute("error", error);
        } else {
            redirect.addFlashAttribute("ok", "Responsable asignado");
        }
        return "redirect:/admin/reclamos";
    }

    @PostMapping("/resolver")
    public String resolver(@RequestParam Long id,
                           @RequestParam String respuesta,
                           RedirectAttributes redirect) {
        String error = reclamoService.resolver(id, respuesta);
        if (error != null) {
            redirect.addFlashAttribute("error", error);
        } else {
            redirect.addFlashAttribute("ok", "Reclamo resuelto");
        }
        return "redirect:/admin/reclamos";
    }
}
