package com.example.demo.controller;

import com.example.demo.model.Producto;
import com.example.demo.service.CategoriaService;
import com.example.demo.service.ProductoService;
import com.example.demo.service.ResenaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class CatalogoController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final ResenaService resenaService;

    public CatalogoController(ProductoService productoService, CategoriaService categoriaService,
                              ResenaService resenaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
        this.resenaService = resenaService;
    }

    @GetMapping({"/catalogo"})
    public String catalogo(@RequestParam(required = false)String categoria, Model model){
        List<Producto> productos;

        if (categoria != null) {
            productos = productoService.listarPorCategoria(categoria);
        } else {
            productos = productoService.listarProductosActivos();
        }

        model.addAttribute("productos", productos);
        model.addAttribute("resumenes", resenaService.resumenesPorProducto());
        model.addAttribute("categorias", categoriaService.listarCategoriasActivas());
        model.addAttribute("categoriaActiva", categoria);
        return "tienda/catalogo";
    }
}
