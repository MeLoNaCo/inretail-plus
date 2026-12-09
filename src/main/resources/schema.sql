DROP TABLE IF EXISTS resena;
DROP TABLE IF EXISTS reclamo;
DROP TABLE IF EXISTS membresia_vip;
DROP TABLE IF EXISTS delivery;
DROP TABLE IF EXISTS detalle_venta;
DROP TABLE IF EXISTS venta;
DROP TABLE IF EXISTS stock_tienda;
DROP TABLE IF EXISTS tienda;
DROP TABLE IF EXISTS task;
DROP TABLE IF EXISTS producto;
DROP TABLE IF EXISTS categoria;
DROP TABLE IF EXISTS usuario;

-- 1. Tabla Usuario
CREATE TABLE usuario (
   id BIGINT AUTO_INCREMENT PRIMARY KEY,
   nombre VARCHAR(255) NOT NULL,
   email VARCHAR(255) NOT NULL UNIQUE,
   password VARCHAR(255) NOT NULL,
   telefono VARCHAR(50),
   rol VARCHAR(50) DEFAULT 'CLIENTE',
   activo BOOLEAN DEFAULT TRUE
);

-- 2. Tabla Categoria
CREATE TABLE categoria (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    activo BOOLEAN DEFAULT TRUE
);

-- 3. Tabla Producto
CREATE TABLE producto (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    descripcion TEXT,
    precio DOUBLE NOT NULL,
    stock INT NOT NULL,
    imagen_url VARCHAR(255),
    oferta INT DEFAULT 0,
    activo BOOLEAN DEFAULT TRUE,
    id_categoria BIGINT,
    CONSTRAINT chk_producto_stock CHECK (stock >= 0),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria) REFERENCES categoria(id)
);

-- 3.1 Tabla Tienda (borrado lógico con activo)
CREATE TABLE tienda (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    distrito VARCHAR(255) NOT NULL,
    activo BOOLEAN DEFAULT TRUE NOT NULL
);

-- 3.2 Tabla Stock por tienda (el stock real vive aquí)
CREATE TABLE stock_tienda (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_producto BIGINT NOT NULL,
    id_tienda BIGINT NOT NULL,
    cantidad INT NOT NULL DEFAULT 0,
    CONSTRAINT chk_stock_tienda_cantidad CHECK (cantidad >= 0),
    CONSTRAINT uq_stock_tienda_producto_tienda UNIQUE (id_producto, id_tienda),
    CONSTRAINT fk_stock_tienda_producto FOREIGN KEY (id_producto) REFERENCES producto(id),
    CONSTRAINT fk_stock_tienda_tienda FOREIGN KEY (id_tienda) REFERENCES tienda(id)
);

-- 4. Tabla Venta
CREATE TABLE venta (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    usuario BIGINT NOT NULL,
    nombre_comprador VARCHAR(255),
    direccion VARCHAR(255),
    total DOUBLE NOT NULL,
    envio DOUBLE DEFAULT 0 NOT NULL,
    descuento DOUBLE DEFAULT 0 NOT NULL,
    igv DOUBLE DEFAULT 0 NOT NULL,
    total_pagar DOUBLE DEFAULT 0 NOT NULL,
    id_tienda BIGINT,
    modalidad VARCHAR(30),
    codigo_retiro VARCHAR(6),
    retiro_asistido BOOLEAN DEFAULT FALSE NOT NULL,
    fecha_estimada_retiro TIMESTAMP,
    estado VARCHAR(50) DEFAULT 'RECIBIDO',
    CONSTRAINT uq_venta_codigo_retiro UNIQUE (codigo_retiro),
    CONSTRAINT fk_venta_usuario FOREIGN KEY (usuario) REFERENCES usuario(id),
    CONSTRAINT fk_venta_tienda FOREIGN KEY (id_tienda) REFERENCES tienda(id)
);

-- 5. Tabla Detalle Venta
CREATE TABLE detalle_venta (
   id BIGINT AUTO_INCREMENT PRIMARY KEY,
   id_producto BIGINT NOT NULL,
   cantidad INT NOT NULL,
   precio_unitario DOUBLE NOT NULL,
   id_venta BIGINT NOT NULL,
   CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto) REFERENCES producto(id),
   CONSTRAINT fk_detalle_venta FOREIGN KEY (id_venta) REFERENCES venta(id)
);

-- 5.5 Tabla Vehiculo
CREATE TABLE vehiculo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    placa VARCHAR(50) NOT NULL UNIQUE,
    tipo_vehiculo VARCHAR(50) NOT NULL,
    tamano VARCHAR(100) NOT NULL,
    clasificacion VARCHAR(100) NOT NULL,
    encargado VARCHAR(255) NOT NULL,
    activo BOOLEAN DEFAULT TRUE
);

-- 6. Tabla Delivery
CREATE TABLE delivery (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_venta BIGINT NOT NULL UNIQUE,
    id_vehiculo BIGINT,
    estado VARCHAR(50) DEFAULT 'PENDIENTE',
    responsable VARCHAR(255),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_entrega TIMESTAMP,
    CONSTRAINT fk_delivery_venta FOREIGN KEY (id_venta) REFERENCES venta(id),
    CONSTRAINT fk_delivery_vehiculo FOREIGN KEY (id_vehiculo) REFERENCES vehiculo(id)
);

-- 7. Tabla Membresia VIP
CREATE TABLE membresia_vip (
   id BIGINT AUTO_INCREMENT PRIMARY KEY,
   id_usuario BIGINT NOT NULL UNIQUE,
   nivel VARCHAR(20) NOT NULL,
   fecha_alta TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   fecha_actualizacion TIMESTAMP,
   monto_acumulado DOUBLE NOT NULL,
   CONSTRAINT fk_membresia_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id)
);

-- 8. Tabla Reclamo
CREATE TABLE reclamo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_usuario BIGINT NOT NULL,
    id_venta BIGINT,
    motivo VARCHAR(500) NOT NULL,
    estado VARCHAR(50) DEFAULT 'REGISTRADO',
    responsable VARCHAR(255),
    respuesta VARCHAR(500),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_cierre TIMESTAMP,
    CONSTRAINT fk_reclamo_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id),
    CONSTRAINT fk_reclamo_venta FOREIGN KEY (id_venta) REFERENCES venta(id)
);

-- 9. Tabla Reseña (calificación 1-5 por producto; una por usuario y producto)
CREATE TABLE resena (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_producto BIGINT NOT NULL,
    id_usuario BIGINT NOT NULL,
    calificacion INT NOT NULL,
    comentario VARCHAR(1000),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_edicion TIMESTAMP,
    oculta BOOLEAN DEFAULT FALSE NOT NULL,
    CONSTRAINT chk_resena_calificacion CHECK (calificacion BETWEEN 1 AND 5),
    CONSTRAINT uq_resena_usuario_producto UNIQUE (id_producto, id_usuario),
    CONSTRAINT fk_resena_producto FOREIGN KEY (id_producto) REFERENCES producto(id),
    CONSTRAINT fk_resena_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id)
);
