package com.inretailplus.controller;

import com.inretailplus.model.Usuario;
import com.inretailplus.model.Venta;
import com.inretailplus.service.UsuarioService;
import com.inretailplus.service.VentaService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
public class PedidoController {

    private final VentaService ventaService;
    private final UsuarioService usuarioService;

    public PedidoController(VentaService ventaService, UsuarioService usuarioService) {
        this.ventaService = ventaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/cuenta/pedidos/{id}/modificar")
    public String formularioModificar(@PathVariable Long id, Authentication auth,
                                      Model model, HttpServletResponse response,
                                      RedirectAttributes redirect) throws IOException {
        Venta venta = ventaService.buscarPorId(id);
        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
        if (!esPropietarioOAdmin(auth, venta, usuario)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }
        if (!VentaService.RECIBIDO.equals(venta.getEstado())) {
            redirect.addFlashAttribute("error", "Solo puedes modificar pedidos en estado Recibido");
            return "redirect:/cuenta/seguimiento";
        }
        model.addAttribute("venta", venta);
        return "auth/pedido-modificar";
    }

    @PostMapping("/cuenta/pedidos/{id}/modificar")
    public String modificar(@PathVariable Long id,
                            @RequestParam(value = "productoId", required = false) List<Long> productoIds,
                            @RequestParam(value = "cantidad", required = false) List<Integer> cantidades,
                            Authentication auth,
                            RedirectAttributes redirect) {
        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
        String error = ventaService.modificarPedido(id, usuario.getId(), productoIds, cantidades);
        if (error != null) {
            redirect.addFlashAttribute("error", error);
            return "redirect:/cuenta/pedidos/" + id + "/modificar";
        }
        redirect.addFlashAttribute("ok", "Pedido modificado correctamente");
        return "redirect:/cuenta/seguimiento";
    }

    @PostMapping("/cuenta/pedidos/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Authentication auth, RedirectAttributes redirect) {
        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
        String error = ventaService.cancelarPedido(id, usuario.getId());
        if (error != null) {
            redirect.addFlashAttribute("error", error);
        } else {
            redirect.addFlashAttribute("ok", "Pedido cancelado y stock repuesto");
        }
        return "redirect:/cuenta/seguimiento";
    }

    private boolean esPropietarioOAdmin(Authentication auth, Venta venta, Usuario usuario) {
        boolean admin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        return admin || (venta.getIdUsuario() != null && venta.getIdUsuario().equals(usuario.getId()));
    }
}
