-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 16_refresh_distributed_views_test.sql
-- DESCRIPCIÓN:
-- Valida que la base central pueda visualizar los nuevos
-- pedidos registrados en los nodos mediante funciones.
-- MOTOR: PostgreSQL
-- BASE DE DATOS: comidaperucha_central_db
-- =====================================================

-- IMPORTANTE:
-- Este script debe ejecutarse conectado a la base:
-- comidaperucha_central_db
--
-- Requiere que ya se haya ejecutado:
-- 15_queries_tests_functions_nodos.sql
-- en cada nodo/local.
-- =====================================================

-- =====================================================
-- 1. IDENTIFICAR BASE ACTUAL
-- =====================================================

SELECT current_database() AS base_actual;

-- =====================================================
-- 2. VERIFICAR VENTAS DISTRIBUIDAS ACTUALIZADAS
-- =====================================================

SELECT
    nodo,
    local,
    fecha_venta,
    cantidad_pedidos,
    total_ventas,
    ticket_promedio
FROM vw_dist_ventas_diarias_global
ORDER BY
    local,
    fecha_venta;

-- =====================================================
-- 3. RESUMEN GLOBAL ACTUALIZADO
-- =====================================================

SELECT
    (SELECT COUNT(DISTINCT nodo) FROM vw_dist_stock_global) AS nodos_consolidados,
    (SELECT COUNT(*) FROM vw_dist_stock_global) AS registros_stock_global,
    (SELECT SUM(cantidad_pedidos) FROM vw_dist_ventas_diarias_global) AS pedidos_validos_globales,
    (SELECT SUM(total_ventas) FROM vw_dist_ventas_diarias_global) AS ventas_globales,
    (SELECT ROUND(AVG(ticket_promedio), 2) FROM vw_dist_ticket_promedio_global) AS ticket_promedio_general;

-- =====================================================
-- 4. PRODUCTOS MÁS VENDIDOS ACTUALIZADOS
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

-- =====================================================
-- 5. STOCK ACTUAL DEL PRODUCTO DE PRUEBA
-- Producto usado en las funciones: producto_id = 1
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
WHERE producto_id = 1
ORDER BY local;

-- =====================================================
-- 6. VALIDAR NODOS CONSOLIDADOS
-- =====================================================

SELECT
    nodo,
    local,
    COUNT(*) AS productos_en_stock
FROM vw_dist_stock_global
GROUP BY
    nodo,
    local
ORDER BY local;

-- =====================================================
-- FIN DEL SCRIPT 16_refresh_distributed_views_test.sql
-- =====================================================
