package com.inretailplus.service;

import com.inretailplus.adapter.VentaAdapter;
import com.inretailplus.entity.DetalleVentaEntity;
import com.inretailplus.entity.ProductoEntity;
import com.inretailplus.entity.TiendaEntity;
import com.inretailplus.entity.VentaEntity;
import com.inretailplus.model.DetalleVenta;
import com.inretailplus.model.Usuario;
import com.inretailplus.model.Venta;
import com.inretailplus.repository.ProductoRepository;
import com.inretailplus.repository.TiendaRepository;
import com.inretailplus.repository.VentaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class VentaService {

    public static final String RECIBIDO = "RECIBIDO";
    public static final String LISTO = "LISTO";
    public static final String ENTREGADO = "ENTREGADO";
    public static final String CANCELADO = "CANCELADO";

    public static final String RETIRO_EXPRESS = "RETIRO_EXPRESS";
    public static final String DOMICILIO = "DOMICILIO";

    public static final List<String> ESTADOS = List.of(RECIBIDO, LISTO, ENTREGADO);

    private static final SecureRandom RANDOM = new SecureRandom();

    private final VentaRepository ventaRepository;
    private final VentaAdapter ventaAdapter;
    private final ProductoRepository productoRepository;
    private final TiendaRepository tiendaRepository;
    private final DeliveryService deliveryService;
    private final MembresiaVipService membresiaVipService;
    private final StockTiendaService stockTiendaService;

    public VentaService(VentaRepository ventaRepository,
                        VentaAdapter ventaAdapter,
                        ProductoRepository productoRepository,
                        TiendaRepository tiendaRepository,
                        DeliveryService deliveryService,
                        MembresiaVipService membresiaVipService,
                        StockTiendaService stockTiendaService) {
        this.ventaRepository = ventaRepository;
        this.ventaAdapter = ventaAdapter;
        this.productoRepository = productoRepository;
        this.tiendaRepository = tiendaRepository;
        this.deliveryService = deliveryService;
        this.membresiaVipService = membresiaVipService;
        this.stockTiendaService = stockTiendaService;
    }

    @Transactional(readOnly = true)
    public long contarVentas() {
        return ventaRepository.countByEstadoNot(CANCELADO);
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

    @Transactional(readOnly = true)
    public List<Venta> listarPedidos(String estado, Long idTienda) {
        return ventaRepository.findAll(Sort.by(Sort.Direction.DESC, "fecha")).stream()
                .filter(v -> estado == null || estado.isBlank() || estado.equals(v.getEstado()))
                .filter(v -> idTienda == null || (v.getTienda() != null && idTienda.equals(v.getTienda().getId())))
                .map(ventaAdapter::toModel)
                .collect(Collectors.toList());
    }

    /**
     * Crea un pedido de retiro en tienda o a domicilio y descuenta el stock correspondiente.
     */
    @Transactional
    public Venta crearPedido(Usuario usuario, List<DetalleVenta> items, String nombre, String direccion,
                             String modalidad, Long idTienda, boolean retiroAsistido,
                             double envio, int descuentoPct) {
        if (usuario == null || usuario.getId() == null) {
            throw new IllegalArgumentException("La venta requiere un usuario");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalStateException("El carrito está vacío");
        }

        String modalidadFinal = RETIRO_EXPRESS.equals(modalidad) ? RETIRO_EXPRESS : DOMICILIO;
        TiendaEntity tienda = null;
        String codigoRetiro = null;
        LocalDateTime fechaEstimada = null;
        String direccionFinal = direccion;

        if (RETIRO_EXPRESS.equals(modalidadFinal)) {
            if (idTienda == null) {
                throw new IllegalStateException("Selecciona una tienda para el retiro");
            }
            tienda = tiendaRepository.findById(idTienda)
                    .orElseThrow(() -> new IllegalStateException("Tienda no encontrada"));
            if (!tienda.isActivo()) {
                throw new IllegalStateException("La tienda seleccionada está inactiva");
            }

            Map<Long, Integer> requerido = new LinkedHashMap<>();
            for (DetalleVenta d : items) {
                requerido.merge(d.getProducto().getId(), d.getCantidad(), Integer::sum);
            }
            for (Map.Entry<Long, Integer> e : requerido.entrySet()) {
                ProductoEntity p = productoRepository.findById(e.getKey())
                        .orElseThrow(() -> new IllegalStateException("Producto no encontrado"));
                if (!p.isActivo()) {
                    throw new IllegalStateException("El producto está inactivo: " + p.getNombre());
                }
                int disponible = stockTiendaService.stockEnTienda(e.getKey(), tienda.getId());
                if (disponible < e.getValue()) {
                    throw new IllegalStateException("Stock insuficiente en Tienda " + tienda.getNombre()
                            + " para " + p.getNombre() + " (quedan " + disponible + ")");
                }
            }

            envio = 0.0;
            fechaEstimada = LocalDateTime.now().plusMinutes(60);
            codigoRetiro = generarCodigoUnico();
            direccionFinal = "Retiro en Tienda " + tienda.getNombre();
        } else {
            if (direccion == null || direccion.isBlank()) {
                throw new IllegalStateException("La dirección es obligatoria para pedidos a domicilio");
            }
        }

        Venta venta = new Venta();
        venta.setFecha(LocalDateTime.now());
        venta.setIdUsuario(usuario.getId());
        venta.setNombreComprador(nombre != null && !nombre.isBlank() ? nombre : usuario.getNombre());
        venta.setDireccion(direccionFinal);
        venta.setModalidad(modalidadFinal);
        venta.setIdTienda(tienda != null ? tienda.getId() : null);
        venta.setRetiroAsistido(retiroAsistido);
        venta.setFechaEstimadaRetiro(fechaEstimada);
        venta.setCodigoRetiro(codigoRetiro);
        venta.setEstado(RECIBIDO);

        // Copiamos cada línea con el precio ya rebajado por el descuento VIP.
        List<DetalleVenta> detallesConDescuento = new ArrayList<>();
        for (DetalleVenta d : items) {
            DetalleVenta copia = new DetalleVenta(d.getProducto(), d.getCantidad());
            copia.setPrecioUnitario(d.getPrecioUnitario() * (100 - descuentoPct) / 100.0);
            detallesConDescuento.add(copia);
        }
        venta.setDetalles(detallesConDescuento);
        venta.setEnvio(envio);

        double subtotalSinDescuento = items.stream().mapToDouble(DetalleVenta::getSubtotal).sum();
        double subtotalFinal = venta.getTotal();
        double igv = redondear(subtotalFinal * 0.18);
        venta.setDescuento(redondear(subtotalSinDescuento - subtotalFinal));
        venta.setIgv(igv);
        venta.setTotalPagar(redondear(subtotalFinal + igv + envio));

        VentaEntity saved = ventaRepository.save(ventaAdapter.toEntity(venta));

        // Descuenta el stock real (por tienda en retiro, global en domicilio).
        for (DetalleVenta d : items) {
            if (RETIRO_EXPRESS.equals(modalidadFinal)) {
                stockTiendaService.descontarStockDeTienda(d.getProducto().getId(), tienda.getId(), d.getCantidad());
            } else {
                stockTiendaService.descontarStock(d.getProducto().getId(), d.getCantidad());
            }
        }

        // El delivery y los vehículos solo se usan en pedidos a domicilio.
        if (DOMICILIO.equals(modalidadFinal)) {
            deliveryService.generarPendiente(saved);
        }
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
    public boolean esPropietario(Long idVenta, Long idUsuario) {
        return ventaRepository.findById(idVenta)
                .map(v -> v.getUsuario() != null && v.getUsuario().getId().equals(idUsuario))
                .orElse(false);
    }

    @Transactional
    public String cancelarPedido(Long idVenta, Long idUsuario) {
        VentaEntity pedido = ventaRepository.findById(idVenta).orElse(null);
        if (pedido == null || pedido.getUsuario() == null
                || !pedido.getUsuario().getId().equals(idUsuario)) {
            return "Pedido no encontrado";
        }
        if (!RECIBIDO.equals(pedido.getEstado())) {
            return "Solo puedes cancelar pedidos en estado Recibido";
        }

        boolean retiro = RETIRO_EXPRESS.equals(pedido.getModalidad());
        Long tiendaId = pedido.getTienda() != null ? pedido.getTienda().getId() : null;

        for (DetalleVentaEntity d : pedido.getDetalles()) {
            if (retiro && tiendaId != null) {
                stockTiendaService.reponerStock(d.getProducto().getId(), tiendaId, d.getCantidad());
            } else {
                stockTiendaService.reponerStockGlobal(d.getProducto().getId(), d.getCantidad());
            }
        }

        pedido.setEstado(CANCELADO);
        ventaRepository.save(pedido);
        deliveryService.eliminarPorVenta(pedido.getId());
        membresiaVipService.sincronizarNivel(idUsuario);
        return null;
    }

    @Transactional
    public String modificarPedido(Long idVenta, Long idUsuario, List<Long> productoIds, List<Integer> cantidades) {
        VentaEntity pedido = ventaRepository.findById(idVenta).orElse(null);
        if (pedido == null || pedido.getUsuario() == null
                || !pedido.getUsuario().getId().equals(idUsuario)) {
            return "Pedido no encontrado";
        }
        if (!RECIBIDO.equals(pedido.getEstado())) {
            return "Solo puedes modificar pedidos en estado Recibido";
        }
        if (productoIds == null || cantidades == null || productoIds.size() != cantidades.size()) {
            return "Datos del pedido inválidos";
        }

        Map<Long, Integer> nuevasCantidades = new LinkedHashMap<>();
        for (int i = 0; i < productoIds.size(); i++) {
            Long productoId = productoIds.get(i);
            Integer cantidad = cantidades.get(i);
            if (productoId == null) {
                continue;
            }
            if (cantidad == null || cantidad < 0) {
                return "La cantidad no puede ser negativa";
            }
            nuevasCantidades.put(productoId, cantidad);
        }

        boolean retiro = RETIRO_EXPRESS.equals(pedido.getModalidad());
        Long tiendaId = pedido.getTienda() != null ? pedido.getTienda().getId() : null;
        if (retiro && tiendaId == null) {
            return "El pedido no tiene una tienda asociada";
        }

        Map<Long, DetalleVentaEntity> existentes = new LinkedHashMap<>();
        for (DetalleVentaEntity d : pedido.getDetalles()) {
            if (d.getProducto() != null) {
                existentes.put(d.getProducto().getId(), d);
            }
        }

        Map<Long, Integer> cantidadesFinales = new LinkedHashMap<>();
        int totalArticulos = 0;
        for (Map.Entry<Long, DetalleVentaEntity> e : existentes.entrySet()) {
            int nueva = nuevasCantidades.getOrDefault(e.getKey(), e.getValue().getCantidad());
            cantidadesFinales.put(e.getKey(), nueva);
            totalArticulos += nueva;
        }
        if (totalArticulos <= 0) {
            return "El pedido debe conservar al menos un producto";
        }

        // RN-07 / RN-08: validamos existencias antes de aplicar cambios.
        for (Map.Entry<Long, Integer> e : cantidadesFinales.entrySet()) {
            DetalleVentaEntity detalle = existentes.get(e.getKey());
            int diferencia = e.getValue() - detalle.getCantidad();
            if (diferencia <= 0) {
                continue;
            }
            ProductoEntity producto = productoRepository.findById(e.getKey()).orElse(null);
            if (producto == null || !producto.isActivo()) {
                return "El producto ya no está disponible";
            }
            if (retiro) {
                int disponible = stockTiendaService.stockEnTienda(e.getKey(), tiendaId);
                if (disponible < diferencia) {
                    return "Stock insuficiente en la tienda para " + producto.getNombre()
                            + " (quedan " + disponible + ")";
                }
            } else if (producto.getStock() < diferencia) {
                return "Stock insuficiente para " + producto.getNombre()
                        + " (quedan " + producto.getStock() + ")";
            }
        }

        // Ajustamos el stock por la diferencia.
        for (Map.Entry<Long, Integer> e : cantidadesFinales.entrySet()) {
            DetalleVentaEntity detalle = existentes.get(e.getKey());
            int diferencia = e.getValue() - detalle.getCantidad();
            if (diferencia == 0) {
                continue;
            }
            if (retiro) {
                stockTiendaService.ajustarStockDeTienda(e.getKey(), tiendaId, diferencia);
            } else if (diferencia > 0) {
                stockTiendaService.descontarStock(e.getKey(), diferencia);
            } else {
                stockTiendaService.reponerStockGlobal(e.getKey(), -diferencia);
            }
        }

        double totalAnterior = pedido.getTotal();
        List<DetalleVentaEntity> aEliminar = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : cantidadesFinales.entrySet()) {
            DetalleVentaEntity detalle = existentes.get(e.getKey());
            if (e.getValue() == 0) {
                aEliminar.add(detalle);
            } else {
                detalle.setCantidad(e.getValue());
            }
        }
        for (DetalleVentaEntity detalle : aEliminar) {
            pedido.getDetalles().remove(detalle);
        }

        double nuevoTotal = redondear(pedido.getDetalles().stream()
                .mapToDouble(DetalleVentaEntity::getSubTotal).sum());
        double nuevoDescuento = totalAnterior > 0
                ? redondear(pedido.getDescuento() * nuevoTotal / totalAnterior)
                : 0.0;
        double igv = redondear(nuevoTotal * 0.18);
        double envio;
        if (retiro) {
            envio = 0.0;
        } else {
            String nivel = membresiaVipService.nivelDeUsuario(idUsuario);
            envio = membresiaVipService.envioGratis(nivel) || nuevoTotal > 200.0
                    ? 0.0
                    : redondear(nuevoTotal * 0.10);
        }

        pedido.setTotal(nuevoTotal);
        pedido.setDescuento(nuevoDescuento);
        pedido.setIgv(igv);
        pedido.setEnvio(envio);
        pedido.setTotalPagar(redondear(nuevoTotal + igv + envio));
        ventaRepository.save(pedido);
        membresiaVipService.sincronizarNivel(idUsuario);
        return null;
    }

    @Transactional
    public String avanzarEstado(Long idVenta) {
        VentaEntity pedido = ventaRepository.findById(idVenta).orElse(null);
        if (pedido == null) {
            return "Pedido no encontrado";
        }
        if (CANCELADO.equals(pedido.getEstado())) {
            return "Un pedido cancelado no puede avanzar";
        }
        int indice = ESTADOS.indexOf(pedido.getEstado());
        if (indice < 0) {
            return "Estado no válido";
        }
        if (indice >= ESTADOS.size() - 1) {
            return "El pedido ya fue entregado";
        }
        pedido.setEstado(ESTADOS.get(indice + 1));
        ventaRepository.save(pedido);
        return null;
    }

    @Transactional(readOnly = true)
    public double contarIngresosTotales() {
        return ventaRepository.sumarTotalVentas();
    }

    private String generarCodigoUnico() {
        for (int i = 0; i < 200; i++) {
            String codigo = String.format("%06d", RANDOM.nextInt(1_000_000));
            if (!ventaRepository.existsByCodigoRetiro(codigo)) {
                return codigo;
            }
        }
        throw new IllegalStateException("No se pudo generar un código de retiro único");
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
