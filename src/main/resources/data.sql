-- USUARIOS (se conservan los existentes y sus contraseñas)
INSERT INTO usuario (nombre, email, password, telefono, rol, activo) VALUES
    ('Usuario Base 1', 'base1@email.com', '$2a$10$nnaB9tnQf/s1eCqYZOl18OdSa.BZUPricWvl/7t.b3zmOrP5GycJa', '999888777', 'CLIENTE', TRUE),
    ('Juan Pérez', 'juan@email.com', '$2a$10$xKv33PWRJccxJZaGnWtNZ.IVUeqMCRElwAJXZOas7vjxWq5K9i3b2', '987654321', 'CLIENTE', TRUE),
    ('Jose Pérez', 'jose@email.com', '$2a$10$xKv33PWRJccxJZaGnWtNZ.IVUeqMCRElwAJXZOas7vjxWq5K9i3b2', '987654322', 'CLIENTE', TRUE);

-- CATEGORÍAS DE SUPERMERCADO Y FARMACIA
INSERT INTO categoria (nombre, activo) VALUES
    ('Abarrotes', TRUE),
    ('Lácteos', TRUE),
    ('Bebidas', TRUE),
    ('Limpieza', TRUE),
    ('Farmacia', TRUE);

-- TIENDAS PARA RETIRO EN TIENDA
INSERT INTO tienda (nombre, direccion, distrito, activo) VALUES
    ('Centro', 'Av. Arequipa 1234', 'Lima', TRUE),
    ('Norte', 'Av. Perú 456', 'San Martín de Porres', TRUE),
    ('Sur', 'Av. Los Héroes 789', 'Chorrillos', TRUE);

-- 25 PRODUCTOS DE SUPERMERCADO Y FARMACIA
INSERT INTO producto (nombre, descripcion, precio, stock, imagen_url, oferta, activo, id_categoria) VALUES
    ('Arroz Costeño Extra 5 kg', 'Arroz extra seleccionado, bolsa de 5 kilogramos', 24.90, 0, 'https://images.unsplash.com/photo-1586201375761-83865001e31c?auto=format&fit=crop&w=600&q=80', 0, TRUE, 1),
    ('Fideos Don Vittorio Spaghetti 500 g', 'Pasta de sémola de trigo, paquete de 500 gramos', 3.50, 0, 'https://images.unsplash.com/photo-1551462147-37885acc36f1?auto=format&fit=crop&w=600&q=80', 0, TRUE, 1),
    ('Aceite Primor Premium 1 L', 'Aceite vegetal premium, botella de 1 litro', 9.90, 0, 'https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?auto=format&fit=crop&w=600&q=80', 10, TRUE, 1),
    ('Azúcar Rubia Dulfina 1 kg', 'Azúcar rubia de caña, bolsa de 1 kilogramo', 4.20, 0, 'https://images.unsplash.com/photo-1581441363689-1f3c3c414635?auto=format&fit=crop&w=600&q=80', 0, TRUE, 1),
    ('Atún Florida en aceite 170 g', 'Atún en trozos en aceite vegetal, lata de 170 gramos', 5.50, 0, 'https://images.unsplash.com/photo-1599084993091-1cb5c0721cc6?auto=format&fit=crop&w=600&q=80', 0, TRUE, 1),
    ('Leche entera Gloria 1 L', 'Leche entera UHT, caja de 1 litro', 4.80, 0, 'https://images.unsplash.com/photo-1550583724-b2692b85b150?auto=format&fit=crop&w=600&q=80', 0, TRUE, 2),
    ('Yogurt Gloria fresa 1 kg', 'Yogurt batido de fresa, balde de 1 kilogramo', 8.90, 0, 'https://images.unsplash.com/photo-1488477181946-6428a0291777?auto=format&fit=crop&w=600&q=80', 15, TRUE, 2),
    ('Queso fresco Bonlé 250 g', 'Queso fresco andino, paquete de 250 gramos', 9.50, 0, 'https://images.unsplash.com/photo-1486297678162-eb2a19b0a32d?auto=format&fit=crop&w=600&q=80', 0, TRUE, 2),
    ('Mantequilla Laive 200 g', 'Mantequilla con sal, tableta de 200 gramos', 7.90, 0, 'https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?auto=format&fit=crop&w=600&q=80', 0, TRUE, 2),
    ('Agua mineral San Mateo 625 ml', 'Agua mineral natural, botella de 625 mililitros', 1.50, 0, 'https://images.unsplash.com/photo-1548839140-29a749e1cf4d?auto=format&fit=crop&w=600&q=80', 0, TRUE, 3),
    ('Inca Kola 1.5 L', 'Gaseosa peruana, botella de 1.5 litros', 6.50, 0, 'https://images.unsplash.com/photo-1581006852262-e4307cf6283a?auto=format&fit=crop&w=600&q=80', 10, TRUE, 3),
    ('Jugo de naranja Tampico 1 L', 'Bebida de naranja, botella de 1 litro', 5.90, 0, 'https://images.unsplash.com/photo-1600271886742-f049cd451bba?auto=format&fit=crop&w=600&q=80', 0, TRUE, 3),
    ('Café Altomayo molido 250 g', 'Café tostado y molido, paquete de 250 gramos', 12.90, 0, 'https://images.unsplash.com/photo-1447933601403-0c6688de566e?auto=format&fit=crop&w=600&q=80', 0, TRUE, 3),
    ('Detergente Ariel 1 kg', 'Detergente en polvo para ropa, bolsa de 1 kilogramo', 12.50, 0, 'https://images.unsplash.com/photo-1585837575652-267c041d77d4?auto=format&fit=crop&w=600&q=80', 20, TRUE, 4),
    ('Lejía Clorox 1 L', 'Lejía desinfectante, botella de 1 litro', 4.90, 0, 'https://images.unsplash.com/photo-1585421514738-01798e348b17?auto=format&fit=crop&w=600&q=80', 0, TRUE, 4),
    ('Jabón Bolívar 3 pack', 'Jabón de tocador, paquete de 3 unidades', 7.50, 0, 'https://images.unsplash.com/photo-1600857544200-b2f666a9a2ec?auto=format&fit=crop&w=600&q=80', 0, TRUE, 4),
    ('Papel higiénico Elite 4 rollos', 'Papel higiénico doble hoja, paquete de 4 rollos', 9.90, 0, 'https://images.unsplash.com/photo-1584556812952-905ffd0c611a?auto=format&fit=crop&w=600&q=80', 10, TRUE, 4),
    ('Limpiador Pino 1 L', 'Limpiador desinfectante aroma pino, botella de 1 litro', 6.20, 0, 'https://images.unsplash.com/photo-1563453392212-326f5e854473?auto=format&fit=crop&w=600&q=80', 0, TRUE, 4),
    ('Ibuprofeno 400 mg 10 tabletas', 'Analgésico y antiinflamatorio, caja de 10 tabletas', 6.90, 0, 'https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?auto=format&fit=crop&w=600&q=80', 0, TRUE, 5),
    ('Paracetamol 500 mg 10 tabletas', 'Analgésico y antipirético, caja de 10 tabletas', 4.50, 0, 'https://images.unsplash.com/photo-1471864190281-a93a3070b6de?auto=format&fit=crop&w=600&q=80', 0, TRUE, 5),
    ('Alcohol 70% 500 ml', 'Alcohol etílico desinfectante, botella de 500 mililitros', 8.50, 0, 'https://images.unsplash.com/photo-1584483766114-2cea6facdf57?auto=format&fit=crop&w=600&q=80', 0, TRUE, 5),
    ('Gel antibacterial 250 ml', 'Gel antibacterial con alcohol, botella de 250 mililitros', 7.90, 0, 'https://images.unsplash.com/photo-1607619056574-7b8d3ee536b2?auto=format&fit=crop&w=600&q=80', 15, TRUE, 5),
    ('Vitamina C 500 mg 30 tabletas', 'Suplemento de vitamina C, frasco de 30 tabletas', 15.90, 0, 'https://images.unsplash.com/photo-1550572017-edd951b55104?auto=format&fit=crop&w=600&q=80', 0, TRUE, 5),
    ('Mascarillas KN95 10 unidades', 'Mascarillas de protección KN95, paquete de 10 unidades', 12.00, 0, 'https://images.unsplash.com/photo-1584634731339-252c581abfc5?auto=format&fit=crop&w=600&q=80', 25, TRUE, 5),
    ('Suero oral 500 ml', 'Solución de rehidratación oral, botella de 500 mililitros', 3.90, 0, 'https://images.unsplash.com/photo-1609840114035-3c981b782dfe?auto=format&fit=crop&w=600&q=80', 0, TRUE, 5);

-- STOCK POR TIENDA (id_tienda: 1 Centro, 2 Norte, 3 Sur)
INSERT INTO stock_tienda (id_producto, id_tienda, cantidad) VALUES
    (1, 1, 24), (1, 2, 18), (1, 3, 12),
    (2, 1, 40), (2, 2, 30), (2, 3, 0),
    (3, 1, 15), (3, 2, 8),  (3, 3, 10),
    (4, 1, 20), (4, 2, 12), (4, 3, 16),
    (5, 1, 30), (5, 2, 25), (5, 3, 20),
    (6, 1, 48), (6, 2, 36), (6, 3, 24),
    (7, 1, 18), (7, 2, 0),  (7, 3, 12),
    (8, 1, 10), (8, 2, 6),  (8, 3, 5),
    (9, 1, 0),  (9, 2, 8),  (9, 3, 7),
    (10, 1, 60), (10, 2, 45), (10, 3, 30),
    (11, 1, 36), (11, 2, 24), (11, 3, 18),
    (12, 1, 20), (12, 2, 14), (12, 3, 10),
    (13, 1, 12), (13, 2, 0),  (13, 3, 9),
    (14, 1, 25), (14, 2, 20), (14, 3, 15),
    (15, 1, 30), (15, 2, 22), (15, 3, 18),
    (16, 1, 40), (16, 2, 30), (16, 3, 25),
    (17, 1, 50), (17, 2, 35), (17, 3, 28),
    (18, 1, 14), (18, 2, 10), (18, 3, 0),
    (19, 1, 22), (19, 2, 16), (19, 3, 12),
    (20, 1, 35), (20, 2, 25), (20, 3, 18),
    (21, 1, 18), (21, 2, 14), (21, 3, 10),
    (22, 1, 20), (22, 2, 12), (22, 3, 8),
    (23, 1, 10), (23, 2, 6),  (23, 3, 4),
    (24, 1, 16), (24, 2, 10), (24, 3, 0),
    (25, 1, 0),  (25, 2, 12), (25, 3, 9);

-- producto.stock = suma del stock de las tiendas
UPDATE producto p SET stock = (
    SELECT COALESCE(SUM(s.cantidad), 0) FROM stock_tienda s WHERE s.id_producto = p.id
);

-- PEDIDOS DE EJEMPLO (los históricos se asignan a Tienda Centro)
INSERT INTO venta (fecha, usuario, nombre_comprador, direccion, total, estado,
                   id_tienda, modalidad, codigo_retiro, retiro_asistido, fecha_estimada_retiro) VALUES
    (DATEADD('MONTH', -5, CURRENT_TIMESTAMP()), 2, 'Juan Pérez', 'Retiro en Tienda Centro', 0, 'ENTREGADO',
     1, 'RETIRO_EXPRESS', '100001', FALSE, DATEADD('HOUR', 1, DATEADD('MONTH', -5, CURRENT_TIMESTAMP()))),
    (DATEADD('MONTH', -4, CURRENT_TIMESTAMP()), 2, 'Juan Pérez', 'Retiro en Tienda Centro', 0, 'ENTREGADO',
     1, 'RETIRO_EXPRESS', '100002', FALSE, DATEADD('HOUR', 1, DATEADD('MONTH', -4, CURRENT_TIMESTAMP()))),
    (DATEADD('MONTH', -3, CURRENT_TIMESTAMP()), 3, 'Jose Pérez', 'Retiro en Tienda Centro', 0, 'ENTREGADO',
     1, 'RETIRO_EXPRESS', '100003', FALSE, DATEADD('HOUR', 1, DATEADD('MONTH', -3, CURRENT_TIMESTAMP()))),
    (DATEADD('MONTH', -2, CURRENT_TIMESTAMP()), 3, 'Jose Pérez', 'Retiro en Tienda Centro', 0, 'ENTREGADO',
     1, 'RETIRO_EXPRESS', '100004', FALSE, DATEADD('HOUR', 1, DATEADD('MONTH', -2, CURRENT_TIMESTAMP()))),
    (DATEADD('MONTH', -1, CURRENT_TIMESTAMP()), 2, 'Juan Pérez', 'Retiro en Tienda Centro', 0, 'LISTO',
     1, 'RETIRO_EXPRESS', '100005', FALSE, DATEADD('HOUR', 1, DATEADD('MONTH', -1, CURRENT_TIMESTAMP()))),
    (CURRENT_TIMESTAMP(), 3, 'Jose Pérez', 'Retiro en Tienda Centro', 0, 'RECIBIDO',
     1, 'RETIRO_EXPRESS', '100006', FALSE, DATEADD('HOUR', 1, CURRENT_TIMESTAMP())),
    (CURRENT_TIMESTAMP(), 2, 'Juan Pérez', 'Retiro en Tienda Centro', 0, 'RECIBIDO',
     1, 'RETIRO_EXPRESS', '100007', TRUE, DATEADD('HOUR', 1, CURRENT_TIMESTAMP())),
    (CURRENT_TIMESTAMP(), 2, 'Juan Pérez', 'Av. Siempre Viva 123, Lima', 0, 'RECIBIDO',
     NULL, 'DOMICILIO', NULL, FALSE, NULL),
    (CURRENT_TIMESTAMP(), 3, 'Jose Pérez', 'Jr. Los Olivos 456, Lima', 0, 'LISTO',
     NULL, 'DOMICILIO', NULL, FALSE, NULL);

-- DETALLES DE VENTA (precio_unitario incluye la oferta vigente)
INSERT INTO detalle_venta (id_producto, cantidad, precio_unitario, id_venta) VALUES
    (1, 2, 24.90, 1), (6, 6, 4.80, 1), (14, 2, 10.00, 1),
    (2, 5, 3.50, 2), (11, 4, 5.85, 2), (18, 2, 6.20, 2),
    (19, 3, 6.90, 3), (20, 2, 4.50, 3), (23, 2, 15.90, 3),
    (7, 2, 7.57, 4), (8, 2, 9.50, 4), (9, 2, 7.90, 4),
    (3, 3, 8.91, 5), (4, 2, 4.20, 5), (5, 4, 5.50, 5),
    (10, 12, 1.50, 6), (12, 3, 5.90, 6), (13, 2, 12.90, 6),
    (24, 2, 9.00, 7), (21, 2, 8.50, 7), (22, 2, 6.72, 7),
    (6, 2, 4.80, 8), (10, 6, 1.50, 8),
    (2, 3, 3.50, 9), (11, 4, 5.85, 9);

UPDATE venta SET total = COALESCE((
    SELECT SUM(d.cantidad * d.precio_unitario) FROM detalle_venta d WHERE d.id_venta = venta.id
), 0);
UPDATE venta SET igv = ROUND(total * 0.18, 2), total_pagar = ROUND(total * 1.18 + envio, 2);

-- RESEÑAS (solo de productos comprados por cada usuario)
INSERT INTO resena (id_producto, id_usuario, calificacion, comentario, fecha_creacion, oculta) VALUES
    (6, 2, 5, 'La leche llegó fresca y bien sellada.', DATEADD('DAY', -20, CURRENT_TIMESTAMP()), FALSE),
    (14, 2, 4, 'Buen detergente, rinde bastante.', DATEADD('DAY', -15, CURRENT_TIMESTAMP()), FALSE),
    (19, 3, 5, 'El ibuprofeno llegó sellado y en buen estado.', DATEADD('DAY', -3, CURRENT_TIMESTAMP()), FALSE),
    (1, 2, 3, 'El arroz cumple, aunque el empaque llegó algo golpeado.', DATEADD('DAY', -30, CURRENT_TIMESTAMP()), FALSE),
    (10, 3, 1, 'El agua llegó con el precinto roto.', DATEADD('DAY', -2, CURRENT_TIMESTAMP()), TRUE);
