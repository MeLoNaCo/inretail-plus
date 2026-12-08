package com.example.demo.controller;

import com.example.demo.entity.ResenaEntity;
import com.example.demo.model.Producto;
import com.example.demo.model.Usuario;
import com.example.demo.service.ProductoService;
import com.example.demo.service.ResenaService;
import com.example.demo.service.UsuarioService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class TiendaController {

    private final ProductoService productoService;
    private final ResenaService resenaService;
    private final UsuarioService usuarioService;

    public TiendaController(ProductoService productoService, ResenaService resenaService,
                            UsuarioService usuarioService) {
        this.productoService = productoService;
        this.resenaService = resenaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/tienda/producto/{id}")
    public String detalle(@PathVariable Long id, Authentication auth, Model model) {
        Producto producto;
        try {
            producto = productoService.buscarPorId(id);
        } catch (RuntimeException e) {
            return "redirect:/catalogo";
        }
        if (!producto.isActivo()) {
            return "redirect:/catalogo";
        }

        boolean logueado = auth != null && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken);
        boolean puedeResenar = false;
        ResenaEntity miResena = null;
        if (logueado) {
            Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
            puedeResenar = resenaService.haComprado(usuario.getId(), id);
            miResena = resenaService.buscarDeUsuario(usuario.getId(), id);
        }

        model.addAttribute("producto", producto);
        model.addAttribute("resumen", resenaService.resumen(id));
        model.addAttribute("resenas", resenaService.listarVisibles(id));
        model.addAttribute("logueado", logueado);
        model.addAttribute("puedeResenar", puedeResenar);
        model.addAttribute("miResena", miResena);
        return "tienda/producto-detalle";
    }
}
