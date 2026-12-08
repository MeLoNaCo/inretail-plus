package com.inretailplus.service;

import com.inretailplus.entity.ProductoEntity;
import com.inretailplus.entity.ResenaEntity;
import com.inretailplus.entity.UsuarioEntity;
import com.inretailplus.model.ResumenResena;
import com.inretailplus.repository.ProductoRepository;
import com.inretailplus.repository.ResenaRepository;
import com.inretailplus.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ResenaService {

    public static final int MAX_COMENTARIO = 1000;

    private final ResenaRepository resenaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public ResenaService(ResenaRepository resenaRepository,
                         ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository) {
        this.resenaRepository = resenaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // ---------- Validar compra ----------

    @Transactional(readOnly = true)
    public boolean haComprado(Long idUsuario, Long idProducto) {
        return idUsuario != null && idProducto != null
                && resenaRepository.contarCompras(idProducto, idUsuario) > 0;
    }

    // ---------- Registrar ----------

    @Transactional
    public String registrar(Long idUsuario, Long idProducto, int calificacion, String comentario) {
        String error = validar(calificacion, comentario);
        if (error != null) {
            return error;
        }
        ProductoEntity producto = productoRepository.findById(idProducto).orElse(null);
        UsuarioEntity usuario = usuarioRepository.findById(idUsuario).orElse(null);
        if (producto == null || usuario == null) {
            return "Producto o usuario no válido";
        }
        if (!haComprado(idUsuario, idProducto)) {
            return "Solo puedes reseñar productos que hayas comprado";
        }
        if (resenaRepository.findByProductoIdAndUsuarioId(idProducto, idUsuario).isPresent()) {
            return "Ya reseñaste este producto; puedes editar tu reseña";
        }

        ResenaEntity resena = new ResenaEntity();
        resena.setProducto(producto);
        resena.setUsuario(usuario);
        resena.setCalificacion(calificacion);
        resena.setComentario(limpiar(comentario));
        resena.setFechaCreacion(LocalDateTime.now());
        resenaRepository.save(resena);
        return null;
    }

    // ---------- Editar / eliminar (solo el autor) ----------

    @Transactional
    public String editar(Long idResena, Long idUsuario, int calificacion, String comentario) {
        String error = validar(calificacion, comentario);
        if (error != null) {
            return error;
        }
        ResenaEntity resena = resenaRepository.findById(idResena).orElse(null);
        if (resena == null || !resena.getUsuario().getId().equals(idUsuario)) {
            return "Reseña no encontrada";
        }
        resena.setCalificacion(calificacion);
        resena.setComentario(limpiar(comentario));
        resena.setFechaEdicion(LocalDateTime.now());
        resenaRepository.save(resena);
        return null;
    }

    @Transactional
    public String eliminar(Long idResena, Long idUsuario) {
        ResenaEntity resena = resenaRepository.findById(idResena).orElse(null);
        if (resena == null || !resena.getUsuario().getId().equals(idUsuario)) {
            return "Reseña no encontrada";
        }
        resenaRepository.delete(resena);
        return null;
    }

    // ---------- Consultas públicas ----------

    @Transactional(readOnly = true)
    public List<ResenaEntity> listarVisibles(Long idProducto) {
        return resenaRepository.findByProductoIdAndOcultaFalseOrderByFechaCreacionDesc(idProducto);
    }

    /** Reseña del usuario para el producto (aunque esté oculta, para que pueda verla/editarla). */
    @Transactional(readOnly = true)
    public ResenaEntity buscarDeUsuario(Long idUsuario, Long idProducto) {
        return resenaRepository.findByProductoIdAndUsuarioId(idProducto, idUsuario).orElse(null);
    }

    // ---------- Cálculo de valoración (promedio) ----------

    @Transactional(readOnly = true)
    public ResumenResena resumen(Long idProducto) {
        long[] dist = new long[6];
        long total = 0;
        long suma = 0;
        for (Object[] fila : resenaRepository.distribucionVisible(idProducto)) {
            int estrellas = ((Number) fila[0]).intValue();
            long cantidad = ((Number) fila[1]).longValue();
            dist[estrellas] = cantidad;
            total += cantidad;
            suma += (long) estrellas * cantidad;
        }
        if (total == 0) {
            return ResumenResena.VACIO;
        }
        double promedio = Math.round(suma * 10.0 / total) / 10.0;
        return new ResumenResena(promedio, total, dist);
    }

   
    @Transactional(readOnly = true)
    public Map<Long, ResumenResena> resumenesPorProducto() {
        Map<Long, ResumenResena> mapa = new HashMap<>();
        for (Object[] fila : resenaRepository.resumenPorProducto()) {
            double promedio = Math.round(((Number) fila[1]).doubleValue() * 10.0) / 10.0;
            mapa.put(((Number) fila[0]).longValue(),
                    new ResumenResena(promedio, ((Number) fila[2]).longValue(), new long[6]));
        }
        return mapa;
    }

   
    @Transactional(readOnly = true)
    public List<ResenaEntity> listarParaAdmin(String filtro) {
        if ("ocultas".equals(filtro)) {
            return resenaRepository.findByOcultaOrderByFechaCreacionDesc(true);
        }
        if ("visibles".equals(filtro)) {
            return resenaRepository.findByOcultaOrderByFechaCreacionDesc(false);
        }
        return resenaRepository.findAllByOrderByFechaCreacionDesc();
    }

    @Transactional
    public String cambiarVisibilidad(Long idResena, boolean ocultar) {
        ResenaEntity resena = resenaRepository.findById(idResena).orElse(null);
        if (resena == null) {
            return "Reseña no encontrada";
        }
        resena.setOculta(ocultar);
        resenaRepository.save(resena);
        return null;
    }

    @Transactional(readOnly = true)
    public ResenaEntity buscarPorId(Long idResena) {
        return resenaRepository.findById(idResena).orElse(null);
    }

    
    @Transactional
    public String editarComoAdmin(Long idResena, int calificacion, String comentario) {
        String error = validar(calificacion, comentario);
        if (error != null) {
            return error;
        }
        ResenaEntity resena = resenaRepository.findById(idResena).orElse(null);
        if (resena == null) {
            return "Reseña no encontrada";
        }
        resena.setCalificacion(calificacion);
        resena.setComentario(limpiar(comentario));
        resena.setFechaEdicion(LocalDateTime.now());
        resenaRepository.save(resena);
        return null;
    }

    @Transactional
    public String eliminarComoAdmin(Long idResena) {
        if (!resenaRepository.existsById(idResena)) {
            return "Reseña no encontrada";
        }
        resenaRepository.deleteById(idResena);
        return null;
    }

   

    private String validar(int calificacion, String comentario) {
        if (calificacion < 1 || calificacion > 5) {
            return "La calificación debe ser de 1 a 5 estrellas";
        }
        if (comentario != null && comentario.trim().length() > MAX_COMENTARIO) {
            return "El comentario no puede superar los " + MAX_COMENTARIO + " caracteres";
        }
        return null;
    }

    private String limpiar(String comentario) {
        return comentario == null || comentario.isBlank() ? null : comentario.trim();
    }
}
