-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 02_schema_central.sql
-- DESCRIPCIÓN:
-- Crea las tablas maestras de la base central.
-- MOTOR: PostgreSQL
-- BASE DE DATOS: comidaperucha_central_db
-- =====================================================

-- IMPORTANTE:
-- Este script debe ejecutarse conectado a la base de datos comidaperucha_central_db.
-- La base central almacena datos maestros y catálogos generales.
-- Las tablas operativas de pedidos, pagos e inventario se crearán en las bases nodo/local.

BEGIN;

-- =====================================================
-- 1. TABLA: roles
-- Propósito:
-- Define los perfiles de acceso del sistema.
-- Ejemplos: ADMIN, OPERADOR, ANALISTA.
-- =====================================================

CREATE TABLE IF NOT EXISTS roles (
    rol_id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    descripcion VARCHAR(150),
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- 2. TABLA: usuarios
-- Propósito:
-- Registra usuarios internos del sistema.
-- Cada usuario pertenece a un rol.
-- =====================================================

CREATE TABLE IF NOT EXISTS usuarios (
    usuario_id BIGSERIAL PRIMARY KEY,
    rol_id BIGINT NOT NULL,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_usuarios_roles
        FOREIGN KEY (rol_id)
        REFERENCES roles (rol_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- =====================================================
-- 3. TABLA: clientes
-- Propósito:
-- Registra clientes que realizan solicitudes de pedido.
-- Se mantiene en la central para conservar una vista general
-- de clientes entre todos los nodos/locales.
-- =====================================================

CREATE TABLE IF NOT EXISTS clientes (
    cliente_id BIGSERIAL PRIMARY KEY,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100),
    documento VARCHAR(20) UNIQUE,
    telefono VARCHAR(20) NOT NULL,
    correo VARCHAR(120),
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- 4. TABLA: categorias
-- Propósito:
-- Clasifica productos de la carta.
-- Ejemplos: Sánguches, Bebidas, Combos.
-- =====================================================

CREATE TABLE IF NOT EXISTS categorias (
    categoria_id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL UNIQUE,
    descripcion VARCHAR(200),
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- 5. TABLA: productos
-- Propósito:
-- Registra productos disponibles en la carta.
-- Los productos son datos maestros compartidos por los nodos.
-- =====================================================

CREATE TABLE IF NOT EXISTS productos (
    producto_id BIGSERIAL PRIMARY KEY,
    categoria_id BIGINT NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    descripcion TEXT NOT NULL,
    precio NUMERIC(10,2) NOT NULL,
    imagen_url VARCHAR(255),
    destacado BOOLEAN NOT NULL DEFAULT FALSE,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_productos_categorias
        FOREIGN KEY (categoria_id)
        REFERENCES categorias (categoria_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT chk_productos_precio
        CHECK (precio > 0),

    CONSTRAINT uq_productos_categoria_nombre
        UNIQUE (categoria_id, nombre)
);

-- =====================================================
-- 6. TABLA: locales
-- Propósito:
-- Registra locales como nodos operativos.
-- Cada local representa una base nodo/local dentro del proyecto.
-- =====================================================

CREATE TABLE IF NOT EXISTS locales (
    local_id BIGSERIAL PRIMARY KEY,
    codigo_nodo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    distrito VARCHAR(80) NOT NULL,
    telefono VARCHAR(20),
    horario_atencion VARCHAR(120),
    nombre_base_datos VARCHAR(80) NOT NULL UNIQUE,
    tipo_nodo VARCHAR(30) NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_locales_tipo_nodo
        CHECK (tipo_nodo IN ('LOCAL', 'CENTRAL', 'DELIVERY'))
);

-- =====================================================
-- 7. TABLA: promociones
-- Propósito:
-- Registra promociones comerciales.
-- Las promociones se administran desde la central.
-- =====================================================

CREATE TABLE IF NOT EXISTS promociones (
    promocion_id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    descripcion TEXT NOT NULL,
    precio_promocional NUMERIC(10,2) NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    imagen_url VARCHAR(255),
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_promociones_precio
        CHECK (precio_promocional > 0),

    CONSTRAINT chk_promociones_fechas
        CHECK (fecha_fin >= fecha_inicio)
);

-- =====================================================
-- 8. TABLA: promocion_producto
-- Propósito:
-- Relaciona promociones con productos.
-- Resuelve la relación N:M entre promociones y productos.
-- =====================================================

CREATE TABLE IF NOT EXISTS promocion_producto (
    promocion_producto_id BIGSERIAL PRIMARY KEY,
    promocion_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INTEGER NOT NULL,

    CONSTRAINT fk_promocion_producto_promociones
        FOREIGN KEY (promocion_id)
        REFERENCES promociones (promocion_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_promocion_producto_productos
        FOREIGN KEY (producto_id)
        REFERENCES productos (producto_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT uq_promocion_producto
        UNIQUE (promocion_id, producto_id),

    CONSTRAINT chk_promocion_producto_cantidad
        CHECK (cantidad > 0)
);

-- =====================================================
-- 9. TABLA: metodos_pago
-- Propósito:
-- Catálogo de medios de pago disponibles.
-- Los nodos usarán estos métodos como referencia lógica.
-- =====================================================

CREATE TABLE IF NOT EXISTS metodos_pago (
    metodo_pago_id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    descripcion VARCHAR(150),
    estado BOOLEAN NOT NULL DEFAULT TRUE
);

COMMIT;

-- =====================================================
-- FIN DEL SCRIPT 02_schema_central.sql
--
-- Después de ejecutar:
-- 1. Verificar que existan las 9 tablas maestras en la central.
-- 2. Continuar con 03_indexes_central.sql.
-- =====================================================
