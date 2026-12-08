package com.example.demo.adminController;

import com.example.demo.service.VehiculoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/vehiculos")
public class VehiculoAdminController {

    private final VehiculoService vehiculoService;

    public VehiculoAdminController(VehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("vehiculos", vehiculoService.listarTodos());
        model.addAttribute("tiposVehiculo", VehiculoService.TIPOS_VEHICULO);
        model.addAttribute("encargados", VehiculoService.ENCARGADOS_DISPONIBLES);
        return "admin/vehiculos";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam String nombre,
                          @RequestParam String placa,
                          @RequestParam String tipoVehiculo,
                          @RequestParam String tamano,
                          @RequestParam String clasificacion,
                          @RequestParam String encargado,
                          RedirectAttributes redirect) {
        String error = vehiculoService.guardarVehiculo(nombre, placa, tipoVehiculo, tamano, clasificacion, encargado);
        if (error != null) {
            redirect.addFlashAttribute("error", error);
        } else {
            redirect.addFlashAttribute("ok", "Vehículo registrado correctamente");
        }
        return "redirect:/admin/vehiculos";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            vehiculoService.cambiarEstadoActivo(id);
            redirect.addFlashAttribute("ok", "Estado del vehículo actualizado");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/vehiculos";
    }
}