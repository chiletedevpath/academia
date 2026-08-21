-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 18_mongodb_export_preparation.sql
-- DESCRIPCIÓN:
-- Prepara vistas JSON desde PostgreSQL para una futura
-- migración o demostración en MongoDB.
-- MOTOR: PostgreSQL
-- BASE DE DATOS: comidaperucha_central_db
-- =====================================================

-- IMPORTANTE:
-- Este script debe ejecutarse conectado a:
-- comidaperucha_central_db
--
-- Requiere que ya existan:
-- - tablas maestras en la central
-- - vistas distribuidas FDW
-- - vistas globales consolidadas
--
-- Este script NO crea MongoDB.
-- Este script prepara documentos JSON compatibles con una futura migración NoSQL.
-- =====================================================

BEGIN;

-- =====================================================
-- 1. VISTA JSON: CATÁLOGO DE PRODUCTOS
-- Colección futura sugerida en MongoDB:
-- productos_catalogo
-- =====================================================

CREATE OR REPLACE VIEW vw_mongo_productos_catalogo AS
SELECT
    jsonb_build_object(
        'producto_id', p.producto_id,
        'nombre', p.nombre,
        'descripcion', p.descripcion,
        'precio', p.precio,
        'destacado', p.destacado,
        'estado', p.estado,
        'imagen_url', p.imagen_url,
        'categoria', jsonb_build_object(
            'categoria_id', c.categoria_id,
            'nombre', c.nombre,
            'descripcion', c.descripcion
        )
    ) AS documento
FROM productos p
INNER JOIN categorias c
    ON p.categoria_id = c.categoria_id
ORDER BY p.producto_id;

-- =====================================================
-- 2. VISTA JSON: INVENTARIO DISTRIBUIDO
-- Colección futura sugerida en MongoDB:
-- inventario_distribuido
-- =====================================================

CREATE OR REPLACE VIEW vw_mongo_inventario_distribuido AS
SELECT
    jsonb_build_object(
        'nodo', s.nodo,
        'local', jsonb_build_object(
            'local_id', s.local_id,
            'nombre', s.local
        ),
        'producto', jsonb_build_object(
            'producto_id', s.producto_id,
            'nombre', s.producto,
            'categoria', s.categoria
        ),
        'stock', jsonb_build_object(
            'stock_actual', s.stock_actual,
            'stock_minimo', s.stock_minimo,
            'estado_stock', s.estado_stock,
            'fecha_actualizacion', s.fecha_actualizacion
        )
    ) AS documento
FROM vw_dist_stock_global s
ORDER BY
    s.local,
    s.producto;

-- =====================================================
-- 3. VISTA JSON: VENTAS POR LOCAL
-- Colección futura sugerida en MongoDB:
-- ventas_por_local
-- =====================================================

CREATE OR REPLACE VIEW vw_mongo_ventas_por_local AS
SELECT
    jsonb_build_object(
        'nodo', v.nodo,
        'local', jsonb_build_object(
            'local_id', v.local_id,
            'nombre', v.local
        ),
        'resumen_ventas', jsonb_build_object(
            'total_pedidos', SUM(v.cantidad_pedidos),
            'total_ventas', SUM(v.total_ventas),
            'ticket_promedio_diario', ROUND(AVG(v.ticket_promedio), 2)
        ),
        'ventas_diarias', jsonb_agg(
            jsonb_build_object(
                'fecha_venta', v.fecha_venta,
                'cantidad_pedidos', v.cantidad_pedidos,
                'total_ventas', v.total_ventas,
                'ticket_promedio', v.ticket_promedio
            )
            ORDER BY v.fecha_venta
        )
    ) AS documento
FROM vw_dist_ventas_diarias_global v
GROUP BY
    v.nodo,
    v.local_id,
    v.local
ORDER BY v.local;

-- =====================================================
-- 4. VISTA JSON: PRODUCTOS MÁS VENDIDOS
-- Colección futura sugerida en MongoDB:
-- productos_mas_vendidos
-- =====================================================

CREATE OR REPLACE VIEW vw_mongo_productos_mas_vendidos AS
SELECT
    jsonb_build_object(
        'producto', jsonb_build_object(
            'producto_id', producto_id,
            'nombre', producto,
            'categoria', categoria
        ),
        'metricas_globales', jsonb_build_object(
            'cantidad_total_vendida', SUM(cantidad_vendida),
            'total_global_generado', SUM(total_generado)
        ),
        'detalle_por_local', jsonb_agg(
            jsonb_build_object(
                'nodo', nodo,
                'local', local,
                'local_id', local_id,
                'cantidad_vendida', cantidad_vendida,
                'total_generado', total_generado
            )
            ORDER BY local
        )
    ) AS documento
FROM vw_dist_productos_mas_vendidos_global
GROUP BY
    producto_id,
    producto,
    categoria
ORDER BY
    SUM(cantidad_vendida) DESC,
    SUM(total_generado) DESC;

-- =====================================================
-- 5. VISTA JSON: RESUMEN DE PAGOS
-- Colección futura sugerida en MongoDB:
-- resumen_pagos
-- =====================================================

CREATE OR REPLACE VIEW vw_mongo_resumen_pagos AS
SELECT
    jsonb_build_object(
        'metodo_pago', metodo_pago,
        'estado_pago', estado_pago,
        'metricas_globales', jsonb_build_object(
            'cantidad_pagos_global', SUM(cantidad_pagos),
            'monto_total_global', SUM(monto_total)
        ),
        'detalle_por_local', jsonb_agg(
            jsonb_build_object(
                'nodo', nodo,
                'local', local,
                'local_id', local_id,
                'cantidad_pagos', cantidad_pagos,
                'monto_total', monto_total
            )
            ORDER BY local
        )
    ) AS documento
FROM vw_dist_resumen_pagos_global
GROUP BY
    metodo_pago,
    estado_pago
ORDER BY
    estado_pago,
    SUM(monto_total) DESC;

-- =====================================================
-- 6. VISTA JSON: RESUMEN EJECUTIVO DISTRIBUIDO
-- Colección futura sugerida en MongoDB:
-- resumen_ejecutivo_distribuido
-- =====================================================

CREATE OR REPLACE VIEW vw_mongo_resumen_ejecutivo_distribuido AS
SELECT
    jsonb_build_object(
        'arquitectura', jsonb_build_object(
            'motor_origen', 'PostgreSQL',
            'modelo_origen', 'Relacional distribuido académico',
            'motor_destino_preparado', 'MongoDB',
            'modelo_destino', 'Documental NoSQL',
            'nodos_consolidados', (
                SELECT COUNT(DISTINCT nodo)
                FROM vw_dist_stock_global
            )
        ),
        'metricas_globales', jsonb_build_object(
            'registros_stock_global', (
                SELECT COUNT(*)
                FROM vw_dist_stock_global
            ),
            'pedidos_validos_globales', (
                SELECT COALESCE(SUM(cantidad_pedidos), 0)
                FROM vw_dist_ventas_diarias_global
            ),
            'ventas_globales', (
                SELECT COALESCE(SUM(total_ventas), 0)
                FROM vw_dist_ventas_diarias_global
            ),
            'ticket_promedio_general', (
                SELECT ROUND(AVG(ticket_promedio), 2)
                FROM vw_dist_ticket_promedio_global
            )
        ),
        'nodos', (
            SELECT jsonb_agg(
                jsonb_build_object(
                    'nodo', x.nodo,
                    'local', x.local,
                    'productos_en_stock', x.productos_en_stock
                )
                ORDER BY x.local
            )
            FROM (
                SELECT
                    nodo,
                    local,
                    COUNT(*) AS productos_en_stock
                FROM vw_dist_stock_global
                GROUP BY nodo, local
            ) x
        )
    ) AS documento;

COMMIT;

-- =====================================================
-- 7. CONSULTAS DE VERIFICACIÓN
-- =====================================================

SELECT
    table_name
FROM information_schema.views
WHERE table_schema = 'public'
  AND table_name LIKE 'vw_mongo_%'
ORDER BY table_name;

-- =====================================================
-- FIN DEL SCRIPT 18_mongodb_export_preparation.sql
--
-- Después de ejecutar:
-- 1. Verificar que se crearon las vistas vw_mongo_%.
-- 2. Probar SELECT documento sobre cada vista.
-- 3. Continuar con 19_mongodb_export_tests.sql.
-- =====================================================
