-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 23_security_app_user.sql
-- DESCRIPCION:
-- Crea un usuario dedicado para la API Spring Boot.
-- MOTOR: PostgreSQL
-- BASE DE EJECUCION: comidaperucha_central_db
-- =====================================================

-- IMPORTANTE:
-- Este script formaliza el principio de minimo privilegio para el backend.
-- La aplicacion no debe conectarse con el superusuario postgres.
--
-- Ejecucion:
-- Ejecutar conectado a comidaperucha_central_db con un usuario administrador
-- capaz de crear roles y otorgar permisos.
--
-- No subir contrasenas reales al repositorio.
-- Para ejecucion local, crear una copia:
-- 23_security_app_user.local.sql
-- y reemplazar REEMPLAZAR_SOLO_EN_LOCAL por la contrasena real.
-- =====================================================

-- =====================================================
-- 1. CREAR USUARIO DEDICADO PARA EL BACKEND
-- Ejecutar conectado a: comidaperucha_central_db
-- =====================================================

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_roles
        WHERE rolname = 'comidaperucha_app_user'
    ) THEN
        CREATE ROLE comidaperucha_app_user
        WITH
            LOGIN
            NOSUPERUSER
            NOCREATEDB
            NOCREATEROLE
            NOINHERIT
            PASSWORD 'REEMPLAZAR_SOLO_EN_LOCAL';
    END IF;
END $$;

GRANT CONNECT ON DATABASE comidaperucha_central_db TO comidaperucha_app_user;

-- =====================================================
-- 2. OTORGAR PERMISOS DE LECTURA A LA API
-- Ejecutar conectado a: comidaperucha_central_db
-- =====================================================

GRANT USAGE ON SCHEMA public TO comidaperucha_app_user;

GRANT SELECT ON TABLE
    categorias,
    productos,
    locales,
    metodos_pago,
    promociones,
    promocion_producto,
    clientes,
    roles,
    usuarios
TO comidaperucha_app_user;

GRANT SELECT ON TABLE
    vw_dist_ventas_diarias_global,
    vw_dist_pedidos_por_estado_global,
    vw_dist_productos_mas_vendidos_global,
    vw_dist_stock_global,
    vw_dist_resumen_pagos_global,
    vw_dist_ticket_promedio_global
TO comidaperucha_app_user;

GRANT SELECT ON TABLE
    vw_mongo_productos_catalogo,
    vw_mongo_inventario_distribuido,
    vw_mongo_ventas_por_local,
    vw_mongo_productos_mas_vendidos,
    vw_mongo_resumen_pagos,
    vw_mongo_resumen_ejecutivo_distribuido
TO comidaperucha_app_user;

-- =====================================================
-- 3. VALIDACION DEL USUARIO DE APLICACION
-- =====================================================

SELECT
    rolname,
    rolcanlogin,
    rolsuper,
    rolcreatedb,
    rolcreaterole
FROM pg_roles
WHERE rolname = 'comidaperucha_app_user';

SELECT
    grantee,
    table_schema,
    table_name,
    privilege_type
FROM information_schema.role_table_grants
WHERE grantee = 'comidaperucha_app_user'
  AND table_schema = 'public'
ORDER BY table_name, privilege_type;

-- =====================================================
-- FIN DEL SCRIPT 23_security_app_user.sql
--
-- Despues de ejecutar:
-- 1. Configurar el backend con DB_USERNAME=comidaperucha_app_user.
-- 2. Configurar DB_PASSWORD solo en entorno local.
-- 3. Verificar GET /api/health, /api/productos y /api/reportes/*.
-- =====================================================
