-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 11_grants_fdw_nodos.sql
-- DESCRIPCIÓN:
-- Otorga permisos mínimos de lectura al usuario FDW
-- dentro de cada base nodo/local.
-- MOTOR: PostgreSQL
-- BASES DE EJECUCIÓN:
--   comidaperucha_nodo_aula_central_db
--   comidaperucha_nodo_cocina_norte_db
--   comidaperucha_nodo_cocina_sur_db
--   comidaperucha_nodo_cocina_este_db
-- =====================================================

-- IMPORTANTE:
-- Ejecutar este script en cada base nodo/local.
-- No ejecutarlo en postgres.
-- No ejecutarlo en comidaperucha_central_db.

-- =====================================================
-- 1. PERMISO DE USO SOBRE EL ESQUEMA PUBLIC
-- =====================================================

GRANT USAGE ON SCHEMA public TO comidaperucha_fdw_user;

-- =====================================================
-- 2. PERMISOS SELECT SOBRE TABLAS OPERATIVAS
-- =====================================================

GRANT SELECT ON TABLE inventario TO comidaperucha_fdw_user;
GRANT SELECT ON TABLE pedidos TO comidaperucha_fdw_user;
GRANT SELECT ON TABLE pedido_detalle TO comidaperucha_fdw_user;
GRANT SELECT ON TABLE pagos TO comidaperucha_fdw_user;
GRANT SELECT ON TABLE movimientos_inventario TO comidaperucha_fdw_user;

-- =====================================================
-- 3. PERMISOS SELECT SOBRE VISTAS KPI DEL NODO
-- =====================================================

GRANT SELECT ON TABLE vw_ventas_diarias_nodo TO comidaperucha_fdw_user;
GRANT SELECT ON TABLE vw_pedidos_por_estado_nodo TO comidaperucha_fdw_user;
GRANT SELECT ON TABLE vw_productos_mas_vendidos_nodo TO comidaperucha_fdw_user;
GRANT SELECT ON TABLE vw_resumen_pagos_nodo TO comidaperucha_fdw_user;
GRANT SELECT ON TABLE vw_stock_por_producto_nodo TO comidaperucha_fdw_user;
GRANT SELECT ON TABLE vw_movimientos_inventario_nodo TO comidaperucha_fdw_user;
GRANT SELECT ON TABLE vw_ticket_promedio_nodo TO comidaperucha_fdw_user;
GRANT SELECT ON TABLE vw_trazabilidad_pedido_nodo TO comidaperucha_fdw_user;

-- =====================================================
-- 4. VERIFICACIÓN DE PERMISOS OTORGADOS
-- =====================================================

SELECT
    grantee,
    table_schema,
    table_name,
    privilege_type
FROM information_schema.role_table_grants
WHERE grantee = 'comidaperucha_fdw_user'
  AND table_schema = 'public'
ORDER BY table_name, privilege_type;

-- =====================================================
-- FIN DEL SCRIPT 11_grants_fdw_nodos.sql
--
-- Resultado esperado:
-- El usuario comidaperucha_fdw_user debe aparecer con privilegio SELECT
-- sobre tablas operativas y vistas KPI del nodo.
-- =====================================================
