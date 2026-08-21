-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 01_create_database.sql
-- DESCRIPCIÓN:
-- Crea la base central y las bases nodo/local del proyecto.
-- MOTOR: PostgreSQL
-- BASE DE EJECUCIÓN: postgres
-- =====================================================

-- IMPORTANTE:
-- Este script debe ejecutarse desde una conexión administrativa,
-- por ejemplo desde la base postgres en pgAdmin o DBeaver.
--
-- No debe ejecutarse desde ninguna de las bases que se crearán.
-- =====================================================

-- =====================================================
-- 1. CREACIÓN DE BASE CENTRAL
-- =====================================================

CREATE DATABASE comidaperucha_central_db
    WITH
    OWNER = postgres
    ENCODING = 'UTF8'
    TEMPLATE = template0
    CONNECTION LIMIT = -1;

-- =====================================================
-- 2. CREACIÓN DE BASES NODO / LOCAL
-- =====================================================

CREATE DATABASE comidaperucha_nodo_aula_central_db
    WITH
    OWNER = postgres
    ENCODING = 'UTF8'
    TEMPLATE = template0
    CONNECTION LIMIT = -1;

CREATE DATABASE comidaperucha_nodo_cocina_norte_db
    WITH
    OWNER = postgres
    ENCODING = 'UTF8'
    TEMPLATE = template0
    CONNECTION LIMIT = -1;

CREATE DATABASE comidaperucha_nodo_cocina_sur_db
    WITH
    OWNER = postgres
    ENCODING = 'UTF8'
    TEMPLATE = template0
    CONNECTION LIMIT = -1;

CREATE DATABASE comidaperucha_nodo_cocina_este_db
    WITH
    OWNER = postgres
    ENCODING = 'UTF8'
    TEMPLATE = template0
    CONNECTION LIMIT = -1;

-- =====================================================
-- FIN DEL SCRIPT 01_create_database.sql
--
-- Después de ejecutar:
-- 1. Refrescar la lista de bases de datos en pgAdmin.
-- 2. Verificar que existan las cinco bases:
--    - comidaperucha_central_db
--    - comidaperucha_nodo_aula_central_db
--    - comidaperucha_nodo_cocina_norte_db
--    - comidaperucha_nodo_cocina_sur_db
--    - comidaperucha_nodo_cocina_este_db
-- 3. Conectarse a comidaperucha_central_db.
-- 4. Ejecutar 02_schema_central.sql.
-- =====================================================
