-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 07_seed_nodos.sql
-- DESCRIPCIÓN:
-- Carga datos operativos en cada base nodo/local.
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
-- El script detecta automáticamente el nodo usando current_database().
-- =====================================================

DO $$
DECLARE
    v_local_id BIGINT;
    v_nombre_nodo TEXT;
BEGIN
    -- =====================================================
    -- 1. IDENTIFICAR NODO SEGÚN BASE DE DATOS ACTUAL
    -- =====================================================

    CASE current_database()
        WHEN 'comidaperucha_nodo_aula_central_db' THEN
            v_local_id := 1;
            v_nombre_nodo := 'Aula Demo Central';

        WHEN 'comidaperucha_nodo_cocina_norte_db' THEN
            v_local_id := 2;
            v_nombre_nodo := 'Nodo Cocina Norte';

        WHEN 'comidaperucha_nodo_cocina_sur_db' THEN
            v_local_id := 3;
            v_nombre_nodo := 'Nodo Cocina Sur';

        WHEN 'comidaperucha_nodo_cocina_este_db' THEN
            v_local_id := 4;
            v_nombre_nodo := 'Nodo Cocina Este';

        ELSE
            RAISE EXCEPTION 'Este script solo debe ejecutarse en bases nodo/local. Base actual: %', current_database();
    END CASE;

    -- =====================================================
    -- 2. INVENTARIO DEL NODO
    -- producto_id es referencia lógica hacia productos de la central.
    -- =====================================================

    INSERT INTO inventario (inventario_id, local_id, producto_id, stock_actual, stock_minimo)
VALUES
    (1, v_local_id, 1, 39, 8),
    (2, v_local_id, 2, 34, 8),
    (3, v_local_id, 3, 30, 8),
    (4, v_local_id, 4, 25, 6),
    (5, v_local_id, 5, 28, 6),
    (6, v_local_id, 6, 44, 10),
    (7, v_local_id, 7, 59, 12),
    (8, v_local_id, 8, 50, 10),
    (9, v_local_id, 9, 34, 8),
    (10, v_local_id, 10, 79, 15),
    (11, v_local_id, 11, 25, 6),
    (12, v_local_id, 12, 45, 10),
    (13, v_local_id, 13, 54, 12),
    (14, v_local_id, 14, 35, 8),
    (15, v_local_id, 15, 30, 6),
    (16, v_local_id, 16, 20, 5),
    (17, v_local_id, 17, 17, 5),
    (18, v_local_id, 18, 22, 5),
    (19, v_local_id, 19, 25, 5),
    (20, v_local_id, 20, 24, 5)
ON CONFLICT (local_id, producto_id) DO NOTHING;

    -- =====================================================
    -- 3. PEDIDOS DEL NODO
    -- cliente_id, local_id y usuario_id son referencias lógicas
    -- hacia la base central.
    -- =====================================================

    INSERT INTO pedidos (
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
    )
    VALUES
        (1, 1, v_local_id, 2, CURRENT_TIMESTAMP - INTERVAL '5 days', 'PAGADO', 27.80, 0.00, 27.80, 'Pedido registrado en nodo ' || v_nombre_nodo),
        (2, 2, v_local_id, 2, CURRENT_TIMESTAMP - INTERVAL '4 days', 'ENTREGADO', 29.80, 0.00, 29.80, 'Pedido entregado correctamente.'),
        (3, 3, v_local_id, 3, CURRENT_TIMESTAMP - INTERVAL '3 days', 'CONFIRMADO', 26.80, 0.00, 26.80, 'Pedido confirmado por operador.'),
        (4, 4, v_local_id, 3, CURRENT_TIMESTAMP - INTERVAL '2 days', 'PENDIENTE', 24.90, 0.00, 24.90, 'Pedido pendiente de confirmación.'),
        (5, 5, v_local_id, 2, CURRENT_TIMESTAMP - INTERVAL '1 day', 'PAGADO', 54.90, 0.00, 54.90, 'Pedido familiar pagado.')
    ON CONFLICT (pedido_id) DO NOTHING;

    -- =====================================================
    -- 4. DETALLE DE PEDIDOS
    -- producto_id es referencia lógica hacia productos de la central.
    -- =====================================================

    INSERT INTO pedido_detalle (
        pedido_detalle_id,
        pedido_id,
        producto_id,
        cantidad,
        precio_unitario,
        subtotal
    )
    VALUES
        (1, 1, 1, 1, 18.90, 18.90),
        (2, 1, 7, 1, 8.90, 8.90),

        (3, 2, 2, 1, 19.90, 19.90),
        (4, 2, 9, 1, 9.90, 9.90),

        (5, 3, 6, 1, 16.90, 16.90),
        (6, 3, 13, 1, 8.90, 8.90),
        (7, 3, 10, 1, 1.00, 1.00),

        (8, 4, 16, 1, 24.90, 24.90),

        (9, 5, 17, 1, 54.90, 54.90)
    ON CONFLICT (pedido_detalle_id) DO NOTHING;

    -- =====================================================
    -- 5. PAGOS DEL NODO
    -- metodo_pago_id es referencia lógica hacia metodos_pago de la central.
    -- =====================================================

    INSERT INTO pagos (
        pago_id,
        pedido_id,
        metodo_pago_id,
        monto,
        estado_pago,
        codigo_operacion,
        fecha_pago
    )
    VALUES
        (1, 1, 3, 27.80, 'APROBADO', 'OP-' || v_local_id || '-0001', CURRENT_TIMESTAMP - INTERVAL '5 days'),
        (2, 2, 1, 29.80, 'APROBADO', 'OP-' || v_local_id || '-0002', CURRENT_TIMESTAMP - INTERVAL '4 days'),
        (3, 3, 4, 26.80, 'PENDIENTE', 'OP-' || v_local_id || '-0003', CURRENT_TIMESTAMP - INTERVAL '3 days'),
        (4, 4, 2, 24.90, 'PENDIENTE', 'OP-' || v_local_id || '-0004', CURRENT_TIMESTAMP - INTERVAL '2 days'),
        (5, 5, 3, 54.90, 'APROBADO', 'OP-' || v_local_id || '-0005', CURRENT_TIMESTAMP - INTERVAL '1 day')
    ON CONFLICT (pago_id) DO NOTHING;

    -- =====================================================
    -- 6. MOVIMIENTOS DE INVENTARIO
    -- Se registran salidas asociadas a pedidos confirmados/pagados.
    -- =====================================================

    INSERT INTO movimientos_inventario (
        movimiento_id,
        inventario_id,
        producto_id,
        local_id,
        pedido_id,
        tipo_movimiento,
        cantidad,
        motivo,
        fecha_movimiento
    )
    VALUES
        (1, 1, 1, v_local_id, 1, 'SALIDA', 1, 'Salida por pedido pagado.', CURRENT_TIMESTAMP - INTERVAL '5 days'),
        (2, 7, 7, v_local_id, 1, 'SALIDA', 1, 'Salida por pedido pagado.', CURRENT_TIMESTAMP - INTERVAL '5 days'),

        (3, 2, 2, v_local_id, 2, 'SALIDA', 1, 'Salida por pedido entregado.', CURRENT_TIMESTAMP - INTERVAL '4 days'),
        (4, 9, 9, v_local_id, 2, 'SALIDA', 1, 'Salida por pedido entregado.', CURRENT_TIMESTAMP - INTERVAL '4 days'),

        (5, 6, 6, v_local_id, 3, 'SALIDA', 1, 'Salida por pedido confirmado.', CURRENT_TIMESTAMP - INTERVAL '3 days'),
        (6, 13, 13, v_local_id, 3, 'SALIDA', 1, 'Salida por pedido confirmado.', CURRENT_TIMESTAMP - INTERVAL '3 days'),
        (7, 10, 10, v_local_id, 3, 'SALIDA', 1, 'Salida por pedido confirmado.', CURRENT_TIMESTAMP - INTERVAL '3 days'),

        (8, 17, 17, v_local_id, 5, 'SALIDA', 1, 'Salida por pedido familiar pagado.', CURRENT_TIMESTAMP - INTERVAL '1 day')
    ON CONFLICT (movimiento_id) DO NOTHING;

    -- =====================================================
    -- 7. ACTUALIZACIÓN DE SECUENCIAS
    -- =====================================================

    PERFORM setval('inventario_inventario_id_seq', COALESCE((SELECT MAX(inventario_id) FROM inventario), 1), TRUE);
    PERFORM setval('pedidos_pedido_id_seq', COALESCE((SELECT MAX(pedido_id) FROM pedidos), 1), TRUE);
    PERFORM setval('pedido_detalle_pedido_detalle_id_seq', COALESCE((SELECT MAX(pedido_detalle_id) FROM pedido_detalle), 1), TRUE);
    PERFORM setval('pagos_pago_id_seq', COALESCE((SELECT MAX(pago_id) FROM pagos), 1), TRUE);
    PERFORM setval('movimientos_inventario_movimiento_id_seq', COALESCE((SELECT MAX(movimiento_id) FROM movimientos_inventario), 1), TRUE);

    RAISE NOTICE 'Datos operativos cargados correctamente en nodo: %', v_nombre_nodo;
END $$;

-- =====================================================
-- 8. CONSULTAS DE VERIFICACIÓN
-- =====================================================

SELECT 'inventario' AS tabla, COUNT(*) AS total FROM inventario
UNION ALL
SELECT 'pedidos', COUNT(*) FROM pedidos
UNION ALL
SELECT 'pedido_detalle', COUNT(*) FROM pedido_detalle
UNION ALL
SELECT 'pagos', COUNT(*) FROM pagos
UNION ALL
SELECT 'movimientos_inventario', COUNT(*) FROM movimientos_inventario;

-- =====================================================
-- FIN DEL SCRIPT 07_seed_nodos.sql
--
-- Después de ejecutar:
-- 1. Verificar conteo de datos operativos en cada nodo.
-- 2. Continuar con 08_views_kpi_nodos.sql
-- =====================================================
