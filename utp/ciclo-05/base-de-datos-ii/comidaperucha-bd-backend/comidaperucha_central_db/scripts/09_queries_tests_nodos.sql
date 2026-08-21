-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 09_queries_tests_nodos.sql
-- DESCRIPCIÓN:
-- Ejecuta consultas de prueba sobre cada base nodo/local.
-- MOTOR: PostgreSQL
-- BASES DE DATOS:
--   comidaperucha_nodo_aula_central_db
--   comidaperucha_nodo_cocina_norte_db
--   comidaperucha_nodo_cocina_sur_db
--   comidaperucha_nodo_cocina_este_db
-- =====================================================

-- IMPORTANTE:
-- Este script debe ejecutarse en cada base nodo/local.
-- No debe ejecutarse en comidaperucha_central_db.

-- =====================================================
-- 1. IDENTIFICAR BASE ACTUAL
-- =====================================================

SELECT current_database() AS base_actual;

-- =====================================================
-- 2. VALIDAR CONTEO DE TABLAS OPERATIVAS
-- =====================================================

SELECT 'inventario' AS tabla, COUNT(*) AS total FROM inventario
UNION ALL
SELECT 'pedidos', COUNT(*) FROM pedidos
UNION ALL
SELECT 'pedido_detalle', COUNT(*) FROM pedido_detalle
UNION ALL
SELECT 'pagos', COUNT(*) FROM pagos
UNION ALL
SELECT 'movimientos_inventario', COUNT(*) FROM movimientos_inventario;

-- =====================================================
-- 3. CONSULTAR INVENTARIO DEL NODO
-- =====================================================

SELECT
    local_id,
    producto_id,
    stock_actual,
    stock_minimo,
    CASE
        WHEN stock_actual <= stock_minimo THEN 'BAJO STOCK'
        ELSE 'STOCK DISPONIBLE'
    END AS estado_stock
FROM inventario
ORDER BY producto_id;

-- =====================================================
-- 4. CONSULTAR PEDIDOS DEL NODO
-- =====================================================

SELECT
    pedido_id,
    cliente_id,
    local_id,
    usuario_id,
    fecha_pedido,
    estado,
    subtotal,
    descuento,
    total
FROM pedidos
ORDER BY pedido_id;

-- =====================================================
-- 5. CONSULTAR DETALLE DE PEDIDOS
-- =====================================================

SELECT
    pd.pedido_detalle_id,
    pd.pedido_id,
    p.local_id,
    pd.producto_id,
    pd.cantidad,
    pd.precio_unitario,
    pd.subtotal
FROM pedido_detalle pd
INNER JOIN pedidos p
    ON pd.pedido_id = p.pedido_id
ORDER BY pd.pedido_id, pd.pedido_detalle_id;

-- =====================================================
-- 6. CONSULTAR PAGOS DEL NODO
-- =====================================================

SELECT
    pg.pago_id,
    pg.pedido_id,
    p.local_id,
    pg.metodo_pago_id,
    pg.monto,
    pg.estado_pago,
    pg.codigo_operacion,
    pg.fecha_pago
FROM pagos pg
INNER JOIN pedidos p
    ON pg.pedido_id = p.pedido_id
ORDER BY pg.pago_id;

-- =====================================================
-- 7. CONSULTAR MOVIMIENTOS DE INVENTARIO
-- =====================================================

SELECT
    movimiento_id,
    inventario_id,
    producto_id,
    local_id,
    pedido_id,
    tipo_movimiento,
    cantidad,
    motivo,
    fecha_movimiento
FROM movimientos_inventario
ORDER BY movimiento_id;

-- =====================================================
-- 8. VALIDAR VISTA: VENTAS DIARIAS
-- =====================================================

SELECT *
FROM vw_ventas_diarias_nodo
ORDER BY fecha_venta;

-- =====================================================
-- 9. VALIDAR VISTA: PEDIDOS POR ESTADO
-- =====================================================

SELECT *
FROM vw_pedidos_por_estado_nodo
ORDER BY estado;

-- =====================================================
-- 10. VALIDAR VISTA: PRODUCTOS MÁS VENDIDOS
-- =====================================================

SELECT *
FROM vw_productos_mas_vendidos_nodo
ORDER BY cantidad_vendida DESC;

-- =====================================================
-- 11. VALIDAR VISTA: RESUMEN DE PAGOS
-- =====================================================

SELECT *
FROM vw_resumen_pagos_nodo
ORDER BY estado_pago, metodo_pago_id;

-- =====================================================
-- 12. VALIDAR VISTA: STOCK POR PRODUCTO
-- =====================================================

SELECT *
FROM vw_stock_por_producto_nodo
ORDER BY producto_id;

-- =====================================================
-- 13. VALIDAR VISTA: MOVIMIENTOS DE INVENTARIO
-- =====================================================

SELECT *
FROM vw_movimientos_inventario_nodo
ORDER BY producto_id, tipo_movimiento;

-- =====================================================
-- 14. VALIDAR VISTA: TICKET PROMEDIO
-- =====================================================

SELECT *
FROM vw_ticket_promedio_nodo;

-- =====================================================
-- 15. VALIDAR TRAZABILIDAD DE PEDIDO
-- =====================================================

SELECT *
FROM vw_trazabilidad_pedido_nodo
ORDER BY pedido_id, producto_id;

-- =====================================================
-- 16. VALIDAR QUE NO EXISTAN STOCKS NEGATIVOS
-- =====================================================

SELECT
    inventario_id,
    local_id,
    producto_id,
    stock_actual
FROM inventario
WHERE stock_actual < 0;

-- Resultado esperado:
-- No debe devolver registros.

-- =====================================================
-- 17. VALIDAR QUE NO EXISTAN PEDIDOS SIN DETALLE
-- =====================================================

SELECT
    p.pedido_id,
    p.local_id,
    p.estado
FROM pedidos p
LEFT JOIN pedido_detalle pd
    ON p.pedido_id = pd.pedido_id
WHERE pd.pedido_detalle_id IS NULL;

-- Resultado esperado:
-- No debe devolver registros.

-- =====================================================
-- 18. VALIDAR QUE NO EXISTAN PAGOS SIN PEDIDO
-- =====================================================

SELECT
    pg.pago_id,
    pg.pedido_id
FROM pagos pg
LEFT JOIN pedidos p
    ON pg.pedido_id = p.pedido_id
WHERE p.pedido_id IS NULL;

-- Resultado esperado:
-- No debe devolver registros.

-- =====================================================
-- 19. VALIDAR TOTALES DE PEDIDO CONTRA DETALLE
-- =====================================================

SELECT
    p.pedido_id,
    p.total AS total_pedido,
    SUM(pd.subtotal) AS total_detalle,
    p.total - SUM(pd.subtotal) AS diferencia
FROM pedidos p
INNER JOIN pedido_detalle pd
    ON p.pedido_id = pd.pedido_id
GROUP BY
    p.pedido_id,
    p.total
ORDER BY p.pedido_id;

-- Resultado esperado:
-- La diferencia debe ser 0.00 o explicable por descuento.

-- =====================================================
-- FIN DEL SCRIPT 09_queries_tests_nodos.sql
-- =====================================================
