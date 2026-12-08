package com.example.demo.adminController;

import com.example.demo.entity.DeliveryEntity;
import com.example.demo.service.DeliveryService;
import com.example.demo.service.VehiculoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/deliveries")
public class DeliveryAdminController {

    private final DeliveryService deliveryService;
    private final VehiculoService vehiculoService;

    public DeliveryAdminController(DeliveryService deliveryService, VehiculoService vehiculoService) {
        this.deliveryService = deliveryService;
        this.vehiculoService = vehiculoService;
    }

    @GetMapping
    public String listar(Model model) {
        List<DeliveryEntity> deliveries = deliveryService.listarTodos();

        long totalPendientes = deliveries.stream()
                .filter(d -> DeliveryService.PENDIENTE.equals(d.getEstado()))
                .count();
        long totalEnReparto = deliveries.stream()
                .filter(d -> DeliveryService.EN_REPARTO.equals(d.getEstado()))
                .count();
        long totalEntregados = deliveries.stream()
                .filter(d -> DeliveryService.ENTREGADO.equals(d.getEstado()))
                .count();

        model.addAttribute("deliveries", deliveries);
        model.addAttribute("vehiculos", vehiculoService.listarActivos());
        model.addAttribute("totalPendientes", totalPendientes);
        model.addAttribute("totalEnReparto", totalEnReparto);
        model.addAttribute("totalEntregados", totalEntregados);
        model.addAttribute("totalDeliveries", deliveries.size());
        return "admin/deliveries";
    }

    @PostMapping("/vehiculo")
    public String asignarVehiculo(@RequestParam Long id,
                                  @RequestParam(required = false) Long idVehiculo,
                                  RedirectAttributes redirect) {
        try {
            String error = deliveryService.asignarVehiculo(id, idVehiculo);
            if (error != null) {
                redirect.addFlashAttribute("error", error);
            } else {
                redirect.addFlashAttribute("ok", "Vehículo asignado");
            }
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/deliveries";
    }

    @PostMapping("/responsable")
    public String asignarResponsable(@RequestParam Long id,
                                     @RequestParam(required = false) String responsable,
                                     RedirectAttributes redirect) {
        try {
            String error = deliveryService.asignarResponsable(id, responsable);
            if (error != null) {
                redirect.addFlashAttribute("error", error);
            } else {
                redirect.addFlashAttribute("ok", "Responsable asignado");
            }
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/deliveries";
    }

    @PostMapping("/estado")
    public String actualizarEstado(@RequestParam Long id,
                                   @RequestParam(required = false) String estado,
                                   RedirectAttributes redirect) {
        try {
            String error = deliveryService.actualizarEstado(id, estado);
            if (error != null) {
                redirect.addFlashAttribute("error", error);
            } else {
                redirect.addFlashAttribute("ok", "Estado actualizado");
            }
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/deliveries";
    }
}