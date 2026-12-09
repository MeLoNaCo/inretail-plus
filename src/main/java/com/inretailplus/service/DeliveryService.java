package com.inretailplus.service;

import com.inretailplus.entity.DeliveryEntity;
import com.inretailplus.entity.VehiculoEntity;
import com.inretailplus.entity.VentaEntity;
import com.inretailplus.repository.DeliveryRepository;
import com.inretailplus.repository.VehiculoRepository;
import com.inretailplus.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeliveryService {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String EN_REPARTO = "EN_REPARTO";
    public static final String ENTREGADO = "ENTREGADO";

    private final DeliveryRepository deliveryRepository;
    private final VentaRepository ventaRepository;
    private final VehiculoRepository vehiculoRepository;

    public DeliveryService(DeliveryRepository deliveryRepository,
                           VentaRepository ventaRepository,
                           VehiculoRepository vehiculoRepository) {
        this.deliveryRepository = deliveryRepository;
        this.ventaRepository = ventaRepository;
        this.vehiculoRepository = vehiculoRepository;
    }

    @Transactional
    public void generarPendiente(VentaEntity venta) {
        if (venta == null || venta.getId() == null) {
            return;
        }
        // El delivery y los vehículos solo se usan en pedidos a domicilio.
        if (!"DOMICILIO".equals(venta.getModalidad())) {
            return;
        }
        if (deliveryRepository.findByIdVenta(venta.getId()).isPresent()) {
            return;
        }
        DeliveryEntity delivery = new DeliveryEntity();
        delivery.setIdVenta(venta.getId());
        delivery.setEstado(PENDIENTE);
        delivery.setFechaCreacion(LocalDateTime.now());
        deliveryRepository.save(delivery);
    }

    @Transactional
    public String asignarVehiculo(Long id, Long idVehiculo) {
        if (id == null) {
            return "El identificador del delivery es obligatorio";
        }
        if (idVehiculo == null) {
            return "Selecciona un vehículo para asignar";
        }
        DeliveryEntity delivery = buscarPorId(id);
        if (ENTREGADO.equals(delivery.getEstado())) {
            return "Un delivery entregado ya no admite cambios";
        }
        VehiculoEntity vehiculo = vehiculoRepository.findById(idVehiculo)
                .orElseThrow(() -> new IllegalArgumentException("Vehículo no encontrado: " + idVehiculo));

        delivery.setVehiculo(vehiculo);
        delivery.setResponsable(vehiculo.getNombre() + " (" + vehiculo.getEncargado() + ")");
        deliveryRepository.save(delivery);
        return null;
    }

    @Transactional
    public List<DeliveryEntity> listarTodos() {
        ventaRepository.findAll().forEach(this::generarPendiente);
        return deliveryRepository.findAllByOrderByFechaCreacionDesc();
    }

    @Transactional(readOnly = true)
    public DeliveryEntity buscarPorId(Long id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Delivery no encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public DeliveryEntity buscarPorVenta(Long idVenta) {
        return deliveryRepository.findByIdVenta(idVenta).orElse(null);
    }

    @Transactional
    public void eliminarPorVenta(Long idVenta) {
        if (idVenta == null) {
            return;
        }
        deliveryRepository.findByIdVenta(idVenta).ifPresent(deliveryRepository::delete);
    }

    @Transactional
    public String asignarResponsable(Long id, String responsable) {
        if (id == null) {
            return "El identificador del delivery es obligatorio";
        }
        if (responsable == null || responsable.isBlank()) {
            return "El responsable es obligatorio";
        }
        DeliveryEntity delivery = buscarPorId(id);
        if (ENTREGADO.equals(delivery.getEstado())) {
            return "Un delivery entregado ya no admite cambios";
        }
        delivery.setResponsable(responsable.trim());
        deliveryRepository.save(delivery);
        return null;
    }

    @Transactional
    public String actualizarEstado(Long id, String estado) {
        if (id == null) {
            return "El identificador del delivery es obligatorio";
        }
        DeliveryEntity delivery = buscarPorId(id);

        if (!PENDIENTE.equals(estado) && !EN_REPARTO.equals(estado) && !ENTREGADO.equals(estado)) {
            return "Estado no válido";
        }
        if (ENTREGADO.equals(delivery.getEstado())) {
            return "Un delivery entregado ya no admite cambios";
        }

        boolean sinAsignacion = (delivery.getVehiculo() == null)
                && (delivery.getResponsable() == null || delivery.getResponsable().isBlank());

        if (!PENDIENTE.equals(estado) && sinAsignacion) {
            return "Asigna un vehículo antes de iniciar el reparto";
        }
        if (ENTREGADO.equals(estado) && !EN_REPARTO.equals(delivery.getEstado())) {
            return "El delivery debe estar en reparto antes de marcarse como entregado";
        }

        delivery.setEstado(estado);
        if (ENTREGADO.equals(estado)) {
            delivery.setFechaEntrega(LocalDateTime.now());
        }
        deliveryRepository.save(delivery);
        return null;
    }
}