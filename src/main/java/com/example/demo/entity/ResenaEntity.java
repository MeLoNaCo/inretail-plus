package com.example.demo.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity(name = "Resena")
@Table(name = "resena")
public class ResenaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private ProductoEntity producto;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private UsuarioEntity usuario;

    private int calificacion;

    private String comentario;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_edicion")
    private LocalDateTime fechaEdicion;

    // Moderación: una reseña oculta no se muestra ni cuenta en el promedio
    private boolean oculta = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ProductoEntity getProducto() { return producto; }
    public void setProducto(ProductoEntity producto) { this.producto = producto; }

    public UsuarioEntity getUsuario() { return usuario; }
    public void setUsuario(UsuarioEntity usuario) { this.usuario = usuario; }

    public int getCalificacion() { return calificacion; }
    public void setCalificacion(int calificacion) { this.calificacion = calificacion; }

    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaEdicion() { return fechaEdicion; }
    public void setFechaEdicion(LocalDateTime fechaEdicion) { this.fechaEdicion = fechaEdicion; }

    public boolean isOculta() { return oculta; }
    public void setOculta(boolean oculta) { this.oculta = oculta; }

    /** Nombre público: primer nombre + inicial del apellido (ej. "Juan P."). */
    public String getAutor() {
        String nombre = usuario != null && usuario.getNombre() != null ? usuario.getNombre().trim() : "";
        if (nombre.isEmpty()) {
            return "Cliente";
        }
        String[] partes = nombre.split("\\s+");
        if (partes.length == 1) {
            return partes[0];
        }
        return partes[0] + " " + Character.toUpperCase(partes[partes.length - 1].charAt(0)) + ".";
    }
}
