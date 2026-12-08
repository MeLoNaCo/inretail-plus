package com.inretailplus.service;

import com.inretailplus.adapter.VentaAdapter;
import com.inretailplus.entity.ProductoEntity;
import com.inretailplus.entity.VentaEntity;
import com.inretailplus.model.DetalleVenta;
import com.inretailplus.model.Usuario;
import com.inretailplus.model.Venta;
import com.inretailplus.repository.ProductoRepository;
import com.inretailplus.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VentaService {


    private final VentaRepository ventaRepository;
    private final VentaAdapter ventaAdapter;
    private final ProductoRepository productoRepository;
    private final DeliveryService deliveryService;
    private final MembresiaVipService membresiaVipService;
    private final StockTiendaService stockTiendaService;

    public VentaService(VentaRepository ventaRepository, VentaAdapter ventaAdapter, ProductoRepository productoRepository, DeliveryService deliveryService, MembresiaVipService membresiaVipService, StockTiendaService stockTiendaService) {
        this.ventaRepository = ventaRepository;
        this.ventaAdapter = ventaAdapter;
        this.productoRepository = productoRepository;
        this.deliveryService = deliveryService;
        this.membresiaVipService = membresiaVipService;
        this.stockTiendaService = stockTiendaService;
    }

    @Transactional(readOnly = true)
    public long contarVentas() {
        return ventaRepository.count();
    }

    @Transactional(readOnly = true)
    public List<Venta> listarVentas() {
        return ventaRepository.findAll().stream()
                .map(ventaAdapter::toModel)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Venta> listarPorUsuario(Long idUsuario) {
        return ventaRepository.findByUsuarioIdOrderByFechaDesc(idUsuario).stream()
                .map(ventaAdapter::toModel)
                .collect(Collectors.toList());
    }

    @Transactional
    public Venta crearVenta(Usuario usuario, List<DetalleVenta> items, String nombre, String direccion, double envio, int descuentoPct) {
        if (usuario == null || usuario.getId() == null) {
            throw new IllegalArgumentException("La venta requiere un usuario");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalStateException("El carrito está vacío");
        }

        for (DetalleVenta d : items) {
            ProductoEntity p = productoRepository.findById(d.getProducto().getId())
                    .orElseThrow(() -> new IllegalStateException("Producto no encontrado"));
            if (!p.isActivo()) {
                throw new IllegalStateException("El producto está inactivo: " + p.getNombre());
            }
            // Descuenta del stock real por tienda y sincroniza producto.stock.
            stockTiendaService.descontarStock(p.getId(), d.getCantidad());
        }

        Venta venta = new Venta();
        venta.setFecha(LocalDateTime.now());
        venta.setIdUsuario(usuario.getId());
        venta.setNombreComprador(nombre != null && !nombre.isBlank() ? nombre : usuario.getNombre());
        venta.setDireccion(direccion);

        // Copiamos cada linea con el precio ya rebajado por el descuento VIP
        List<DetalleVenta> detallesConDescuento = new ArrayList<>();
        for (DetalleVenta d : items) {
            DetalleVenta copia = new DetalleVenta(d.getProducto(), d.getCantidad());
            copia.setPrecioUnitario(d.getPrecioUnitario() * (100 - descuentoPct) / 100.0);
            detallesConDescuento.add(copia);
        }
        venta.setDetalles(detallesConDescuento);
        venta.setEnvio(envio);

        // Montos que se guardan en la base de datos (iguales a los de la boleta)
        double subtotalSinDescuento = items.stream().mapToDouble(DetalleVenta::getSubtotal).sum();
        double subtotalFinal = venta.getTotal();   // productos ya con descuento VIP
        double igv = Math.round(subtotalFinal * 18) / 100.0;
        venta.setDescuento(Math.round((subtotalSinDescuento - subtotalFinal) * 100) / 100.0);
        venta.setIgv(igv);
        venta.setTotalPagar(Math.round((subtotalFinal + igv + envio) * 100) / 100.0);

        VentaEntity saved = ventaRepository.save(ventaAdapter.toEntity(venta));

        deliveryService.generarPendiente(saved);
        membresiaVipService.evaluarYActualizarNivel(usuario.getId());

        venta.setId(saved.getId());
        return venta;

    }

    @Transactional(readOnly = true)
    public Venta buscarPorId(Long id) {
        VentaEntity entity = ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada con id: " + id));
        return ventaAdapter.toModel(entity);
    }

    @Transactional(readOnly = true)
    public double contarIngresosTotales() {
        return ventaRepository.sumarTotalVentas();
    }
}