-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 12_distributed_fdw_central.sql
-- DESCRIPCIÓN:
-- Conecta la base central con las bases nodo/local
-- mediante postgres_fdw y crea vistas globales consolidadas.
-- MOTOR: PostgreSQL
-- BASE DE DATOS: comidaperucha_central_db
-- =====================================================

-- IMPORTANTE:
-- Este script debe ejecutarse conectado a la base:
-- comidaperucha_central_db
--
-- No ejecutar en postgres.
-- No ejecutar en las bases nodo.
--
-- Para ejecución local, crear una copia:
-- 12_distributed_fdw_central.local.sql
--
-- En la copia local reemplazar:
-- REEMPLAZAR_SOLO_EN_LOCAL
-- por la contraseña real de comidaperucha_fdw_user.
-- =====================================================

BEGIN;

-- =====================================================
-- 1. ACTIVAR EXTENSIÓN postgres_fdw
-- =====================================================

CREATE EXTENSION IF NOT EXISTS postgres_fdw;

-- =====================================================
-- 2. LIMPIAR CONFIGURACIÓN FDW PREVIA
-- No borra datos reales de los nodos.
-- Solo elimina referencias externas en la central.
-- =====================================================

DROP SCHEMA IF EXISTS fdw_aula_central CASCADE;
DROP SCHEMA IF EXISTS fdw_cocina_norte CASCADE;
DROP SCHEMA IF EXISTS fdw_cocina_sur CASCADE;
DROP SCHEMA IF EXISTS fdw_cocina_este CASCADE;

DROP SERVER IF EXISTS srv_aula_central CASCADE;
DROP SERVER IF EXISTS srv_cocina_norte CASCADE;
DROP SERVER IF EXISTS srv_cocina_sur CASCADE;
DROP SERVER IF EXISTS srv_cocina_este CASCADE;

-- =====================================================
-- 3. CREAR ESQUEMAS FDW EN LA CENTRAL
-- =====================================================

CREATE SCHEMA fdw_aula_central;
CREATE SCHEMA fdw_cocina_norte;
CREATE SCHEMA fdw_cocina_sur;
CREATE SCHEMA fdw_cocina_este;

-- =====================================================
-- 4. CREAR SERVIDORES FDW HACIA CADA NODO
-- =====================================================

CREATE SERVER srv_aula_central
FOREIGN DATA WRAPPER postgres_fdw
OPTIONS (
    host 'localhost',
    port '5432',
    dbname 'comidaperucha_nodo_aula_central_db'
);

CREATE SERVER srv_cocina_norte
FOREIGN DATA WRAPPER postgres_fdw
OPTIONS (
    host 'localhost',
    port '5432',
    dbname 'comidaperucha_nodo_cocina_norte_db'
);

CREATE SERVER srv_cocina_sur
FOREIGN DATA WRAPPER postgres_fdw
OPTIONS (
    host 'localhost',
    port '5432',
    dbname 'comidaperucha_nodo_cocina_sur_db'
);

CREATE SERVER srv_cocina_este
FOREIGN DATA WRAPPER postgres_fdw
OPTIONS (
    host 'localhost',
    port '5432',
    dbname 'comidaperucha_nodo_cocina_este_db'
);

-- =====================================================
-- 5. CREAR USER MAPPING CON USUARIO DEDICADO
-- Reemplazar password solo en archivo .local.sql
-- =====================================================

CREATE USER MAPPING FOR CURRENT_USER
SERVER srv_aula_central
OPTIONS (
    user 'comidaperucha_fdw_user',
    password 'REEMPLAZAR_SOLO_EN_LOCAL'
);

CREATE USER MAPPING FOR CURRENT_USER
SERVER srv_cocina_norte
OPTIONS (
    user 'comidaperucha_fdw_user',
    password 'REEMPLAZAR_SOLO_EN_LOCAL'
);

CREATE USER MAPPING FOR CURRENT_USER
SERVER srv_cocina_sur
OPTIONS (
    user 'comidaperucha_fdw_user',
    password 'REEMPLAZAR_SOLO_EN_LOCAL'
);

CREATE USER MAPPING FOR CURRENT_USER
SERVER srv_cocina_este
OPTIONS (
    user 'comidaperucha_fdw_user',
    password 'REEMPLAZAR_SOLO_EN_LOCAL'
);

-- =====================================================
-- 6. IMPORTAR VISTAS KPI DESDE CADA NODO
-- =====================================================

IMPORT FOREIGN SCHEMA public
LIMIT TO (
    vw_ventas_diarias_nodo,
    vw_pedidos_por_estado_nodo,
    vw_productos_mas_vendidos_nodo,
    vw_resumen_pagos_nodo,
    vw_stock_por_producto_nodo,
    vw_movimientos_inventario_nodo,
    vw_ticket_promedio_nodo,
    vw_trazabilidad_pedido_nodo
)
FROM SERVER srv_aula_central
INTO fdw_aula_central;

IMPORT FOREIGN SCHEMA public
LIMIT TO (
    vw_ventas_diarias_nodo,
    vw_pedidos_por_estado_nodo,
    vw_productos_mas_vendidos_nodo,
    vw_resumen_pagos_nodo,
    vw_stock_por_producto_nodo,
    vw_movimientos_inventario_nodo,
    vw_ticket_promedio_nodo,
    vw_trazabilidad_pedido_nodo
)
FROM SERVER srv_cocina_norte
INTO fdw_cocina_norte;

IMPORT FOREIGN SCHEMA public
LIMIT TO (
    vw_ventas_diarias_nodo,
    vw_pedidos_por_estado_nodo,
    vw_productos_mas_vendidos_nodo,
    vw_resumen_pagos_nodo,
    vw_stock_por_producto_nodo,
    vw_movimientos_inventario_nodo,
    vw_ticket_promedio_nodo,
    vw_trazabilidad_pedido_nodo
)
FROM SERVER srv_cocina_sur
INTO fdw_cocina_sur;

IMPORT FOREIGN SCHEMA public
LIMIT TO (
    vw_ventas_diarias_nodo,
    vw_pedidos_por_estado_nodo,
    vw_productos_mas_vendidos_nodo,
    vw_resumen_pagos_nodo,
    vw_stock_por_producto_nodo,
    vw_movimientos_inventario_nodo,
    vw_ticket_promedio_nodo,
    vw_trazabilidad_pedido_nodo
)
FROM SERVER srv_cocina_este
INTO fdw_cocina_este;

-- =====================================================
-- 7. VISTA GLOBAL: VENTAS DIARIAS
-- =====================================================

CREATE OR REPLACE VIEW vw_dist_ventas_diarias_global AS
SELECT
    'AULA_CENTRAL' AS nodo,
    l.nombre AS local,
    v.local_id,
    v.fecha_venta,
    v.cantidad_pedidos,
    v.total_ventas,
    v.ticket_promedio
FROM fdw_aula_central.vw_ventas_diarias_nodo v
INNER JOIN locales l ON v.local_id = l.local_id

UNION ALL

SELECT
    'COCINA_NORTE' AS nodo,
    l.nombre AS local,
    v.local_id,
    v.fecha_venta,
    v.cantidad_pedidos,
    v.total_ventas,
    v.ticket_promedio
FROM fdw_cocina_norte.vw_ventas_diarias_nodo v
INNER JOIN locales l ON v.local_id = l.local_id

UNION ALL

SELECT
    'COCINA_SUR' AS nodo,
    l.nombre AS local,
    v.local_id,
    v.fecha_venta,
    v.cantidad_pedidos,
    v.total_ventas,
    v.ticket_promedio
FROM fdw_cocina_sur.vw_ventas_diarias_nodo v
INNER JOIN locales l ON v.local_id = l.local_id

UNION ALL

SELECT
    'COCINA_ESTE' AS nodo,
    l.nombre AS local,
    v.local_id,
    v.fecha_venta,
    v.cantidad_pedidos,
    v.total_ventas,
    v.ticket_promedio
FROM fdw_cocina_este.vw_ventas_diarias_nodo v
INNER JOIN locales l ON v.local_id = l.local_id;

-- =====================================================
-- 8. VISTA GLOBAL: PEDIDOS POR ESTADO
-- =====================================================

CREATE OR REPLACE VIEW vw_dist_pedidos_por_estado_global AS
SELECT 'AULA_CENTRAL' AS nodo, l.nombre AS local, v.local_id, v.estado, v.cantidad_pedidos
FROM fdw_aula_central.vw_pedidos_por_estado_nodo v
INNER JOIN locales l ON v.local_id = l.local_id

UNION ALL

SELECT 'COCINA_NORTE' AS nodo, l.nombre AS local, v.local_id, v.estado, v.cantidad_pedidos
FROM fdw_cocina_norte.vw_pedidos_por_estado_nodo v
INNER JOIN locales l ON v.local_id = l.local_id

UNION ALL

SELECT 'COCINA_SUR' AS nodo, l.nombre AS local, v.local_id, v.estado, v.cantidad_pedidos
FROM fdw_cocina_sur.vw_pedidos_por_estado_nodo v
INNER JOIN locales l ON v.local_id = l.local_id

UNION ALL

SELECT 'COCINA_ESTE' AS nodo, l.nombre AS local, v.local_id, v.estado, v.cantidad_pedidos
FROM fdw_cocina_este.vw_pedidos_por_estado_nodo v
INNER JOIN locales l ON v.local_id = l.local_id;

-- =====================================================
-- 9. VISTA GLOBAL: PRODUCTOS MÁS VENDIDOS
-- =====================================================

CREATE OR REPLACE VIEW vw_dist_productos_mas_vendidos_global AS
SELECT
    datos.nodo,
    l.nombre AS local,
    datos.local_id,
    pr.producto_id,
    pr.nombre AS producto,
    c.nombre AS categoria,
    datos.cantidad_vendida,
    datos.total_generado
FROM (
    SELECT 'AULA_CENTRAL' AS nodo, * FROM fdw_aula_central.vw_productos_mas_vendidos_nodo
    UNION ALL
    SELECT 'COCINA_NORTE' AS nodo, * FROM fdw_cocina_norte.vw_productos_mas_vendidos_nodo
    UNION ALL
    SELECT 'COCINA_SUR' AS nodo, * FROM fdw_cocina_sur.vw_productos_mas_vendidos_nodo
    UNION ALL
    SELECT 'COCINA_ESTE' AS nodo, * FROM fdw_cocina_este.vw_productos_mas_vendidos_nodo
) datos
INNER JOIN locales l ON datos.local_id = l.local_id
INNER JOIN productos pr ON datos.producto_id = pr.producto_id
INNER JOIN categorias c ON pr.categoria_id = c.categoria_id;

-- =====================================================
-- 10. VISTA GLOBAL: STOCK POR PRODUCTO Y LOCAL
-- =====================================================

CREATE OR REPLACE VIEW vw_dist_stock_global AS
SELECT
    datos.nodo,
    l.nombre AS local,
    datos.local_id,
    pr.producto_id,
    pr.nombre AS producto,
    c.nombre AS categoria,
    datos.stock_actual,
    datos.stock_minimo,
    datos.estado_stock,
    datos.fecha_actualizacion
FROM (
    SELECT 'AULA_CENTRAL' AS nodo, * FROM fdw_aula_central.vw_stock_por_producto_nodo
    UNION ALL
    SELECT 'COCINA_NORTE' AS nodo, * FROM fdw_cocina_norte.vw_stock_por_producto_nodo
    UNION ALL
    SELECT 'COCINA_SUR' AS nodo, * FROM fdw_cocina_sur.vw_stock_por_producto_nodo
    UNION ALL
    SELECT 'COCINA_ESTE' AS nodo, * FROM fdw_cocina_este.vw_stock_por_producto_nodo
) datos
INNER JOIN locales l ON datos.local_id = l.local_id
INNER JOIN productos pr ON datos.producto_id = pr.producto_id
INNER JOIN categorias c ON pr.categoria_id = c.categoria_id;

-- =====================================================
-- 11. VISTA GLOBAL: RESUMEN DE PAGOS
-- =====================================================

CREATE OR REPLACE VIEW vw_dist_resumen_pagos_global AS
SELECT
    datos.nodo,
    l.nombre AS local,
    datos.local_id,
    mp.nombre AS metodo_pago,
    datos.estado_pago,
    datos.cantidad_pagos,
    datos.monto_total
FROM (
    SELECT 'AULA_CENTRAL' AS nodo, * FROM fdw_aula_central.vw_resumen_pagos_nodo
    UNION ALL
    SELECT 'COCINA_NORTE' AS nodo, * FROM fdw_cocina_norte.vw_resumen_pagos_nodo
    UNION ALL
    SELECT 'COCINA_SUR' AS nodo, * FROM fdw_cocina_sur.vw_resumen_pagos_nodo
    UNION ALL
    SELECT 'COCINA_ESTE' AS nodo, * FROM fdw_cocina_este.vw_resumen_pagos_nodo
) datos
INNER JOIN locales l ON datos.local_id = l.local_id
INNER JOIN metodos_pago mp ON datos.metodo_pago_id = mp.metodo_pago_id;

-- =====================================================
-- 12. VISTA GLOBAL: TICKET PROMEDIO POR LOCAL
-- =====================================================

CREATE OR REPLACE VIEW vw_dist_ticket_promedio_global AS
SELECT
    datos.nodo,
    l.nombre AS local,
    datos.local_id,
    datos.cantidad_pedidos_validos,
    datos.total_vendido,
    datos.ticket_promedio
FROM (
    SELECT 'AULA_CENTRAL' AS nodo, * FROM fdw_aula_central.vw_ticket_promedio_nodo
    UNION ALL
    SELECT 'COCINA_NORTE' AS nodo, * FROM fdw_cocina_norte.vw_ticket_promedio_nodo
    UNION ALL
    SELECT 'COCINA_SUR' AS nodo, * FROM fdw_cocina_sur.vw_ticket_promedio_nodo
    UNION ALL
    SELECT 'COCINA_ESTE' AS nodo, * FROM fdw_cocina_este.vw_ticket_promedio_nodo
) datos
INNER JOIN locales l ON datos.local_id = l.local_id;

COMMIT;

-- =====================================================
-- 13. CONSULTAS DE VERIFICACIÓN
-- =====================================================

SELECT table_name
FROM information_schema.views
WHERE table_schema = 'public'
  AND table_name LIKE 'vw_dist_%'
ORDER BY table_name;

-- =====================================================
-- FIN DEL SCRIPT 12_distributed_fdw_central.sql
--
-- Después de ejecutar:
-- 1. Verificar que se crearon las vistas globales.
-- 2. Probar SELECT sobre cada vista distribuida.
-- =====================================================
