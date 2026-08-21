-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 14_functions_nodos.sql
-- DESCRIPCIÓN:
-- Crea funciones operativas dentro de cada nodo/local.
-- MOTOR: PostgreSQL
-- BASES DE DATOS:
--   comidaperucha_nodo_aula_central_db
--   comidaperucha_nodo_cocina_norte_db
--   comidaperucha_nodo_cocina_sur_db
--   comidaperucha_nodo_cocina_este_db
-- =====================================================

-- IMPORTANTE:
-- Este script debe ejecutarse en cada base nodo/local.
-- No debe ejecutarse en comidaperucha_central_db.
--
-- Los IDs de cliente, producto, local, usuario y método de pago
-- son referencias lógicas hacia la base central.
-- =====================================================

BEGIN;

-- =====================================================
-- 1. FUNCIÓN: validar_stock
-- Propósito:
-- Verifica si existe stock suficiente para un producto
-- dentro del nodo/local actual.
-- =====================================================

CREATE OR REPLACE FUNCTION validar_stock(
    p_local_id BIGINT,
    p_producto_id BIGINT,
    p_cantidad INTEGER
)
RETURNS BOOLEAN
LANGUAGE plpgsql
AS $$
DECLARE
    v_stock_actual INTEGER;
BEGIN
    SELECT stock_actual
    INTO v_stock_actual
    FROM inventario
    WHERE local_id = p_local_id
      AND producto_id = p_producto_id;

    IF v_stock_actual IS NULL THEN
        RETURN FALSE;
    END IF;

    RETURN v_stock_actual >= p_cantidad;
END;
$$;

-- =====================================================
-- 2. FUNCIÓN: registrar_movimiento_inventario
-- Propósito:
-- Registra entradas, salidas o ajustes de inventario.
-- =====================================================

CREATE OR REPLACE FUNCTION registrar_movimiento_inventario(
    p_inventario_id BIGINT,
    p_producto_id BIGINT,
    p_local_id BIGINT,
    p_pedido_id BIGINT,
    p_tipo_movimiento VARCHAR,
    p_cantidad INTEGER,
    p_motivo VARCHAR
)
RETURNS BIGINT
LANGUAGE plpgsql
AS $$
DECLARE
    v_movimiento_id BIGINT;
BEGIN
    IF p_tipo_movimiento NOT IN ('ENTRADA', 'SALIDA', 'AJUSTE') THEN
        RAISE EXCEPTION 'Tipo de movimiento inválido: %', p_tipo_movimiento;
    END IF;

    IF p_cantidad <= 0 THEN
        RAISE EXCEPTION 'La cantidad del movimiento debe ser mayor a cero.';
    END IF;

    INSERT INTO movimientos_inventario (
        inventario_id,
        producto_id,
        local_id,
        pedido_id,
        tipo_movimiento,
        cantidad,
        motivo,
        fecha_movimiento
    )
    VALUES (
        p_inventario_id,
        p_producto_id,
        p_local_id,
        p_pedido_id,
        p_tipo_movimiento,
        p_cantidad,
        p_motivo,
        CURRENT_TIMESTAMP
    )
    RETURNING movimiento_id INTO v_movimiento_id;

    RETURN v_movimiento_id;
END;
$$;

-- =====================================================
-- 3. FUNCIÓN: registrar_pedido_simple
-- Propósito:
-- Registra un pedido de un solo producto dentro del nodo.
-- Valida stock, inserta cabecera, inserta detalle,
-- descuenta inventario y registra movimiento de salida.
-- =====================================================

CREATE OR REPLACE FUNCTION registrar_pedido_simple(
    p_cliente_id BIGINT,
    p_local_id BIGINT,
    p_usuario_id BIGINT,
    p_producto_id BIGINT,
    p_cantidad INTEGER,
    p_precio_unitario NUMERIC,
    p_observacion TEXT DEFAULT NULL
)
RETURNS BIGINT
LANGUAGE plpgsql
AS $$
DECLARE
    v_pedido_id BIGINT;
    v_inventario_id BIGINT;
    v_subtotal NUMERIC(10,2);
    v_stock_suficiente BOOLEAN;
BEGIN
    IF p_cantidad <= 0 THEN
        RAISE EXCEPTION 'La cantidad solicitada debe ser mayor a cero.';
    END IF;

    IF p_precio_unitario <= 0 THEN
        RAISE EXCEPTION 'El precio unitario debe ser mayor a cero.';
    END IF;

    v_stock_suficiente := validar_stock(p_local_id, p_producto_id, p_cantidad);

    IF v_stock_suficiente = FALSE THEN
        RAISE EXCEPTION 'Stock insuficiente para producto_id %, local_id %.', p_producto_id, p_local_id;
    END IF;

    SELECT inventario_id
    INTO v_inventario_id
    FROM inventario
    WHERE local_id = p_local_id
      AND producto_id = p_producto_id;

    v_subtotal := p_cantidad * p_precio_unitario;

    INSERT INTO pedidos (
        cliente_id,
        local_id,
        usuario_id,
        fecha_pedido,
        estado,
        subtotal,
        descuento,
        total,
        observacion
    )
    VALUES (
        p_cliente_id,
        p_local_id,
        p_usuario_id,
        CURRENT_TIMESTAMP,
        'CONFIRMADO',
        v_subtotal,
        0,
        v_subtotal,
        p_observacion
    )
    RETURNING pedido_id INTO v_pedido_id;

    INSERT INTO pedido_detalle (
        pedido_id,
        producto_id,
        cantidad,
        precio_unitario,
        subtotal
    )
    VALUES (
        v_pedido_id,
        p_producto_id,
        p_cantidad,
        p_precio_unitario,
        v_subtotal
    );

    UPDATE inventario
    SET
        stock_actual = stock_actual - p_cantidad,
        fecha_actualizacion = CURRENT_TIMESTAMP
    WHERE inventario_id = v_inventario_id;

    PERFORM registrar_movimiento_inventario(
        v_inventario_id,
        p_producto_id,
        p_local_id,
        v_pedido_id,
        'SALIDA',
        p_cantidad,
        'Salida automática por registro de pedido.'
    );

    RETURN v_pedido_id;
END;
$$;

-- =====================================================
-- 4. FUNCIÓN: actualizar_estado_pedido
-- Propósito:
-- Actualiza el estado de un pedido existente.
-- =====================================================

CREATE OR REPLACE FUNCTION actualizar_estado_pedido(
    p_pedido_id BIGINT,
    p_nuevo_estado VARCHAR
)
RETURNS BOOLEAN
LANGUAGE plpgsql
AS $$
BEGIN
    IF p_nuevo_estado NOT IN ('PENDIENTE', 'CONFIRMADO', 'PAGADO', 'CANCELADO', 'ENTREGADO') THEN
        RAISE EXCEPTION 'Estado de pedido inválido: %', p_nuevo_estado;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pedidos WHERE pedido_id = p_pedido_id) THEN
        RAISE EXCEPTION 'No existe el pedido_id %.', p_pedido_id;
    END IF;

    UPDATE pedidos
    SET estado = p_nuevo_estado
    WHERE pedido_id = p_pedido_id;

    RETURN TRUE;
END;
$$;

-- =====================================================
-- 5. FUNCIÓN: registrar_pago
-- Propósito:
-- Registra un pago asociado a un pedido del nodo.
-- Si el pago es aprobado, actualiza el pedido a PAGADO.
-- =====================================================

CREATE OR REPLACE FUNCTION registrar_pago(
    p_pedido_id BIGINT,
    p_metodo_pago_id BIGINT,
    p_monto NUMERIC,
    p_estado_pago VARCHAR,
    p_codigo_operacion VARCHAR DEFAULT NULL
)
RETURNS BIGINT
LANGUAGE plpgsql
AS $$
DECLARE
    v_pago_id BIGINT;
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pedidos WHERE pedido_id = p_pedido_id) THEN
        RAISE EXCEPTION 'No existe el pedido_id %.', p_pedido_id;
    END IF;

    IF p_monto <= 0 THEN
        RAISE EXCEPTION 'El monto del pago debe ser mayor a cero.';
    END IF;

    IF p_estado_pago NOT IN ('PENDIENTE', 'APROBADO', 'RECHAZADO', 'ANULADO') THEN
        RAISE EXCEPTION 'Estado de pago inválido: %', p_estado_pago;
    END IF;

    INSERT INTO pagos (
        pedido_id,
        metodo_pago_id,
        monto,
        estado_pago,
        codigo_operacion,
        fecha_pago
    )
    VALUES (
        p_pedido_id,
        p_metodo_pago_id,
        p_monto,
        p_estado_pago,
        p_codigo_operacion,
        CURRENT_TIMESTAMP
    )
    RETURNING pago_id INTO v_pago_id;

    IF p_estado_pago = 'APROBADO' THEN
        PERFORM actualizar_estado_pedido(p_pedido_id, 'PAGADO');
    END IF;

    RETURN v_pago_id;
END;
$$;

COMMIT;

-- =====================================================
-- 6. VERIFICACIÓN DE FUNCIONES CREADAS
-- =====================================================

SELECT
    routine_name,
    routine_type
FROM information_schema.routines
WHERE routine_schema = 'public'
  AND routine_name IN (
      'validar_stock',
      'registrar_movimiento_inventario',
      'registrar_pedido_simple',
      'actualizar_estado_pedido',
      'registrar_pago'
  )
ORDER BY routine_name;

-- =====================================================
-- FIN DEL SCRIPT 14_functions_nodos.sql
--
-- Después de ejecutar:
-- 1. Verificar que existan las 5 funciones.
-- 2. Continuar con 15_queries_tests_functions_nodos.sql.
-- =====================================================
