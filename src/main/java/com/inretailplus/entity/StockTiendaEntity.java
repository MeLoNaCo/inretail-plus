package com.inretailplus.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity(name = "stock_tienda")
@Table(name = "stock_tienda", uniqueConstraints = {
        @UniqueConstraint(name = "uq_stock_tienda_producto_tienda", columnNames = {"id_producto", "id_tienda"})
})
public class StockTiendaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private ProductoEntity producto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tienda", nullable = false)
    private TiendaEntity tienda;

    private int cantidad;

    public StockTiendaEntity() {
    }

    public StockTiendaEntity(ProductoEntity producto, TiendaEntity tienda, int cantidad) {
        this.producto = producto;
        this.tienda = tienda;
        this.cantidad = Math.max(0, cantidad);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ProductoEntity getProducto() {
        return producto;
    }

    public void setProducto(ProductoEntity producto) {
        this.producto = producto;
    }

    public TiendaEntity getTienda() {
        return tienda;
    }

    public void setTienda(TiendaEntity tienda) {
        this.tienda = tienda;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("El stock por tienda no puede ser negativo");
        }
        this.cantidad = cantidad;
    }
}
