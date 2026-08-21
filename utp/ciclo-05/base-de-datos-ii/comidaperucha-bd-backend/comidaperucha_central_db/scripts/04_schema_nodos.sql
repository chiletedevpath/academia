-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 04_schema_nodos.sql
-- DESCRIPCIÓN:
-- Crea las tablas operativas en cada base de datos nodo/local.
-- MOTOR: PostgreSQL
-- BASES DE DATOS:
--   comidaperucha_nodo_aula_central_db
--   comidaperucha_nodo_cocina_norte_db
--   comidaperucha_nodo_cocina_sur_db
--   comidaperucha_nodo_cocina_este_db
-- =====================================================

-- IMPORTANTE:
-- Este script debe ejecutarse en cada base de datos nodo/local.
-- No debe ejecutarse en comidaperucha_central_db.
--
-- Las tablas maestras viven en la base central:
-- roles, usuarios, clientes, categorias, productos, locales,
-- promociones, promocion_producto y metodos_pago.
--
-- En los nodos se guardan operaciones locales:
-- inventario, pedidos, pedido_detalle, pagos y movimientos_inventario.
--
-- PostgreSQL no permite claves foráneas directas entre bases de datos.
-- Por ello, los campos cliente_id, producto_id, local_id, usuario_id
-- y metodo_pago_id se manejarán como referencias lógicas hacia la central.
-- =====================================================

BEGIN;

-- =====================================================
-- 1. TABLA: inventario
-- Propósito:
-- Controla el stock de productos dentro del nodo/local.
-- producto_id y local_id son referencias lógicas hacia la central.
-- =====================================================

CREATE TABLE IF NOT EXISTS inventario (
    inventario_id BIGSERIAL PRIMARY KEY,
    local_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    stock_actual INTEGER NOT NULL DEFAULT 0,
    stock_minimo INTEGER NOT NULL DEFAULT 0,
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_inventario_local_producto
        UNIQUE (local_id, producto_id),

    CONSTRAINT chk_inventario_stock_actual
        CHECK (stock_actual >= 0),

    CONSTRAINT chk_inventario_stock_minimo
        CHECK (stock_minimo >= 0)
);

-- =====================================================
-- 2. TABLA: pedidos
-- Propósito:
-- Registra la cabecera de pedidos atendidos por el nodo/local.
-- cliente_id, local_id y usuario_id son referencias lógicas hacia la central.
-- =====================================================

CREATE TABLE IF NOT EXISTS pedidos (
    pedido_id BIGSERIAL PRIMARY KEY,
    cliente_id BIGINT NOT NULL,
    local_id BIGINT NOT NULL,
    usuario_id BIGINT,
    fecha_pedido TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE',
    subtotal NUMERIC(10,2) NOT NULL DEFAULT 0,
    descuento NUMERIC(10,2) NOT NULL DEFAULT 0,
    total NUMERIC(10,2) NOT NULL DEFAULT 0,
    observacion TEXT,

    CONSTRAINT chk_pedidos_estado
        CHECK (estado IN ('PENDIENTE', 'CONFIRMADO', 'PAGADO', 'CANCELADO', 'ENTREGADO')),

    CONSTRAINT chk_pedidos_subtotal
        CHECK (subtotal >= 0),

    CONSTRAINT chk_pedidos_descuento
        CHECK (descuento >= 0),

    CONSTRAINT chk_pedidos_total
        CHECK (total >= 0),

    CONSTRAINT chk_pedidos_total_logico
        CHECK (subtotal >= descuento)
);

-- =====================================================
-- 3. TABLA: pedido_detalle
-- Propósito:
-- Registra los productos solicitados dentro de cada pedido.
-- producto_id es una referencia lógica hacia productos de la central.
-- pedido_id sí es FK local porque pedidos existe dentro del mismo nodo.
-- =====================================================

CREATE TABLE IF NOT EXISTS pedido_detalle (
    pedido_detalle_id BIGSERIAL PRIMARY KEY,
    pedido_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INTEGER NOT NULL,
    precio_unitario NUMERIC(10,2) NOT NULL,
    subtotal NUMERIC(10,2) NOT NULL,

    CONSTRAINT fk_pedido_detalle_pedidos
        FOREIGN KEY (pedido_id)
        REFERENCES pedidos (pedido_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT chk_pedido_detalle_cantidad
        CHECK (cantidad > 0),

    CONSTRAINT chk_pedido_detalle_precio_unitario
        CHECK (precio_unitario > 0),

    CONSTRAINT chk_pedido_detalle_subtotal
        CHECK (subtotal >= 0)
);

-- =====================================================
-- 4. TABLA: pagos
-- Propósito:
-- Registra pagos o intentos de pago asociados a pedidos del nodo.
-- metodo_pago_id es referencia lógica hacia metodos_pago de la central.
-- pedido_id sí es FK local.
-- =====================================================

CREATE TABLE IF NOT EXISTS pagos (
    pago_id BIGSERIAL PRIMARY KEY,
    pedido_id BIGINT NOT NULL,
    metodo_pago_id BIGINT NOT NULL,
    monto NUMERIC(10,2) NOT NULL,
    estado_pago VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE',
    codigo_operacion VARCHAR(80) UNIQUE,
    fecha_pago TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_pagos_pedidos
        FOREIGN KEY (pedido_id)
        REFERENCES pedidos (pedido_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT chk_pagos_monto
        CHECK (monto > 0),

    CONSTRAINT chk_pagos_estado_pago
        CHECK (estado_pago IN ('PENDIENTE', 'APROBADO', 'RECHAZADO', 'ANULADO'))
);

-- =====================================================
-- 5. TABLA: movimientos_inventario
-- Propósito:
-- Registra entradas, salidas y ajustes de inventario dentro del nodo.
-- inventario_id y pedido_id tienen FK local.
-- producto_id y local_id son referencias lógicas hacia la central.
-- =====================================================

CREATE TABLE IF NOT EXISTS movimientos_inventario (
    movimiento_id BIGSERIAL PRIMARY KEY,
    inventario_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    local_id BIGINT NOT NULL,
    pedido_id BIGINT,
    tipo_movimiento VARCHAR(30) NOT NULL,
    cantidad INTEGER NOT NULL,
    motivo VARCHAR(200) NOT NULL,
    fecha_movimiento TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_movimientos_inventario_inventario
        FOREIGN KEY (inventario_id)
        REFERENCES inventario (inventario_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_movimientos_inventario_pedidos
        FOREIGN KEY (pedido_id)
        REFERENCES pedidos (pedido_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,

    CONSTRAINT chk_movimientos_tipo
        CHECK (tipo_movimiento IN ('ENTRADA', 'SALIDA', 'AJUSTE')),

    CONSTRAINT chk_movimientos_cantidad
        CHECK (cantidad > 0)
);

COMMIT;

-- =====================================================
-- FIN DEL SCRIPT 04_schema_nodos.sql
--
-- Después de ejecutar:
-- 1. Verificar que existan las 5 tablas operativas en cada nodo.

SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
ORDER BY table_name;

-- 2. Ejecutar 05_indexes_nodos.sql en cada base nodo/local.
-- =====================================================
