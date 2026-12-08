package com.example.demo.controller;

import com.example.demo.model.Usuario;
import com.example.demo.service.ResenaService;
import com.example.demo.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Bajo /cuenta/** => exige estar logueado (ver SecurityConfig)
@Controller
@RequestMapping("/cuenta/resenas")
public class ResenaController {

    private final ResenaService resenaService;
    private final UsuarioService usuarioService;

    public ResenaController(ResenaService resenaService, UsuarioService usuarioService) {
        this.resenaService = resenaService;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/registrar")
    public String registrar(@RequestParam Long idProducto,
                            @RequestParam int calificacion,
                            @RequestParam(required = false) String comentario,
                            Authentication auth, RedirectAttributes redirect) {
        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
        aviso(redirect, resenaService.registrar(usuario.getId(), idProducto, calificacion, comentario),
                "¡Gracias! Tu reseña fue publicada");
        return volver(idProducto);
    }

    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Long id,
                         @RequestParam Long idProducto,
                         @RequestParam int calificacion,
                         @RequestParam(required = false) String comentario,
                         Authentication auth, RedirectAttributes redirect) {
        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
        aviso(redirect, resenaService.editar(id, usuario.getId(), calificacion, comentario),
                "Tu reseña fue actualizada");
        return volver(idProducto);
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id,
                           @RequestParam Long idProducto,
                           Authentication auth, RedirectAttributes redirect) {
        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
        aviso(redirect, resenaService.eliminar(id, usuario.getId()), "Tu reseña fue eliminada");
        return volver(idProducto);
    }

    private void aviso(RedirectAttributes redirect, String error, String ok) {
        if (error != null) {
            redirect.addFlashAttribute("error", error);
        } else {
            redirect.addFlashAttribute("ok", ok);
        }
    }

    private String volver(Long idProducto) {
        return "redirect:/tienda/producto/" + idProducto + "#resenas";
    }
}
