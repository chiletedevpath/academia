-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 08_views_kpi_nodos.sql
-- DESCRIPCIÓN:
-- Crea vistas KPI operativas dentro de cada base nodo/local.
-- MOTOR: PostgreSQL
-- BASES DE DATOS:
--   comidaperucha_nodo_aula_central_db
--   comidaperucha_nodo_cocina_norte_db
--   comidaperucha_nodo_cocina_sur_db
--   comidaperucha_nodo_cocina_este_db
-- =====================================================

-- IMPORTANTE:
-- Este script debe ejecutarse en cada base de datos nodo/local.
-- No debe ejecutarse en comidaperucha_central_db.
--
-- Las vistas usan IDs lógicos hacia la central:
-- cliente_id, producto_id, local_id, metodo_pago_id.
-- =====================================================

BEGIN;

-- =====================================================
-- 1. VISTA: ventas diarias por nodo
-- Propósito:
-- Resume ventas por fecha y local.
-- =====================================================

CREATE OR REPLACE VIEW vw_ventas_diarias_nodo AS
SELECT
    p.local_id,
    DATE(p.fecha_pedido) AS fecha_venta,
    COUNT(p.pedido_id) AS cantidad_pedidos,
    SUM(p.total) AS total_ventas,
    ROUND(AVG(p.total), 2) AS ticket_promedio
FROM pedidos p
WHERE p.estado IN ('PAGADO', 'ENTREGADO')
GROUP BY
    p.local_id,
    DATE(p.fecha_pedido);

-- =====================================================
-- 2. VISTA: pedidos por estado
-- Propósito:
-- Muestra cantidad de pedidos agrupados por estado.
-- =====================================================

CREATE OR REPLACE VIEW vw_pedidos_por_estado_nodo AS
SELECT
    local_id,
    estado,
    COUNT(*) AS cantidad_pedidos
FROM pedidos
GROUP BY
    local_id,
    estado;

-- =====================================================
-- 3. VISTA: productos más vendidos por nodo
-- Propósito:
-- Resume ventas por producto_id.
-- producto_id será cruzado luego con productos en la central.
-- =====================================================

CREATE OR REPLACE VIEW vw_productos_mas_vendidos_nodo AS
SELECT
    p.local_id,
    pd.producto_id,
    SUM(pd.cantidad) AS cantidad_vendida,
    SUM(pd.subtotal) AS total_generado
FROM pedido_detalle pd
INNER JOIN pedidos p
    ON pd.pedido_id = p.pedido_id
WHERE p.estado IN ('PAGADO', 'ENTREGADO', 'CONFIRMADO')
GROUP BY
    p.local_id,
    pd.producto_id;

-- =====================================================
-- 4. VISTA: resumen de pagos por nodo
-- Propósito:
-- Resume pagos por método y estado.
-- metodo_pago_id será cruzado luego con metodos_pago en la central.
-- =====================================================

CREATE OR REPLACE VIEW vw_resumen_pagos_nodo AS
SELECT
    p.local_id,
    pg.metodo_pago_id,
    pg.estado_pago,
    COUNT(pg.pago_id) AS cantidad_pagos,
    SUM(pg.monto) AS monto_total
FROM pagos pg
INNER JOIN pedidos p
    ON pg.pedido_id = p.pedido_id
GROUP BY
    p.local_id,
    pg.metodo_pago_id,
    pg.estado_pago;

-- =====================================================
-- 5. VISTA: stock por producto
-- Propósito:
-- Muestra el stock actual y mínimo por producto dentro del nodo.
-- producto_id será cruzado luego con productos en la central.
-- =====================================================

CREATE OR REPLACE VIEW vw_stock_por_producto_nodo AS
SELECT
    local_id,
    producto_id,
    stock_actual,
    stock_minimo,
    CASE
        WHEN stock_actual <= stock_minimo THEN 'BAJO STOCK'
        ELSE 'STOCK DISPONIBLE'
    END AS estado_stock,
    fecha_actualizacion
FROM inventario;

-- =====================================================
-- 6. VISTA: movimientos de inventario
-- Propósito:
-- Resume movimientos de inventario por local, producto y tipo.
-- =====================================================

CREATE OR REPLACE VIEW vw_movimientos_inventario_nodo AS
SELECT
    local_id,
    producto_id,
    tipo_movimiento,
    COUNT(movimiento_id) AS cantidad_movimientos,
    SUM(cantidad) AS total_unidades_movidas,
    MIN(fecha_movimiento) AS primera_fecha,
    MAX(fecha_movimiento) AS ultima_fecha
FROM movimientos_inventario
GROUP BY
    local_id,
    producto_id,
    tipo_movimiento;

-- =====================================================
-- 7. VISTA: ticket promedio por nodo
-- Propósito:
-- Calcula ticket promedio considerando pedidos pagados o entregados.
-- =====================================================

CREATE OR REPLACE VIEW vw_ticket_promedio_nodo AS
SELECT
    local_id,
    COUNT(pedido_id) AS cantidad_pedidos_validos,
    SUM(total) AS total_vendido,
    ROUND(AVG(total), 2) AS ticket_promedio
FROM pedidos
WHERE estado IN ('PAGADO', 'ENTREGADO')
GROUP BY local_id;

-- =====================================================
-- 8. VISTA: trazabilidad básica de pedidos
-- Propósito:
-- Permite revisar pedido, detalle, pago y movimiento asociado.
-- =====================================================

CREATE OR REPLACE VIEW vw_trazabilidad_pedido_nodo AS
SELECT
    p.pedido_id,
    p.cliente_id,
    p.local_id,
    p.usuario_id,
    p.fecha_pedido,
    p.estado AS estado_pedido,
    p.total AS total_pedido,
    pd.producto_id,
    pd.cantidad AS cantidad_producto,
    pd.precio_unitario,
    pd.subtotal AS subtotal_detalle,
    pg.pago_id,
    pg.metodo_pago_id,
    pg.estado_pago,
    pg.monto AS monto_pago,
    mi.movimiento_id,
    mi.tipo_movimiento,
    mi.cantidad AS cantidad_movimiento,
    mi.motivo
FROM pedidos p
LEFT JOIN pedido_detalle pd
    ON p.pedido_id = pd.pedido_id
LEFT JOIN pagos pg
    ON p.pedido_id = pg.pedido_id
LEFT JOIN movimientos_inventario mi
    ON p.pedido_id = mi.pedido_id
    AND pd.producto_id = mi.producto_id;

COMMIT;

-- =====================================================
-- 9. CONSULTAS DE VERIFICACIÓN
-- =====================================================

SELECT table_name
FROM information_schema.views
WHERE table_schema = 'public'
ORDER BY table_name;

-- =====================================================
-- FIN DEL SCRIPT 08_views_kpi_nodos.sql
--
-- Después de ejecutar:
-- 1. Verificar que las vistas fueron creadas en cada nodo.
-- 2. Probar SELECT sobre cada vista.
-- 3. Continuar con 09_queries_tests_nodos.sql.
-- =====================================================
