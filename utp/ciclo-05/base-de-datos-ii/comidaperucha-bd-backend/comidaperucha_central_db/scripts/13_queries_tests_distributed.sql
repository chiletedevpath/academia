-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 13_queries_tests_distributed.sql
-- DESCRIPCIÓN:
-- Ejecuta consultas de prueba sobre vistas distribuidas
-- consolidadas desde la base central.
-- MOTOR: PostgreSQL
-- BASE DE DATOS: comidaperucha_central_db
-- =====================================================

-- IMPORTANTE:
-- Este script debe ejecutarse conectado a:
-- comidaperucha_central_db
--
-- Requiere que previamente se haya ejecutado:
-- 12_distributed_fdw_central.sql
-- =====================================================

-- =====================================================
-- 1. IDENTIFICAR BASE ACTUAL
-- =====================================================

SELECT current_database() AS base_actual;

-- =====================================================
-- 2. VERIFICAR VISTAS DISTRIBUIDAS CREADAS
-- =====================================================

SELECT
    table_name
FROM information_schema.views
WHERE table_schema = 'public'
  AND table_name LIKE 'vw_dist_%'
ORDER BY table_name;

-- Resultado esperado:
-- Deben aparecer las vistas distribuidas globales.

-- =====================================================
-- 3. VENTAS DIARIAS CONSOLIDADAS POR NODO
-- =====================================================

SELECT
    nodo,
    local,
    local_id,
    fecha_venta,
    cantidad_pedidos,
    total_ventas,
    ticket_promedio
FROM vw_dist_ventas_diarias_global
ORDER BY
    local,
    fecha_venta;

-- Objetivo:
-- Validar ventas diarias traídas desde todos los nodos.

-- =====================================================
-- 4. TOTAL DE VENTAS POR LOCAL
-- =====================================================

SELECT
    nodo,
    local,
    SUM(cantidad_pedidos) AS total_pedidos,
    SUM(total_ventas) AS total_vendido,
    ROUND(AVG(ticket_promedio), 2) AS promedio_ticket_diario
FROM vw_dist_ventas_diarias_global
GROUP BY
    nodo,
    local
ORDER BY
    total_vendido DESC;

-- Objetivo:
-- Comparar el rendimiento comercial de cada nodo/local.

-- =====================================================
-- 5. PEDIDOS POR ESTADO CONSOLIDADOS
-- =====================================================

SELECT
    nodo,
    local,
    estado,
    SUM(cantidad_pedidos) AS total_pedidos
FROM vw_dist_pedidos_por_estado_global
GROUP BY
    nodo,
    local,
    estado
ORDER BY
    local,
    estado;

-- Objetivo:
-- Validar estados de pedidos por nodo.

-- =====================================================
-- 6. RESUMEN GLOBAL DE PEDIDOS POR ESTADO
-- =====================================================

SELECT
    estado,
    SUM(cantidad_pedidos) AS total_pedidos_global
FROM vw_dist_pedidos_por_estado_global
GROUP BY estado
ORDER BY total_pedidos_global DESC;

-- Objetivo:
-- Consolidar el estado general de pedidos en todos los nodos.

-- =====================================================
-- 7. PRODUCTOS MÁS VENDIDOS POR LOCAL
-- =====================================================

SELECT
    nodo,
    local,
    producto,
    categoria,
    cantidad_vendida,
    total_generado
FROM vw_dist_productos_mas_vendidos_global
ORDER BY
    local,
    cantidad_vendida DESC,
    total_generado DESC;

-- Objetivo:
-- Ver productos más vendidos dentro de cada local.

-- =====================================================
-- 8. PRODUCTOS MÁS VENDIDOS GLOBALMENTE
-- =====================================================

SELECT
    producto,
    categoria,
    SUM(cantidad_vendida) AS cantidad_total_vendida,
    SUM(total_generado) AS total_global_generado
FROM vw_dist_productos_mas_vendidos_global
GROUP BY
    producto,
    categoria
ORDER BY
    cantidad_total_vendida DESC,
    total_global_generado DESC;

-- Objetivo:
-- Identificar productos con mayor demanda global.

-- =====================================================
-- 9. STOCK CONSOLIDADO POR LOCAL Y PRODUCTO
-- =====================================================

SELECT
    nodo,
    local,
    producto,
    categoria,
    stock_actual,
    stock_minimo,
    estado_stock
FROM vw_dist_stock_global
ORDER BY
    local,
    producto;

-- Objetivo:
-- Validar stock distribuido por local.

-- =====================================================
-- 10. PRODUCTOS CON BAJO STOCK
-- =====================================================

SELECT
    nodo,
    local,
    producto,
    categoria,
    stock_actual,
    stock_minimo,
    estado_stock
FROM vw_dist_stock_global
WHERE estado_stock = 'BAJO STOCK'
ORDER BY
    local,
    producto;

-- Resultado esperado actual:
-- Puede no devolver registros si todos los productos tienen stock suficiente.

-- =====================================================
-- 11. STOCK TOTAL GLOBAL POR PRODUCTO
-- =====================================================

SELECT
    producto,
    categoria,
    SUM(stock_actual) AS stock_total_global,
    SUM(stock_minimo) AS stock_minimo_global
FROM vw_dist_stock_global
GROUP BY
    producto,
    categoria
ORDER BY
    producto;

-- Objetivo:
-- Ver disponibilidad global acumulada por producto.

-- =====================================================
-- 12. RESUMEN DE PAGOS POR LOCAL
-- =====================================================

SELECT
    nodo,
    local,
    metodo_pago,
    estado_pago,
    cantidad_pagos,
    monto_total
FROM vw_dist_resumen_pagos_global
ORDER BY
    local,
    estado_pago,
    metodo_pago;

-- Objetivo:
-- Validar pagos consolidados desde los nodos.

-- =====================================================
-- 13. RESUMEN GLOBAL DE PAGOS POR MÉTODO
-- =====================================================

SELECT
    metodo_pago,
    estado_pago,
    SUM(cantidad_pagos) AS cantidad_pagos_global,
    SUM(monto_total) AS monto_total_global
FROM vw_dist_resumen_pagos_global
GROUP BY
    metodo_pago,
    estado_pago
ORDER BY
    estado_pago,
    monto_total_global DESC;

-- Objetivo:
-- Analizar pagos por método y estado en toda la red de locales.

-- =====================================================
-- 14. TICKET PROMEDIO POR LOCAL
-- =====================================================

SELECT
    nodo,
    local,
    cantidad_pedidos_validos,
    total_vendido,
    ticket_promedio
FROM vw_dist_ticket_promedio_global
ORDER BY
    ticket_promedio DESC;

-- Objetivo:
-- Comparar ticket promedio entre nodos/locales.

-- =====================================================
-- 15. VALIDAR CANTIDAD DE NODOS CONSOLIDADOS
-- =====================================================

SELECT
    COUNT(DISTINCT nodo) AS cantidad_nodos_consolidados
FROM vw_dist_stock_global;

-- Resultado esperado:
-- 4 nodos consolidados.

-- =====================================================
-- 16. VALIDAR CANTIDAD DE PRODUCTOS POR NODO
-- =====================================================

SELECT
    nodo,
    local,
    COUNT(*) AS cantidad_productos_stock
FROM vw_dist_stock_global
GROUP BY
    nodo,
    local
ORDER BY
    local;

-- Resultado esperado:
-- 20 productos por cada nodo.

-- =====================================================
-- 17. VALIDAR QUE NO EXISTAN STOCKS NEGATIVOS
-- =====================================================

SELECT
    nodo,
    local,
    producto,
    stock_actual
FROM vw_dist_stock_global
WHERE stock_actual < 0;

-- Resultado esperado:
-- No debe devolver registros.

-- =====================================================
-- 18. VALIDAR QUE TODOS LOS PRODUCTOS TENGAN CATEGORÍA
-- =====================================================

SELECT
    nodo,
    local,
    producto,
    categoria
FROM vw_dist_stock_global
WHERE categoria IS NULL;

-- Resultado esperado:
-- No debe devolver registros.

-- =====================================================
-- 19. VALIDAR VENTAS CONSOLIDADAS POR NODO
-- =====================================================

SELECT
    nodo,
    local,
    COUNT(*) AS filas_ventas_diarias,
    SUM(cantidad_pedidos) AS pedidos_validos,
    SUM(total_ventas) AS ventas_totales
FROM vw_dist_ventas_diarias_global
GROUP BY
    nodo,
    local
ORDER BY
    local;

-- Objetivo:
-- Confirmar que cada nodo aporta datos a la vista global.

-- =====================================================
-- 20. RESUMEN EJECUTIVO DISTRIBUIDO
-- =====================================================

SELECT
    (SELECT COUNT(DISTINCT nodo) FROM vw_dist_stock_global) AS nodos_consolidados,
    (SELECT COUNT(*) FROM vw_dist_stock_global) AS registros_stock_global,
    (SELECT SUM(cantidad_pedidos) FROM vw_dist_ventas_diarias_global) AS pedidos_validos_globales,
    (SELECT SUM(total_ventas) FROM vw_dist_ventas_diarias_global) AS ventas_globales,
    (SELECT ROUND(AVG(ticket_promedio), 2) FROM vw_dist_ticket_promedio_global) AS ticket_promedio_general;

-- Objetivo:
-- Mostrar un resumen general de la red distribuida de locales.

-- =====================================================
-- FIN DEL SCRIPT 13_queries_tests_distributed.sql
-- =====================================================
