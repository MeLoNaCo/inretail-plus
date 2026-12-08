package com.inretailplus.controller;

import com.inretailplus.entity.ResenaEntity;
import com.inretailplus.model.Producto;
import com.inretailplus.model.Usuario;
import com.inretailplus.service.ProductoService;
import com.inretailplus.service.ResenaService;
import com.inretailplus.service.StockTiendaService;
import com.inretailplus.service.UsuarioService;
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
    private final StockTiendaService stockTiendaService;

    public TiendaController(ProductoService productoService, ResenaService resenaService,
                            UsuarioService usuarioService, StockTiendaService stockTiendaService) {
        this.productoService = productoService;
        this.resenaService = resenaService;
        this.usuarioService = usuarioService;
        this.stockTiendaService = stockTiendaService;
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
        model.addAttribute("stockTiendas", stockTiendaService.listarDisponiblePorProducto(id));
        model.addAttribute("resumen", resenaService.resumen(id));
        model.addAttribute("resenas", resenaService.listarVisibles(id));
        model.addAttribute("logueado", logueado);
        model.addAttribute("puedeResenar", puedeResenar);
        model.addAttribute("miResena", miResena);
        return "tienda/producto-detalle";
    }
}
