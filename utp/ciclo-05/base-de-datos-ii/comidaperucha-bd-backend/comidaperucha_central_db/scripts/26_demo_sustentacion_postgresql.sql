-- =====================================================
-- QUERY 26 - DEMO DE SUSTENTACION POSTGRESQL
-- Proyecto: ComidaPerucha - Base de Datos II
-- Motor: PostgreSQL
-- Ejecutar en: comidaperucha_central_db
-- Comando:
-- psql -U postgres -h localhost -p 5432 -d comidaperucha_central_db -f "comidaperucha_central_db/scripts/26_demo_sustentacion_postgresql.sql"
-- =====================================================

\echo NULL
\echo '====================================================='
\echo '1. BASE CENTRAL Y BASES NODO'
\echo '====================================================='

SELECT datname AS base_datos
FROM pg_database
WHERE datname LIKE 'comidaperucha%'
ORDER BY datname;

\echo NULL
\echo '====================================================='
\echo '2. TABLAS MAESTRAS EN LA BASE CENTRAL'
\echo '====================================================='

SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
  AND table_type = 'BASE TABLE'
ORDER BY table_name;

\echo NULL
\echo '====================================================='
\echo '3. VOLUMEN DE DATOS MAESTROS'
\echo '====================================================='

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
SELECT 'promocion_producto', COUNT(*) FROM promocion_producto
ORDER BY tabla;

\echo NULL
\echo '====================================================='
\echo '4. CATALOGO RELACIONAL PRODUCTO - CATEGORIA'
\echo '====================================================='

SELECT
    p.producto_id,
    p.nombre AS producto,
    c.nombre AS categoria,
    p.precio,
    p.estado
FROM productos p
INNER JOIN categorias c ON c.categoria_id = p.categoria_id
ORDER BY p.producto_id
LIMIT 12;

\echo NULL
\echo '====================================================='
\echo '5. LOCALES Y BASES NODO ASOCIADAS'
\echo '====================================================='

SELECT
    local_id,
    nombre,
    distrito,
    nombre_base_datos,
    estado
FROM locales
ORDER BY local_id;

\echo NULL
\echo '====================================================='
\echo '6. INDICES EN LA BASE CENTRAL'
\echo '====================================================='

SELECT
    tablename,
    indexname
FROM pg_indexes
WHERE schemaname = 'public'
  AND tablename IN (
      'usuarios',
      'clientes',
      'productos',
      'locales',
      'promociones',
      'promocion_producto',
      'metodos_pago'
  )
ORDER BY tablename, indexname;

\echo NULL
\echo '====================================================='
\echo '7. USUARIOS DE SEGURIDAD'
\echo '====================================================='

SELECT
    rolname,
    rolcanlogin,
    rolsuper,
    rolcreatedb,
    rolcreaterole
FROM pg_roles
WHERE rolname IN ('postgres', 'comidaperucha_fdw_user', 'comidaperucha_app_user')
ORDER BY rolname;

\echo NULL
\echo '====================================================='
\echo '8. SERVIDORES FDW CONFIGURADOS'
\echo '====================================================='

SELECT
    srvname AS servidor_fdw,
    srvtype,
    srvversion
FROM pg_foreign_server
ORDER BY srvname;

\echo NULL
\echo '====================================================='
\echo '9. VISTAS DISTRIBUIDAS GLOBALES'
\echo '====================================================='

SELECT table_name
FROM information_schema.views
WHERE table_schema = 'public'
  AND table_name LIKE 'vw_dist_%'
ORDER BY table_name;

\echo NULL
\echo '====================================================='
\echo '10. RESUMEN DISTRIBUIDO GLOBAL'
\echo '====================================================='

SELECT
    (SELECT COUNT(DISTINCT nodo) FROM vw_dist_stock_global) AS nodos_consolidados,
    (SELECT COUNT(*) FROM vw_dist_stock_global) AS registros_stock_global,
    (SELECT SUM(cantidad_pedidos) FROM vw_dist_ventas_diarias_global) AS pedidos_globales,
    (SELECT ROUND(SUM(total_ventas), 2) FROM vw_dist_ventas_diarias_global) AS ventas_globales,
    (SELECT ROUND(AVG(ticket_promedio), 2) FROM vw_dist_ticket_promedio_global) AS ticket_promedio_general;

\echo NULL
\echo '====================================================='
\echo '11. VENTAS DIARIAS DISTRIBUIDAS'
\echo '====================================================='

SELECT
    nodo,
    local,
    fecha_venta,
    cantidad_pedidos,
    total_ventas,
    ticket_promedio
FROM vw_dist_ventas_diarias_global
ORDER BY fecha_venta, local_id
LIMIT 16;

\echo NULL
\echo '====================================================='
\echo '12. STOCK GLOBAL POR NODO'
\echo '====================================================='

SELECT
    nodo,
    local,
    producto,
    categoria,
    stock_actual,
    estado_stock
FROM vw_dist_stock_global
ORDER BY nodo, producto
LIMIT 16;

\echo NULL
\echo '====================================================='
\echo '13. PRODUCTOS MAS VENDIDOS'
\echo '====================================================='

SELECT
    producto_id,
    producto,
    SUM(cantidad_vendida) AS cantidad_total_vendida,
    ROUND(SUM(total_generado), 2) AS total_recaudado
FROM vw_dist_productos_mas_vendidos_global
GROUP BY
    producto_id,
    producto
ORDER BY
    SUM(cantidad_vendida) DESC,
    SUM(total_generado) DESC
LIMIT 10;

\echo NULL
\echo '====================================================='
\echo '14. VISTAS JSON PARA MONGODB'
\echo '====================================================='

SELECT table_name
FROM information_schema.views
WHERE table_schema = 'public'
  AND table_name LIKE 'vw_mongo_%'
ORDER BY table_name;

\echo NULL
\echo '====================================================='
\echo '15. DOCUMENTO JSON DE PRODUCTO PARA MONGODB'
\echo '====================================================='

SELECT jsonb_pretty(documento) AS documento_producto
FROM vw_mongo_productos_catalogo
LIMIT 1;

\echo NULL
\echo '====================================================='
\echo '16. DOCUMENTO JSON DE INVENTARIO DISTRIBUIDO'
\echo '====================================================='

SELECT jsonb_pretty(documento) AS documento_inventario
FROM vw_mongo_inventario_distribuido
LIMIT 1;

\echo NULL
\echo '====================================================='
\echo '17. FUENTE PARA BIG DATA CON SPARK'
\echo '====================================================='

SELECT
    COUNT(*) AS registros_ventas_diarias,
    SUM(cantidad_pedidos) AS pedidos_globales,
    ROUND(SUM(total_ventas), 2) AS ventas_globales
FROM vw_dist_ventas_diarias_global;
