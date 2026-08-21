-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 15_queries_tests_functions_nodos.sql
-- DESCRIPCIÓN:
-- Prueba las funciones operativas creadas en cada nodo/local.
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
-- Las pruebas insertan datos reales de prueba en el nodo.
-- Se usan IDs lógicos de la central:
-- cliente_id, local_id, usuario_id, producto_id y metodo_pago_id.
-- =====================================================

-- =====================================================
-- 1. IDENTIFICAR BASE ACTUAL
-- =====================================================

SELECT current_database() AS base_actual;

-- =====================================================
-- 2. VALIDAR STOCK EXISTENTE
-- =====================================================

SELECT validar_stock(1, 1, 1) AS stock_producto_1_local_1;

-- Nota:
-- En nodos distintos de Aula Demo Central, local_id será diferente.
-- Si esta prueba devuelve false en otro nodo, no significa error.
-- Para cada nodo se recomienda usar su local_id correspondiente:
--
-- Aula Demo Central = 1
-- Nodo Cocina Norte      = 2
-- Nodo Cocina Sur = 3
-- Nodo Cocina Este  = 4

-- =====================================================
-- 3. VALIDAR STOCK SEGÚN BASE ACTUAL
-- =====================================================

DO $$
DECLARE
    v_local_id BIGINT;
    v_resultado BOOLEAN;
BEGIN
    CASE current_database()
        WHEN 'comidaperucha_nodo_aula_central_db' THEN v_local_id := 1;
        WHEN 'comidaperucha_nodo_cocina_norte_db' THEN v_local_id := 2;
        WHEN 'comidaperucha_nodo_cocina_sur_db' THEN v_local_id := 3;
        WHEN 'comidaperucha_nodo_cocina_este_db' THEN v_local_id := 4;
        ELSE
            RAISE EXCEPTION 'Base no reconocida como nodo: %', current_database();
    END CASE;

    SELECT validar_stock(v_local_id, 1, 1)
    INTO v_resultado;

    RAISE NOTICE 'Validación de stock en local_id %, producto_id 1, cantidad 1: %',
        v_local_id,
        v_resultado;
END $$;

-- =====================================================
-- 4. REGISTRAR PEDIDO SIMPLE DE PRUEBA
-- =====================================================

DO $$
DECLARE
    v_local_id BIGINT;
    v_nuevo_pedido_id BIGINT;
BEGIN
    CASE current_database()
        WHEN 'comidaperucha_nodo_aula_central_db' THEN v_local_id := 1;
        WHEN 'comidaperucha_nodo_cocina_norte_db' THEN v_local_id := 2;
        WHEN 'comidaperucha_nodo_cocina_sur_db' THEN v_local_id := 3;
        WHEN 'comidaperucha_nodo_cocina_este_db' THEN v_local_id := 4;
        ELSE
            RAISE EXCEPTION 'Base no reconocida como nodo: %', current_database();
    END CASE;

    SELECT registrar_pedido_simple(
        6,                                  -- cliente_id lógico central
        v_local_id,                         -- local_id según nodo
        2,                                  -- usuario_id lógico central
        1,                                  -- producto_id lógico central
        2,                                  -- cantidad
        18.90,                              -- precio unitario
        'Pedido de prueba registrado mediante función.'
    )
    INTO v_nuevo_pedido_id;

    RAISE NOTICE 'Pedido de prueba registrado correctamente. pedido_id: %',
        v_nuevo_pedido_id;
END $$;

-- =====================================================
-- 5. VERIFICAR ÚLTIMO PEDIDO INSERTADO
-- =====================================================

SELECT
    pedido_id,
    cliente_id,
    local_id,
    usuario_id,
    fecha_pedido,
    estado,
    subtotal,
    descuento,
    total,
    observacion
FROM pedidos
ORDER BY pedido_id DESC
LIMIT 1;

-- =====================================================
-- 6. VERIFICAR DETALLE DEL ÚLTIMO PEDIDO
-- =====================================================

SELECT
    pd.pedido_detalle_id,
    pd.pedido_id,
    pd.producto_id,
    pd.cantidad,
    pd.precio_unitario,
    pd.subtotal
FROM pedido_detalle pd
WHERE pd.pedido_id = (
    SELECT MAX(pedido_id) FROM pedidos
)
ORDER BY pd.pedido_detalle_id;

-- =====================================================
-- 7. VERIFICAR MOVIMIENTO DE INVENTARIO DEL ÚLTIMO PEDIDO
-- =====================================================

SELECT
    movimiento_id,
    inventario_id,
    producto_id,
    local_id,
    pedido_id,
    tipo_movimiento,
    cantidad,
    motivo,
    fecha_movimiento
FROM movimientos_inventario
WHERE pedido_id = (
    SELECT MAX(pedido_id) FROM pedidos
)
ORDER BY movimiento_id;

-- =====================================================
-- 8. VERIFICAR DESCUENTO DE STOCK DEL PRODUCTO 1
-- =====================================================

DO $$
DECLARE
    v_local_id BIGINT;
BEGIN
    CASE current_database()
        WHEN 'comidaperucha_nodo_aula_central_db' THEN v_local_id := 1;
        WHEN 'comidaperucha_nodo_cocina_norte_db' THEN v_local_id := 2;
        WHEN 'comidaperucha_nodo_cocina_sur_db' THEN v_local_id := 3;
        WHEN 'comidaperucha_nodo_cocina_este_db' THEN v_local_id := 4;
        ELSE
            RAISE EXCEPTION 'Base no reconocida como nodo: %', current_database();
    END CASE;

    RAISE NOTICE 'Stock actual del producto_id 1 en local_id %:', v_local_id;
END $$;

SELECT
    inventario_id,
    local_id,
    producto_id,
    stock_actual,
    stock_minimo,
    fecha_actualizacion
FROM inventario
WHERE producto_id = 1
ORDER BY local_id;

-- =====================================================
-- 9. REGISTRAR PAGO DEL ÚLTIMO PEDIDO
-- =====================================================

SELECT registrar_pago(
    (SELECT MAX(pedido_id) FROM pedidos),
    3,                                      -- metodo_pago_id lógico central: YAPE
    (SELECT total FROM pedidos WHERE pedido_id = (SELECT MAX(pedido_id) FROM pedidos)),
    'APROBADO',
    'TEST-PAGO-' || current_database() || '-' || (SELECT MAX(pedido_id) FROM pedidos)
) AS nuevo_pago_id;

-- =====================================================
-- 10. VERIFICAR QUE EL PEDIDO PASÓ A PAGADO
-- =====================================================

SELECT
    pedido_id,
    estado,
    total
FROM pedidos
WHERE pedido_id = (
    SELECT MAX(pedido_id) FROM pedidos
);

-- =====================================================
-- 11. VERIFICAR PAGO REGISTRADO
-- =====================================================

SELECT
    pago_id,
    pedido_id,
    metodo_pago_id,
    monto,
    estado_pago,
    codigo_operacion,
    fecha_pago
FROM pagos
WHERE pedido_id = (
    SELECT MAX(pedido_id) FROM pedidos
)
ORDER BY pago_id DESC;

-- =====================================================
-- 12. VALIDAR CONSISTENCIA DEL ÚLTIMO PEDIDO
-- =====================================================

SELECT
    p.pedido_id,
    p.total AS total_pedido,
    SUM(pd.subtotal) AS total_detalle,
    p.total - SUM(pd.subtotal) AS diferencia
FROM pedidos p
INNER JOIN pedido_detalle pd
    ON p.pedido_id = pd.pedido_id
WHERE p.pedido_id = (
    SELECT MAX(pedido_id) FROM pedidos
)
GROUP BY
    p.pedido_id,
    p.total;

-- Resultado esperado:
-- diferencia = 0.00

-- =====================================================
-- FIN DEL SCRIPT 15_queries_tests_functions_nodos.sql
-- =====================================================
