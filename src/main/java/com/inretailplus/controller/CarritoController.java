package com.inretailplus.controller;

import com.inretailplus.model.Usuario;
import com.inretailplus.model.Venta;
import com.inretailplus.service.CarritoService;
import com.inretailplus.service.MembresiaVipService;
import com.inretailplus.service.ProductoService;
import com.inretailplus.service.StockTiendaService;
import com.inretailplus.service.UsuarioService;
import com.inretailplus.service.VentaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CarritoController {

    private final CarritoService carritoService;
    private final ProductoService productoService;
    private final VentaService ventaService;
    private final UsuarioService usuarioService;
    private final MembresiaVipService membresiaVipService;
    private final StockTiendaService stockTiendaService;

    public CarritoController(CarritoService carritoService,
                             ProductoService productoService,
                             VentaService ventaService,
                             UsuarioService usuarioService,
                             MembresiaVipService membresiaVipService,
                             StockTiendaService stockTiendaService) {
        this.carritoService = carritoService;
        this.productoService = productoService;
        this.ventaService = ventaService;
        this.usuarioService = usuarioService;
        this.membresiaVipService = membresiaVipService;
        this.stockTiendaService = stockTiendaService;
    }

    @GetMapping("carrito")
    public String carrito(Model model) {
        model.addAttribute("items", carritoService.listar());
        model.addAttribute("total", carritoService.total());
        model.addAttribute("recomendados", productoService.listarProductos());
        return "tienda/carrito";
    }

    @PostMapping("carrito/agregar")
    public String agregar(@RequestParam Long id, HttpServletRequest request) {
        carritoService.agregarCarrito(id);
        return "redirect:" + destino(request);
    }

    @PostMapping("/carrito/quitar")
    public String quitar(@RequestParam Long id, HttpServletRequest request) {
        carritoService.quitar(id);
        return "redirect:" + destino(request);
    }

    @PostMapping("/carrito/cantidad")
    public String cantidad(@RequestParam Long id, @RequestParam int cantidad, HttpServletRequest request) {
        carritoService.cambiarCantidad(id, cantidad);
        return "redirect:" + destino(request);
    }

    private String destino(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        if (referer == null || referer.isBlank()) {
            return "/catalogo";
        }
        return referer;
    }

    @GetMapping("/checkout")
    public String checkout(Authentication auth, Model model) {
        if (carritoService.listar().isEmpty()) {
            return "redirect:/carrito";
        }
        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
        String nivel = membresiaVipService.nivelDeUsuario(usuario.getId());
        int descuentoPct = membresiaVipService.descuentoPorNivel(nivel);

        double subtotal = carritoService.total();
        double descuento = subtotal * descuentoPct / 100.0;
        double subtotalFinal = subtotal - descuento;
        double igv = subtotalFinal * 0.18;
        double envio = membresiaVipService.envioGratis(nivel)
                ? 0.0
                : carritoService.calcularEnvio(subtotalFinal);
        double totalPagar = subtotalFinal + igv + envio;

        model.addAttribute("usuario", usuario);
        model.addAttribute("items", carritoService.listar());
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("nivelVip", nivel);
        model.addAttribute("descuentoPct", descuentoPct);
        model.addAttribute("descuento", descuento);
        model.addAttribute("igv", igv);
        model.addAttribute("envio", envio);
        model.addAttribute("envioDomicilio", envio);
        model.addAttribute("totalPagar", totalPagar);
        model.addAttribute("tiendasDisponibles",
                stockTiendaService.tiendasConStockSuficiente(carritoService.listar()));

        return "tienda/checkout";
    }

    @GetMapping("/pago-resultado")
    public String pagoResultado(@RequestParam(required = false) Long id, Model model) {
        Venta venta = (id == null) ? null : ventaService.buscarPorId(id);
        if (venta == null) {
            return "redirect:/carrito";
        }
        model.addAttribute("venta", venta);
        return "tienda/pago-resultado";
    }

    @PostMapping("/checkout/confirmar")
    public String confirmar(@RequestParam String nombre,
                            @RequestParam(required = false) String direccion,
                            @RequestParam(defaultValue = "DOMICILIO") String modalidad,
                            @RequestParam(required = false) Long idTienda,
                            @RequestParam(defaultValue = "false") boolean retiroAsistido,
                            Authentication auth,
                            RedirectAttributes redirect) {
        if (carritoService.listar().isEmpty()) {
            return "redirect:/carrito";
        }
        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
        String nivel = membresiaVipService.nivelDeUsuario(usuario.getId());
        int descuentoPct = membresiaVipService.descuentoPorNivel(nivel);

        double subtotalFinal = carritoService.total() * (100 - descuentoPct) / 100.0;
        double envio;
        if (VentaService.RETIRO_EXPRESS.equals(modalidad)) {
            envio = 0.0;
        } else {
            envio = membresiaVipService.envioGratis(nivel)
                    ? 0.0
                    : carritoService.calcularEnvio(subtotalFinal);
        }

        try {
            Venta venta = ventaService.crearPedido(usuario, carritoService.listar(),
                    nombre, direccion, modalidad, idTienda, retiroAsistido, envio, descuentoPct);
            carritoService.vaciar();
            return "redirect:/pago-resultado?id=" + venta.getId();
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/checkout";
        }
    }
}