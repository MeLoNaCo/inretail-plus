package com.inretailplus.adminController;

import com.inretailplus.service.ProductoService;
import com.inretailplus.service.StockTiendaService;
import com.inretailplus.service.TiendaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class StockTiendaController {

    private final ProductoService productoService;
    private final TiendaService tiendaService;
    private final StockTiendaService stockTiendaService;

    public StockTiendaController(ProductoService productoService, TiendaService tiendaService,
                                 StockTiendaService stockTiendaService) {
        this.productoService = productoService;
        this.tiendaService = tiendaService;
        this.stockTiendaService = stockTiendaService;
    }

    @GetMapping("/admin/productos/{id}/stock")
    public String editarStock(@PathVariable Long id, Model model) {
        model.addAttribute("producto", productoService.buscarPorId(id));
        model.addAttribute("tiendas", tiendaService.listarActivas());
        model.addAttribute("cantidades", stockTiendaService.mapaCantidadesPorProducto(id));
        return "admin/stock-producto";
    }

    @PostMapping("/admin/productos/{id}/stock")
    public String guardarStock(@PathVariable Long id,
                               @RequestParam(value = "tiendaId", required = false) List<Long> tiendaIds,
                               @RequestParam(value = "cantidad", required = false) List<Integer> cantidades,
                               RedirectAttributes redirect) {
        String error = stockTiendaService.guardarMatriz(id, tiendaIds, cantidades);
        if (error != null) {
            redirect.addFlashAttribute("error", error);
        } else {
            redirect.addFlashAttribute("ok", "Stock actualizado correctamente");
        }
        return "redirect:/admin/productos/" + id + "/stock";
    }
}
