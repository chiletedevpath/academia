-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 10_security_fdw_user.sql
-- DESCRIPCIÓN:
-- Crea un usuario dedicado para consultas distribuidas FDW.
-- MOTOR: PostgreSQL
-- BASE DE EJECUCIÓN: postgres
-- =====================================================

-- IMPORTANTE:
-- Este script debe ejecutarse desde una conexión administrativa,
-- por ejemplo desde la base postgres.
--
-- No subir contraseñas reales al repositorio.
-- Si se necesita cambiar la contraseña, hacerlo solo en entorno local.
-- =====================================================

-- =====================================================
-- 1. CREAR USUARIO DEDICADO PARA FDW
-- =====================================================

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_roles
        WHERE rolname = 'comidaperucha_fdw_user'
    ) THEN
        CREATE ROLE comidaperucha_fdw_user
        WITH
            LOGIN
            NOSUPERUSER
            NOCREATEDB
            NOCREATEROLE
            NOINHERIT
            PASSWORD 'REEMPLAZAR_SOLO_EN_LOCAL';
    END IF;
END $$;

-- =====================================================
-- 2. PERMITIR CONEXIÓN A LAS BASES NODO
-- =====================================================

GRANT CONNECT ON DATABASE comidaperucha_nodo_aula_central_db TO comidaperucha_fdw_user;
GRANT CONNECT ON DATABASE comidaperucha_nodo_cocina_norte_db TO comidaperucha_fdw_user;
GRANT CONNECT ON DATABASE comidaperucha_nodo_cocina_sur_db TO comidaperucha_fdw_user;
GRANT CONNECT ON DATABASE comidaperucha_nodo_cocina_este_db TO comidaperucha_fdw_user;

-- =====================================================
-- FIN DEL SCRIPT 10_security_fdw_user.sql
--
-- Después de ejecutar:
-- 1. Conectarse a cada nodo.
-- 2. Ejecutar 11_grants_fdw_nodos.sql en cada base nodo.
-- =====================================================
