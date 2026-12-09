package com.inretailplus.service;

import com.inretailplus.entity.ProductoEntity;
import com.inretailplus.entity.StockTiendaEntity;
import com.inretailplus.entity.TiendaEntity;
import com.inretailplus.model.DetalleVenta;
import com.inretailplus.repository.ProductoRepository;
import com.inretailplus.repository.StockTiendaRepository;
import com.inretailplus.repository.TiendaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StockTiendaService {

    private final StockTiendaRepository stockTiendaRepository;
    private final ProductoRepository productoRepository;
    private final TiendaRepository tiendaRepository;

    public StockTiendaService(StockTiendaRepository stockTiendaRepository,
                              ProductoRepository productoRepository,
                              TiendaRepository tiendaRepository) {
        this.stockTiendaRepository = stockTiendaRepository;
        this.productoRepository = productoRepository;
        this.tiendaRepository = tiendaRepository;
    }

    @Transactional(readOnly = true)
    public List<StockTiendaEntity> listarPorProducto(Long productoId) {
        return stockTiendaRepository.findByProductoIdOrderByTiendaNombreAsc(productoId);
    }

    /**
     * Stock visible al público: solo tiendas activas.
     */
    @Transactional(readOnly = true)
    public List<StockTiendaEntity> listarDisponiblePorProducto(Long productoId) {
        return stockTiendaRepository
                .findByProductoIdAndTiendaActivoTrueOrderByTiendaNombreAsc(productoId);
    }

    @Transactional(readOnly = true)
    public Map<Long, Integer> mapaCantidadesPorProducto(Long productoId) {
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (StockTiendaEntity stock : listarPorProducto(productoId)) {
            cantidades.put(stock.getTienda().getId(), stock.getCantidad());
        }
        return cantidades;
    }

    @Transactional(readOnly = true)
    public long totalPorProducto(Long productoId) {
        return stockTiendaRepository.sumCantidadByProductoId(productoId);
    }

    /**
     * Guarda la cantidad de un producto en una tienda concreta y sincroniza el stock total.
     * RN-06: la cantidad nunca puede ser negativa.
     */
    @Transactional
    public String guardarCantidad(Long productoId, Long tiendaId, int cantidad) {
        if (cantidad < 0) {
            return "El stock por tienda no puede ser negativo";
        }

        ProductoEntity producto = productoRepository.findById(productoId).orElse(null);
        if (producto == null) {
            return "Producto no encontrado";
        }

        TiendaEntity tienda = tiendaRepository.findById(tiendaId).orElse(null);
        if (tienda == null) {
            return "Tienda no encontrada";
        }
        if (!tienda.isActivo()) {
            return "No se puede asignar stock a una tienda inactiva";
        }

        StockTiendaEntity stock = stockTiendaRepository
                .findByProductoIdAndTiendaId(productoId, tiendaId)
                .orElseGet(() -> new StockTiendaEntity(producto, tienda, 0));
        stock.setCantidad(cantidad);
        stockTiendaRepository.save(stock);

        sincronizarProducto(productoId);
        return null;
    }

    /**
     * Guarda la matriz completa de cantidades de un producto por tienda.
     */
    @Transactional
    public String guardarMatriz(Long productoId, List<Long> tiendaIds, List<Integer> cantidades) {
        if (tiendaIds == null || cantidades == null || tiendaIds.size() != cantidades.size()) {
            return "Datos de stock inválidos";
        }

        ProductoEntity producto = productoRepository.findById(productoId).orElse(null);
        if (producto == null) {
            return "Producto no encontrado";
        }

        // Validamos todo antes de guardar para no dejar cambios parciales.
        for (int i = 0; i < tiendaIds.size(); i++) {
            Integer cantidad = cantidades.get(i);
            if (cantidad == null || cantidad < 0) {
                return "El stock por tienda no puede ser negativo";
            }
            TiendaEntity tienda = tiendaRepository.findById(tiendaIds.get(i)).orElse(null);
            if (tienda == null) {
                return "Tienda no encontrada";
            }
            if (!tienda.isActivo()) {
                return "No se puede asignar stock a una tienda inactiva";
            }
        }

        for (int i = 0; i < tiendaIds.size(); i++) {
            Long tiendaId = tiendaIds.get(i);
            int cantidad = cantidades.get(i);
            TiendaEntity tienda = tiendaRepository.findById(tiendaId).orElseThrow();
            StockTiendaEntity stock = stockTiendaRepository
                    .findByProductoIdAndTiendaId(productoId, tiendaId)
                    .orElseGet(() -> new StockTiendaEntity(producto, tienda, 0));
            stock.setCantidad(cantidad);
            stockTiendaRepository.save(stock);
        }

        sincronizarProducto(productoId);
        return null;
    }

    /**
     * Recalcula producto.stock como la suma de todas sus tiendas.
     */
    @Transactional
    public void sincronizarProducto(Long productoId) {
        ProductoEntity producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + productoId));
        int total = (int) stockTiendaRepository.sumCantidadByProductoId(productoId);
        producto.setStock(total);
        productoRepository.save(producto);
    }

    /**
     * Ajusta la distribución por tienda para que la suma coincida con el total indicado.
     * Se usa al crear o editar un producto desde el formulario tradicional.
     */
    @Transactional
    public void ajustarTotal(Long productoId, int total) {
        if (total < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }

        List<StockTiendaEntity> filas = stockTiendaRepository
                .findByProductoIdOrderByTiendaNombreAsc(productoId);

        if (filas.isEmpty()) {
            TiendaEntity tienda = primeraTiendaActiva();
            if (tienda == null) {
                throw new IllegalStateException("Debe existir al menos una tienda activa para asignar stock");
            }
            ProductoEntity producto = productoRepository.findById(productoId)
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + productoId));
            stockTiendaRepository.save(new StockTiendaEntity(producto, tienda, total));
            sincronizarProducto(productoId);
            return;
        }

        int actual = filas.stream().mapToInt(StockTiendaEntity::getCantidad).sum();
        int diferencia = total - actual;

        if (diferencia > 0) {
            StockTiendaEntity primera = filas.get(0);
            primera.setCantidad(primera.getCantidad() + diferencia);
        } else if (diferencia < 0) {
            int restante = -diferencia;
            for (StockTiendaEntity fila : filas) {
                int quitar = Math.min(fila.getCantidad(), restante);
                fila.setCantidad(fila.getCantidad() - quitar);
                restante -= quitar;
                if (restante == 0) {
                    break;
                }
            }
            if (restante > 0) {
                throw new IllegalStateException("No hay stock suficiente para ajustar el total");
            }
        }

        stockTiendaRepository.saveAll(filas);
        sincronizarProducto(productoId);
    }

    /**
     * Descuenta stock real de las tiendas respetando RN-06 (nunca negativo).
     * Si un producto antiguo no tuviera filas, crea una con su stock actual antes de descontar.
     */
    @Transactional
    public void descontarStock(Long productoId, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }

        ProductoEntity producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new IllegalStateException("Producto no encontrado"));
        if (!producto.isActivo()) {
            throw new IllegalStateException("El producto está inactivo: " + producto.getNombre());
        }

        List<StockTiendaEntity> filas = stockTiendaRepository
                .findByProductoIdOrderByTiendaNombreAsc(productoId);
        if (filas.isEmpty() && producto.getStock() > 0) {
            TiendaEntity tienda = primeraTiendaActiva();
            if (tienda != null) {
                filas = List.of(stockTiendaRepository.save(
                        new StockTiendaEntity(producto, tienda, producto.getStock())));
            }
        }

        int total = filas.stream().mapToInt(StockTiendaEntity::getCantidad).sum();
        if (total < cantidad) {
            throw new IllegalStateException(
                    "Stock insuficiente para " + producto.getNombre() + " (quedan " + total + ")");
        }

        int restante = cantidad;
        for (StockTiendaEntity fila : filas) {
            int quitar = Math.min(fila.getCantidad(), restante);
            fila.setCantidad(fila.getCantidad() - quitar);
            restante -= quitar;
            if (restante == 0) {
                break;
            }
        }
        stockTiendaRepository.saveAll(filas);
        sincronizarProducto(productoId);
    }

    private TiendaEntity primeraTiendaActiva() {
        List<TiendaEntity> activas = tiendaRepository.findByActivoTrueOrderByNombreAsc();
        return activas.isEmpty() ? null : activas.get(0);
    }

    @Transactional(readOnly = true)
    public int stockEnTienda(Long productoId, Long tiendaId) {
        if (productoId == null || tiendaId == null) {
            return 0;
        }
        return stockTiendaRepository.findByProductoIdAndTiendaId(productoId, tiendaId)
                .map(StockTiendaEntity::getCantidad)
                .orElse(0);
    }

    /**
     * Devuelve las tiendas activas que tienen stock suficiente de todos los productos del carrito.
     * RN-08: solo se puede reservar en una tienda con stock suficiente.
     */
    @Transactional(readOnly = true)
    public List<TiendaEntity> tiendasConStockSuficiente(List<DetalleVenta> items) {
        Map<Long, Integer> requerido = new LinkedHashMap<>();
        if (items != null) {
            for (DetalleVenta d : items) {
                if (d.getProducto() == null || d.getProducto().getId() == null || d.getCantidad() <= 0) {
                    continue;
                }
                requerido.merge(d.getProducto().getId(), d.getCantidad(), Integer::sum);
            }
        }

        List<TiendaEntity> disponibles = new ArrayList<>();
        for (TiendaEntity tienda : tiendaRepository.findByActivoTrueOrderByNombreAsc()) {
            boolean alcanza = true;
            for (Map.Entry<Long, Integer> e : requerido.entrySet()) {
                if (stockEnTienda(e.getKey(), tienda.getId()) < e.getValue()) {
                    alcanza = false;
                    break;
                }
            }
            if (alcanza) {
                disponibles.add(tienda);
            }
        }
        return disponibles;
    }

    /**
     * Descuenta stock real de una tienda concreta (RN-06 / RN-08).
     */
    @Transactional
    public void descontarStockDeTienda(Long productoId, Long tiendaId, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }
        ProductoEntity producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new IllegalStateException("Producto no encontrado"));
        TiendaEntity tienda = tiendaRepository.findById(tiendaId)
                .orElseThrow(() -> new IllegalStateException("Tienda no encontrada"));
        if (!tienda.isActivo()) {
            throw new IllegalStateException("La tienda está inactiva: " + tienda.getNombre());
        }

        StockTiendaEntity stock = stockTiendaRepository
                .findByProductoIdAndTiendaId(productoId, tiendaId)
                .orElse(null);
        int disponible = stock == null ? 0 : stock.getCantidad();
        if (disponible < cantidad) {
            throw new IllegalStateException("Stock insuficiente en Tienda " + tienda.getNombre()
                    + " para " + producto.getNombre() + " (quedan " + disponible + ")");
        }
        stock.setCantidad(disponible - cantidad);
        stockTiendaRepository.save(stock);
        sincronizarProducto(productoId);
    }

    /**
     * Repone stock en una tienda concreta (cancelaciones o reducción de cantidades).
     */
    @Transactional
    public void reponerStock(Long productoId, Long tiendaId, int cantidad) {
        if (cantidad <= 0) {
            return;
        }
        ProductoEntity producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new IllegalStateException("Producto no encontrado"));
        TiendaEntity tienda = tiendaRepository.findById(tiendaId)
                .orElseThrow(() -> new IllegalStateException("Tienda no encontrada"));

        StockTiendaEntity stock = stockTiendaRepository
                .findByProductoIdAndTiendaId(productoId, tiendaId)
                .orElseGet(() -> new StockTiendaEntity(producto, tienda, 0));
        stock.setCantidad(stock.getCantidad() + cantidad);
        stockTiendaRepository.save(stock);
        sincronizarProducto(productoId);
    }

    /**
     * Repone stock sin tienda asociada (pedidos a domicilio): se devuelve a la primera tienda activa.
     */
    @Transactional
    public void reponerStockGlobal(Long productoId, int cantidad) {
        if (cantidad <= 0) {
            return;
        }
        TiendaEntity tienda = primeraTiendaActiva();
        if (tienda == null) {
            throw new IllegalStateException("No hay tiendas activas para reponer stock");
        }
        reponerStock(productoId, tienda.getId(), cantidad);
    }

    /**
     * Ajusta el stock de una tienda concreta: delta > 0 descuenta, delta < 0 repone.
     */
    @Transactional
    public void ajustarStockDeTienda(Long productoId, Long tiendaId, int delta) {
        if (delta > 0) {
            descontarStockDeTienda(productoId, tiendaId, delta);
        } else if (delta < 0) {
            reponerStock(productoId, tiendaId, -delta);
        }
    }
}
