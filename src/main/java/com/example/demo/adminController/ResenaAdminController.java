package com.example.demo.adminController;

import com.example.demo.service.ResenaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/resenas")
public class ResenaAdminController {

    private final ResenaService resenaService;

    public ResenaAdminController(ResenaService resenaService) {
        this.resenaService = resenaService;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "todas") String filtro, Model model) {
        model.addAttribute("resenas", resenaService.listarParaAdmin(filtro));
        model.addAttribute("filtro", filtro);
        return "admin/resenas";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        var resena = resenaService.buscarPorId(id);
        if (resena == null) {
            redirect.addFlashAttribute("error", "Reseña no encontrada");
            return "redirect:/admin/resenas";
        }
        model.addAttribute("resena", resena);
        return "admin/resena-form";
    }

    @PostMapping("/editar")
    public String guardarEdicion(@RequestParam Long id, @RequestParam int calificacion,
                                 @RequestParam(required = false) String comentario,
                                 RedirectAttributes redirect) {
        String error = resenaService.editarComoAdmin(id, calificacion, comentario);
        if (error != null) {
            redirect.addFlashAttribute("error", error);
            return "redirect:/admin/resenas/editar/" + id;
        }
        redirect.addFlashAttribute("ok", "Reseña actualizada");
        return "redirect:/admin/resenas";
    }

    @PostMapping("/visibilidad")
    public String visibilidad(@RequestParam Long id, @RequestParam boolean ocultar,
                              @RequestParam(defaultValue = "todas") String filtro,
                              RedirectAttributes redirect) {
        String error = resenaService.cambiarVisibilidad(id, ocultar);
        if (error != null) {
            redirect.addFlashAttribute("error", error);
        } else {
            redirect.addFlashAttribute("ok", ocultar ? "Reseña ocultada" : "Reseña visible de nuevo");
        }
        return "redirect:/admin/resenas?filtro=" + filtro;
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Long id,
                           @RequestParam(defaultValue = "todas") String filtro,
                           RedirectAttributes redirect) {
        String error = resenaService.eliminarComoAdmin(id);
        if (error != null) {
            redirect.addFlashAttribute("error", error);
        } else {
            redirect.addFlashAttribute("ok", "Reseña eliminada");
        }
        return "redirect:/admin/resenas?filtro=" + filtro;
    }
}
