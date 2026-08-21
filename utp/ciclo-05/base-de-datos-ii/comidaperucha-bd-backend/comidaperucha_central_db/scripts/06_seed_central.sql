-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 06_seed_central.sql
-- DESCRIPCIÓN:
-- Carga datos maestros en la base central.
-- MOTOR: PostgreSQL
-- BASE DE DATOS: comidaperucha_central_db
-- =====================================================

-- IMPORTANTE:
-- Este script debe ejecutarse conectado a la base de datos comidaperucha_central_db.
-- No debe ejecutarse en las bases nodo/local.

BEGIN;

-- =====================================================
-- 1. ROLES
-- =====================================================

INSERT INTO roles (rol_id, nombre, descripcion, estado)
VALUES
    (1, 'ADMIN', 'Administrador general del sistema.', TRUE),
    (2, 'OPERADOR', 'Usuario encargado de revisar y atender pedidos.', TRUE),
    (3, 'ANALISTA', 'Usuario encargado de consultar reportes e indicadores.', TRUE)
ON CONFLICT (nombre) DO NOTHING;

-- =====================================================
-- 2. USUARIOS
-- Nota:
-- password_hash contiene valores referenciales para prototipo.
-- En backend real, las contraseñas deberán cifrarse correctamente.
-- =====================================================

INSERT INTO usuarios (usuario_id, rol_id, nombres, apellidos, correo, password_hash, estado)
VALUES
    (1, 1, 'Adrian', 'Pisco Soto', 'admin@comidaperucha.test', '$2a$10$hash.admin.demo', TRUE),
    (2, 2, 'Carlos', 'Ramirez Torres', 'operador1@comidaperucha.test', '$2a$10$hash.operador1.demo', TRUE),
    (3, 2, 'Mariana', 'Lopez Castillo', 'operador2@comidaperucha.test', '$2a$10$hash.operador2.demo', TRUE),
    (4, 3, 'Lucia', 'Fernandez Vega', 'analista1@comidaperucha.test', '$2a$10$hash.analista1.demo', TRUE),
    (5, 3, 'Diego', 'Salazar Rojas', 'analista2@comidaperucha.test', '$2a$10$hash.analista2.demo', TRUE)
ON CONFLICT (correo) DO NOTHING;

-- =====================================================
-- 3. CLIENTES
-- Datos referenciales para pruebas.
-- =====================================================

INSERT INTO clientes (cliente_id, nombres, apellidos, documento, telefono, correo, estado)
VALUES
    (1, 'Juan', 'Pérez Torres', '70000001', '987100001', 'juan.perez@email.com', TRUE),
    (2, 'María', 'Gómez Rojas', '70000002', '987100002', 'maria.gomez@email.com', TRUE),
    (3, 'Luis', 'Ramírez Soto', '70000003', '987100003', 'luis.ramirez@email.com', TRUE),
    (4, 'Ana', 'Fernández Díaz', '70000004', '987100004', 'ana.fernandez@email.com', TRUE),
    (5, 'Pedro', 'Castillo Vega', '70000005', '987100005', 'pedro.castillo@email.com', TRUE),
    (6, 'Carla', 'Mendoza Ruiz', '70000006', '987100006', 'carla.mendoza@email.com', TRUE),
    (7, 'Jorge', 'Salazar López', '70000007', '987100007', 'jorge.salazar@email.com', TRUE),
    (8, 'Rosa', 'Torres Medina', '70000008', '987100008', 'rosa.torres@email.com', TRUE),
    (9, 'Miguel', 'Vargas Núñez', '70000009', '987100009', 'miguel.vargas@email.com', TRUE),
    (10, 'Paola', 'Herrera Campos', '70000010', '987100010', 'paola.herrera@email.com', TRUE),
    (11, 'Diego', 'Rojas Flores', '70000011', '987100011', 'diego.rojas@email.com', TRUE),
    (12, 'Valeria', 'Cruz Paredes', '70000012', '987100012', 'valeria.cruz@email.com', TRUE),
    (13, 'Andrés', 'Navarro León', '70000013', '987100013', 'andres.navarro@email.com', TRUE),
    (14, 'Camila', 'Reyes Molina', '70000014', '987100014', 'camila.reyes@email.com', TRUE),
    (15, 'Fernando', 'Ortega Silva', '70000015', '987100015', 'fernando.ortega@email.com', TRUE),
    (16, 'Patricia', 'Delgado Peña', '70000016', '987100016', 'patricia.delgado@email.com', TRUE),
    (17, 'Ricardo', 'Luna Castro', '70000017', '987100017', 'ricardo.luna@email.com', TRUE),
    (18, 'Sofía', 'Aguilar Bravo', '70000018', '987100018', 'sofia.aguilar@email.com', TRUE),
    (19, 'Héctor', 'Mori Sánchez', '70000019', '987100019', 'hector.mori@email.com', TRUE),
    (20, 'Gabriela', 'Ponce Rivas', '70000020', '987100020', 'gabriela.ponce@email.com', TRUE),
    (21, 'Oscar', 'Quispe Huamán', '70000021', '987100021', 'oscar.quispe@email.com', TRUE),
    (22, 'Natalia', 'Cáceres Soto', '70000022', '987100022', 'natalia.caceres@email.com', TRUE),
    (23, 'Alonso', 'Mejía Prado', '70000023', '987100023', 'alonso.mejia@email.com', TRUE),
    (24, 'Daniela', 'Ramos Vidal', '70000024', '987100024', 'daniela.ramos@email.com', TRUE),
    (25, 'Sebastián', 'Fuentes Robles', '70000025', '987100025', 'sebastian.fuentes@email.com', TRUE),
    (26, 'Renata', 'Vera Salinas', '70000026', '987100026', 'renata.vera@email.com', TRUE),
    (27, 'Bruno', 'Campos Arias', '70000027', '987100027', 'bruno.campos@email.com', TRUE),
    (28, 'Luciana', 'Ríos Valdez', '70000028', '987100028', 'luciana.rios@email.com', TRUE),
    (29, 'Mateo', 'Peña Morales', '70000029', '987100029', 'mateo.pena@email.com', TRUE),
    (30, 'Andrea', 'Santos León', '70000030', '987100030', 'andrea.santos@email.com', TRUE)
ON CONFLICT (documento) DO NOTHING;

-- =====================================================
-- 4. CATEGORÍAS
-- =====================================================

INSERT INTO categorias (categoria_id, nombre, descripcion, estado)
VALUES
    (1, 'SANGUCHES', 'Sánguches criollos preparados con pan artesanal.', TRUE),
    (2, 'BEBIDAS', 'Bebidas tradicionales y refrescos.', TRUE),
    (3, 'ACOMPAÑAMIENTOS', 'Productos complementarios para acompañar pedidos.', TRUE),
    (4, 'COMBOS', 'Combinaciones de productos para consumo individual o grupal.', TRUE),
    (5, 'POSTRES', 'Opciones dulces y complementos finales.', TRUE),
    (6, 'PROMOCIONES', 'Categoría referencial para campañas comerciales.', TRUE)
ON CONFLICT (nombre) DO NOTHING;

-- =====================================================
-- 5. PRODUCTOS
-- =====================================================

INSERT INTO productos (
    producto_id,
    categoria_id,
    nombre,
    descripcion,
    precio,
    imagen_url,
    destacado,
    estado
)
VALUES
    (1, 1, 'Sánguche de Chicharrón', 'Pan artesanal con chicharrón crocante, camote frito y salsa criolla.', 18.90, NULL, TRUE, TRUE),
    (2, 1, 'Sánguche de Pavo', 'Pavo jugoso acompañado de pan artesanal y salsas de la casa.', 19.90, NULL, TRUE, TRUE),
    (3, 1, 'Sánguche de Asado', 'Asado jugoso con salsa criolla y pan artesanal recién tostado.', 20.90, NULL, TRUE, TRUE),
    (4, 1, 'Sánguche Mixto Criollo', 'Combinación de carnes de la casa con cremas criollas y pan artesanal.', 21.90, NULL, FALSE, TRUE),
    (5, 1, 'Sánguche de Pollo Deshilachado', 'Pollo deshilachado con cremas criollas y pan artesanal.', 17.90, NULL, FALSE, TRUE),
    (6, 1, 'Hamburguesa Criolla', 'Hamburguesa con toque criollo, papas y cremas de la casa.', 16.90, NULL, TRUE, TRUE),

    (7, 2, 'Chicha Morada', 'Bebida tradicional peruana preparada con maíz morado, frutas y especias.', 8.90, NULL, TRUE, TRUE),
    (8, 2, 'Café Pasado', 'Café peruano servido caliente para acompañar sánguches y desayunos.', 6.90, NULL, FALSE, TRUE),
    (9, 2, 'Limonada Frozen', 'Bebida refrescante de limón con textura frozen.', 9.90, NULL, FALSE, TRUE),
    (10, 2, 'Gaseosa Personal', 'Bebida gaseosa personal para acompañar pedidos.', 5.90, NULL, FALSE, TRUE),
    (11, 2, 'Emoliente', 'Bebida caliente tradicional preparada con hierbas naturales.', 7.90, NULL, FALSE, TRUE),

    (12, 3, 'Camote Frito', 'Camote dorado y ligeramente dulce, ideal para acompañar sánguches criollos.', 7.90, NULL, FALSE, TRUE),
    (13, 3, 'Papas Fritas Personales', 'Papas fritas crocantes en porción personal.', 8.90, NULL, FALSE, TRUE),
    (14, 3, 'Papas Fritas Familiares', 'Papas fritas en porción familiar para compartir.', 14.90, NULL, FALSE, TRUE),
    (15, 3, 'Salsa Criolla Extra', 'Porción adicional de salsa criolla fresca.', 3.90, NULL, FALSE, TRUE),

    (16, 4, 'Combo Criollo Personal', 'Sánguche de la casa con bebida tradicional y acompañamiento.', 24.90, NULL, TRUE, TRUE),
    (17, 4, 'Combo Familiar', 'Cuatro sánguches, papas familiares y bebida grande.', 54.90, NULL, TRUE, TRUE),
    (18, 4, 'Combo Full Ají', 'Sánguche con pollo deshilachado y cremas criollas.', 15.90, NULL, FALSE, TRUE),

    (19, 5, 'Alfajor Artesanal', 'Postre tradicional relleno de manjar blanco.', 6.90, NULL, FALSE, TRUE),
    (20, 5, 'Mazamorra Morada', 'Postre peruano tradicional preparado con maíz morado.', 7.90, NULL, FALSE, TRUE)
ON CONFLICT (categoria_id, nombre) DO NOTHING;

-- =====================================================
-- 6. LOCALES / NODOS OPERATIVOS
-- nombre_base_datos permite mapear cada local con su base nodo.
-- =====================================================

INSERT INTO locales (
    local_id,
    codigo_nodo,
    nombre,
    direccion,
    distrito,
    telefono,
    horario_atencion,
    nombre_base_datos,
    tipo_nodo,
    estado
)
VALUES
    (1, 'NODO-ACD-001', 'Aula Demo Central', 'Punto de atención simulado 01', 'Aula Demo Central', '900000101', '08:00 a 22:00', 'comidaperucha_nodo_aula_central_db', 'LOCAL', TRUE),
    (2, 'NODO-CNO-002', 'Nodo Cocina Norte', 'Punto de atención simulado 02', 'Zona Demo Norte', '900000102', '08:00 a 22:00', 'comidaperucha_nodo_cocina_norte_db', 'LOCAL', TRUE),
    (3, 'NODO-CSU-003', 'Nodo Cocina Sur', 'Punto de atención simulado 03', 'Nodo Cocina Sur', '900000103', '08:00 a 22:00', 'comidaperucha_nodo_cocina_sur_db', 'LOCAL', TRUE),
    (4, 'NODO-CES-004', 'Nodo Cocina Este', 'Punto de atención simulado 04', 'Nodo Cocina Este', '900000104', '08:00 a 22:00', 'comidaperucha_nodo_cocina_este_db', 'LOCAL', TRUE),
    (5, 'NODO-CDM-005', 'Central Demo Académica', 'Punto de atención simulado 05', 'Zona Demo Central', '900000105', '06:00 a 18:00', 'comidaperucha_central_db', 'CENTRAL', TRUE)
ON CONFLICT (codigo_nodo) DO NOTHING;

-- =====================================================
-- 7. MÉTODOS DE PAGO
-- =====================================================

INSERT INTO metodos_pago (metodo_pago_id, nombre, descripcion, estado)
VALUES
    (1, 'EFECTIVO', 'Pago en efectivo al momento de la atención.', TRUE),
    (2, 'TARJETA', 'Pago con tarjeta de débito o crédito.', TRUE),
    (3, 'YAPE', 'Pago mediante billetera digital Yape.', TRUE),
    (4, 'PLIN', 'Pago mediante billetera digital Plin.', TRUE),
    (5, 'TRANSFERENCIA', 'Pago mediante transferencia bancaria.', TRUE)
ON CONFLICT (nombre) DO NOTHING;

-- =====================================================
-- 8. PROMOCIONES
-- =====================================================

INSERT INTO promociones (
    promocion_id,
    nombre,
    descripcion,
    precio_promocional,
    fecha_inicio,
    fecha_fin,
    imagen_url,
    estado
)
VALUES
    (1, 'Combo Criollo', 'Pan con chicharrón, café pasado y camote frito.', 18.90, DATE '2026-01-01', DATE '2026-12-31', NULL, TRUE),
    (2, 'Especial Criollo de la Casa', 'Sánguche especial de asado, papas y gaseosa.', 21.90, DATE '2026-01-01', DATE '2026-12-31', NULL, TRUE),
    (3, 'Promo Universitario', 'Hamburguesa criolla, papas personales y bebida.', 12.90, DATE '2026-01-01', DATE '2026-12-31', NULL, TRUE),
    (4, 'Combo Full Ají', 'Pan con pollo deshilachado y cremas de la casa.', 15.90, DATE '2026-01-01', DATE '2026-12-31', NULL, TRUE),
    (5, 'Promo Familiar', 'Cuatro sánguches, papas familiares y gaseosa 1.5L.', 54.90, DATE '2026-01-01', DATE '2026-12-31', NULL, TRUE),
    (6, 'Martes 2x1', 'Dos hamburguesas criollas por el precio de una.', 7.90, DATE '2026-01-01', DATE '2026-12-31', NULL, TRUE),
    (7, 'Donde Comen 2 Comen 3', 'Combo para compartir con hamburguesa, papas y gaseosa.', 19.90, DATE '2026-01-01', DATE '2026-12-31', NULL, TRUE)
ON CONFLICT (promocion_id) DO NOTHING;

-- =====================================================
-- 9. RELACIÓN PROMOCIÓN - PRODUCTO
-- =====================================================

INSERT INTO promocion_producto (promocion_producto_id, promocion_id, producto_id, cantidad)
VALUES
    (1, 1, 1, 1),
    (2, 1, 8, 1),
    (3, 1, 12, 1),

    (4, 2, 3, 1),
    (5, 2, 13, 1),
    (6, 2, 10, 1),

    (7, 3, 6, 1),
    (8, 3, 13, 1),
    (9, 3, 10, 1),

    (10, 4, 5, 1),

    (11, 5, 1, 2),
    (12, 5, 2, 2),
    (13, 5, 14, 1),
    (14, 5, 10, 1),

    (15, 6, 6, 2),

    (16, 7, 6, 1),
    (17, 7, 13, 1),
    (18, 7, 10, 1)
ON CONFLICT (promocion_id, producto_id) DO NOTHING;

-- =====================================================
-- 10. ACTUALIZACIÓN DE SECUENCIAS
-- =====================================================

SELECT setval('roles_rol_id_seq', COALESCE((SELECT MAX(rol_id) FROM roles), 1), TRUE);
SELECT setval('usuarios_usuario_id_seq', COALESCE((SELECT MAX(usuario_id) FROM usuarios), 1), TRUE);
SELECT setval('clientes_cliente_id_seq', COALESCE((SELECT MAX(cliente_id) FROM clientes), 1), TRUE);
SELECT setval('categorias_categoria_id_seq', COALESCE((SELECT MAX(categoria_id) FROM categorias), 1), TRUE);
SELECT setval('productos_producto_id_seq', COALESCE((SELECT MAX(producto_id) FROM productos), 1), TRUE);
SELECT setval('locales_local_id_seq', COALESCE((SELECT MAX(local_id) FROM locales), 1), TRUE);
SELECT setval('metodos_pago_metodo_pago_id_seq', COALESCE((SELECT MAX(metodo_pago_id) FROM metodos_pago), 1), TRUE);
SELECT setval('promociones_promocion_id_seq', COALESCE((SELECT MAX(promocion_id) FROM promociones), 1), TRUE);
SELECT setval('promocion_producto_promocion_producto_id_seq', COALESCE((SELECT MAX(promocion_producto_id) FROM promocion_producto), 1), TRUE);

COMMIT;

-- =====================================================
-- 11. CONSULTAS DE VERIFICACIÓN
-- =====================================================

SELECT 'roles' AS tabla, COUNT(*) AS total FROM roles
UNION ALL
SELECT 'usuarios', COUNT(*) FROM usuarios
UNION ALL
SELECT 'clientes', COUNT(*) FROM clientes
UNION ALL
SELECT 'categorias', COUNT(*) FROM categorias
UNION ALL
SELECT 'productos', COUNT(*) FROM productos
UNION ALL
SELECT 'locales', COUNT(*) FROM locales
UNION ALL
SELECT 'metodos_pago', COUNT(*) FROM metodos_pago
UNION ALL
SELECT 'promociones', COUNT(*) FROM promociones
UNION ALL
SELECT 'promocion_producto', COUNT(*) FROM promocion_producto;

-- =====================================================
-- FIN DEL SCRIPT 06_seed_central.sql
--
-- Después de ejecutar:
-- 1. Verificar conteo de datos maestros.
-- 2. Continuar con 07_seed_nodos.sql.
-- =====================================================
