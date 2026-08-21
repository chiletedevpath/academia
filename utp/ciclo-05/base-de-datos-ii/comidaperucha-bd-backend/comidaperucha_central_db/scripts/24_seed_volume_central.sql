-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 24_seed_volume_central.sql
-- DESCRIPCION:
-- Amplia datos maestros para pruebas de mayor volumen.
-- MOTOR: PostgreSQL
-- BASE DE DATOS: comidaperucha_central_db
-- =====================================================

-- IMPORTANTE:
-- Este script es opcional y debe ejecutarse despues de
-- 06_seed_central.sql.
--
-- Objetivo academico:
-- Pasar de un dataset base a un dataset ampliado para probar
-- consultas, vistas distribuidas, exportacion NoSQL y Spark.
-- =====================================================

BEGIN;

-- =====================================================
-- 1. CLIENTES DE VOLUMEN
-- Lleva el total esperado de clientes de 30 a 120.
-- =====================================================

INSERT INTO clientes (
    cliente_id,
    nombres,
    apellidos,
    documento,
    telefono,
    correo,
    estado
)
SELECT
    gs AS cliente_id,
    'Cliente Volumen ' || gs AS nombres,
    'Prueba ' || gs AS apellidos,
    (70000000 + gs)::TEXT AS documento,
    '987' || LPAD(gs::TEXT, 6, '0') AS telefono,
    'cliente.volumen.' || gs || '@comidaperucha.test' AS correo,
    TRUE AS estado
FROM generate_series(31, 120) AS gs
ON CONFLICT DO NOTHING;

-- =====================================================
-- 2. PRODUCTOS DE VOLUMEN
-- Lleva el total esperado de productos de 20 a 120.
-- Las categorias se distribuyen de forma ciclica entre 1 y 6.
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
SELECT
    gs AS producto_id,
    ((gs - 1) % 6) + 1 AS categoria_id,
    'Producto Volumen ' || LPAD(gs::TEXT, 3, '0') AS nombre,
    'Producto sintetico para pruebas de volumen academicas.' AS descripcion,
    ROUND((8 + (gs % 35) + ((gs % 9) * 0.10))::NUMERIC, 2) AS precio,
    NULL AS imagen_url,
    (gs % 10 = 0) AS destacado,
    TRUE AS estado
FROM generate_series(21, 120) AS gs
ON CONFLICT DO NOTHING;

-- =====================================================
-- 3. ACTUALIZACION DE SECUENCIAS
-- =====================================================

SELECT setval('clientes_cliente_id_seq', COALESCE((SELECT MAX(cliente_id) FROM clientes), 1), TRUE);
SELECT setval('productos_producto_id_seq', COALESCE((SELECT MAX(producto_id) FROM productos), 1), TRUE);

COMMIT;

-- =====================================================
-- 4. CONSULTAS DE VERIFICACION
-- =====================================================

SELECT 'clientes' AS tabla, COUNT(*) AS total FROM clientes
UNION ALL
SELECT 'productos', COUNT(*) FROM productos;

-- =====================================================
-- FIN DEL SCRIPT 24_seed_volume_central.sql
--
-- Resultado esperado despues de ejecutar:
-- clientes  = 120
-- productos = 120
--
-- Luego ejecutar 25_seed_volume_nodos.sql en cada base nodo/local.
-- =====================================================
