-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 19_mongodb_export_tests.sql
-- DESCRIPCIÓN:
-- Prueba las vistas JSON preparadas para una futura
-- migración o demostración en MongoDB.
-- MOTOR: PostgreSQL
-- BASE DE DATOS: comidaperucha_central_db
-- =====================================================

-- IMPORTANTE:
-- Este script debe ejecutarse conectado a:
-- comidaperucha_central_db
--
-- Requiere que previamente se haya ejecutado:
-- 18_mongodb_export_preparation.sql
-- =====================================================

-- =====================================================
-- 1. IDENTIFICAR BASE ACTUAL
-- =====================================================

SELECT current_database() AS base_actual;

-- =====================================================
-- 2. VERIFICAR VISTAS JSON CREADAS
-- =====================================================

SELECT
    table_name
FROM information_schema.views
WHERE table_schema = 'public'
  AND table_name LIKE 'vw_mongo_%'
ORDER BY table_name;

-- Resultado esperado:
-- Deben aparecer las vistas preparadas para MongoDB.

-- =====================================================
-- 3. PROBAR DOCUMENTOS JSON: CATÁLOGO DE PRODUCTOS
-- =====================================================

SELECT
    documento
FROM vw_mongo_productos_catalogo
LIMIT 5;

-- Objetivo:
-- Validar que cada producto se represente como documento JSON
-- con su categoría embebida.

-- =====================================================
-- 4. PROBAR DOCUMENTOS JSON: INVENTARIO DISTRIBUIDO
-- =====================================================

SELECT
    documento
FROM vw_mongo_inventario_distribuido
LIMIT 5;

-- Objetivo:
-- Validar documentos JSON de stock por nodo/local y producto.

-- =====================================================
-- 5. PROBAR DOCUMENTOS JSON: VENTAS POR LOCAL
-- =====================================================

SELECT
    documento
FROM vw_mongo_ventas_por_local
ORDER BY documento ->> 'nodo';

-- Objetivo:
-- Validar documentos JSON agregados por local,
-- incluyendo resumen de ventas y ventas diarias.

-- =====================================================
-- 6. PROBAR DOCUMENTOS JSON: PRODUCTOS MÁS VENDIDOS
-- =====================================================

SELECT
    documento
FROM vw_mongo_productos_mas_vendidos
LIMIT 10;

-- Objetivo:
-- Validar productos con métricas globales y detalle por local.

-- =====================================================
-- 7. PROBAR DOCUMENTOS JSON: RESUMEN DE PAGOS
-- =====================================================

SELECT
    documento
FROM vw_mongo_resumen_pagos
ORDER BY documento ->> 'estado_pago';

-- Objetivo:
-- Validar pagos agrupados por método y estado.

-- =====================================================
-- 8. PROBAR DOCUMENTO JSON: RESUMEN EJECUTIVO DISTRIBUIDO
-- =====================================================

SELECT
    documento
FROM vw_mongo_resumen_ejecutivo_distribuido;

-- Objetivo:
-- Validar documento ejecutivo con arquitectura, métricas globales
-- y nodos consolidados.

-- =====================================================
-- 9. VALIDAR CANTIDAD DE DOCUMENTOS POR VISTA
-- =====================================================

SELECT 'vw_mongo_productos_catalogo' AS vista, COUNT(*) AS documentos
FROM vw_mongo_productos_catalogo

UNION ALL

SELECT 'vw_mongo_inventario_distribuido', COUNT(*)
FROM vw_mongo_inventario_distribuido

UNION ALL

SELECT 'vw_mongo_ventas_por_local', COUNT(*)
FROM vw_mongo_ventas_por_local

UNION ALL

SELECT 'vw_mongo_productos_mas_vendidos', COUNT(*)
FROM vw_mongo_productos_mas_vendidos

UNION ALL

SELECT 'vw_mongo_resumen_pagos', COUNT(*)
FROM vw_mongo_resumen_pagos

UNION ALL

SELECT 'vw_mongo_resumen_ejecutivo_distribuido', COUNT(*)
FROM vw_mongo_resumen_ejecutivo_distribuido;

-- Resultado esperado inicial aproximado:
-- productos_catalogo                 20 documentos
-- inventario_distribuido             80 documentos
-- ventas_por_local                    4 documentos
-- productos_mas_vendidos              variable según ventas
-- resumen_pagos                       variable según pagos
-- resumen_ejecutivo_distribuido        1 documento

-- =====================================================
-- 10. VALIDAR QUE LOS DOCUMENTOS JSON NO SEAN NULOS
-- =====================================================

SELECT 'vw_mongo_productos_catalogo' AS vista, COUNT(*) AS documentos_nulos
FROM vw_mongo_productos_catalogo
WHERE documento IS NULL

UNION ALL

SELECT 'vw_mongo_inventario_distribuido', COUNT(*)
FROM vw_mongo_inventario_distribuido
WHERE documento IS NULL

UNION ALL

SELECT 'vw_mongo_ventas_por_local', COUNT(*)
FROM vw_mongo_ventas_por_local
WHERE documento IS NULL

UNION ALL

SELECT 'vw_mongo_productos_mas_vendidos', COUNT(*)
FROM vw_mongo_productos_mas_vendidos
WHERE documento IS NULL

UNION ALL

SELECT 'vw_mongo_resumen_pagos', COUNT(*)
FROM vw_mongo_resumen_pagos
WHERE documento IS NULL

UNION ALL

SELECT 'vw_mongo_resumen_ejecutivo_distribuido', COUNT(*)
FROM vw_mongo_resumen_ejecutivo_distribuido
WHERE documento IS NULL;

-- Resultado esperado:
-- 0 documentos nulos en todas las vistas.

-- =====================================================
-- 11. EXPORTACIÓN MANUAL COMO JSON TEXTO
-- =====================================================

SELECT
    documento::TEXT AS json_exportable
FROM vw_mongo_resumen_ejecutivo_distribuido;

-- Objetivo:
-- Obtener una salida JSON en texto que puede copiarse,
-- guardarse o exportarse para pruebas iniciales en MongoDB.

-- =====================================================
-- 12. EXPORTAR INVENTARIO DISTRIBUIDO COMO JSON TEXTO
-- =====================================================

SELECT
    documento::TEXT AS json_exportable
FROM vw_mongo_inventario_distribuido
LIMIT 10;

-- Objetivo:
-- Validar documentos exportables de inventario distribuido.

-- =====================================================
-- FIN DEL SCRIPT 19_mongodb_export_tests.sql
-- =====================================================
