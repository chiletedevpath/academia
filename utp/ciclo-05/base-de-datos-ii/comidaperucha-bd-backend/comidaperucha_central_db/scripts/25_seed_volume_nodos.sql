-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 25_seed_volume_nodos.sql
-- DESCRIPCION:
-- Amplia datos operativos en cada nodo/local para pruebas
-- de mayor volumen.
-- MOTOR: PostgreSQL
-- BASES DE DATOS:
--   comidaperucha_nodo_aula_central_db
--   comidaperucha_nodo_cocina_norte_db
--   comidaperucha_nodo_cocina_sur_db
--   comidaperucha_nodo_cocina_este_db
-- =====================================================

-- IMPORTANTE:
-- Este script es opcional y debe ejecutarse despues de:
-- 07_seed_nodos.sql
-- 24_seed_volume_central.sql
--
-- Debe ejecutarse en cada base nodo/local, no en la central.
-- =====================================================

DO $$
DECLARE
    v_local_id BIGINT;
    v_nombre_nodo TEXT;
BEGIN
    -- =====================================================
    -- 1. IDENTIFICAR NODO SEGUN BASE ACTUAL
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
    -- 2. INVENTARIO PARA PRODUCTOS 21 A 120
    -- Lleva el inventario por nodo de 20 a 120 productos.
    -- =====================================================

    INSERT INTO inventario (
        inventario_id,
        local_id,
        producto_id,
        stock_actual,
        stock_minimo,
        fecha_actualizacion
    )
    SELECT
        gs AS inventario_id,
        v_local_id AS local_id,
        gs AS producto_id,
        30 + ((gs + v_local_id) % 70) AS stock_actual,
        5 + (gs % 12) AS stock_minimo,
        CURRENT_TIMESTAMP - ((gs % 10) || ' days')::INTERVAL AS fecha_actualizacion
    FROM generate_series(21, 120) AS gs
    ON CONFLICT DO NOTHING;

    -- =====================================================
    -- 3. PEDIDOS HISTORICOS DE VOLUMEN
    -- Agrega 120 pedidos por nodo con fechas distribuidas.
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
    SELECT
        gs AS pedido_id,
        1 + ((gs - 1) % 120) AS cliente_id,
        v_local_id AS local_id,
        2 + (gs % 2) AS usuario_id,
        CURRENT_TIMESTAMP - ((gs % 30) || ' days')::INTERVAL AS fecha_pedido,
        CASE
            WHEN gs % 20 = 0 THEN 'CANCELADO'
            WHEN gs % 13 = 0 THEN 'PENDIENTE'
            WHEN gs % 4 = 0 THEN 'ENTREGADO'
            WHEN gs % 3 = 0 THEN 'PAGADO'
            ELSE 'CONFIRMADO'
        END AS estado,
        ROUND((18 + (gs % 45) + ((gs % 7) * 0.10))::NUMERIC, 2) AS subtotal,
        0.00 AS descuento,
        ROUND((18 + (gs % 45) + ((gs % 7) * 0.10))::NUMERIC, 2) AS total,
        'Pedido volumen ' || gs || ' en nodo ' || v_nombre_nodo AS observacion
    FROM generate_series(6, 125) AS gs
    ON CONFLICT DO NOTHING;

    -- =====================================================
    -- 4. DETALLE DE PEDIDOS
    -- Un detalle por pedido para mantener el volumen claro.
    -- =====================================================

    INSERT INTO pedido_detalle (
        pedido_detalle_id,
        pedido_id,
        producto_id,
        cantidad,
        precio_unitario,
        subtotal
    )
    SELECT
        gs AS pedido_detalle_id,
        gs AS pedido_id,
        1 + ((gs + v_local_id) % 120) AS producto_id,
        1 + (gs % 3) AS cantidad,
        ROUND((10 + (gs % 40) + ((gs % 5) * 0.10))::NUMERIC, 2) AS precio_unitario,
        ROUND(((1 + (gs % 3)) * (10 + (gs % 40) + ((gs % 5) * 0.10)))::NUMERIC, 2) AS subtotal
    FROM generate_series(10, 129) AS gs
    WHERE EXISTS (
        SELECT 1
        FROM pedidos p
        WHERE p.pedido_id = gs
    )
    ON CONFLICT DO NOTHING;

    -- =====================================================
    -- 5. PAGOS PARA PEDIDOS NO CANCELADOS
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
    SELECT
        gs AS pago_id,
        gs AS pedido_id,
        1 + (gs % 5) AS metodo_pago_id,
        p.total AS monto,
        CASE
            WHEN p.estado IN ('PAGADO', 'ENTREGADO') THEN 'APROBADO'
            WHEN p.estado = 'CANCELADO' THEN 'ANULADO'
            ELSE 'PENDIENTE'
        END AS estado_pago,
        'OP-VOL-' || v_local_id || '-' || LPAD(gs::TEXT, 4, '0') AS codigo_operacion,
        p.fecha_pedido + INTERVAL '10 minutes' AS fecha_pago
    FROM generate_series(6, 125) AS gs
    INNER JOIN pedidos p
        ON p.pedido_id = gs
    ON CONFLICT DO NOTHING;

    -- =====================================================
    -- 6. MOVIMIENTOS DE INVENTARIO
    -- Salidas asociadas a pedidos confirmados, pagados o entregados.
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
    SELECT
        gs AS movimiento_id,
        pd.producto_id AS inventario_id,
        pd.producto_id,
        v_local_id AS local_id,
        pd.pedido_id,
        'SALIDA' AS tipo_movimiento,
        pd.cantidad,
        'Salida por pedido de volumen.' AS motivo,
        p.fecha_pedido + INTERVAL '15 minutes' AS fecha_movimiento
    FROM generate_series(10, 125) AS gs
    INNER JOIN pedido_detalle pd
        ON pd.pedido_detalle_id = gs
    INNER JOIN pedidos p
        ON p.pedido_id = pd.pedido_id
    WHERE p.estado IN ('CONFIRMADO', 'PAGADO', 'ENTREGADO')
    ON CONFLICT DO NOTHING;

    -- =====================================================
    -- 7. ACTUALIZACION DE SECUENCIAS
    -- =====================================================

    PERFORM setval('inventario_inventario_id_seq', COALESCE((SELECT MAX(inventario_id) FROM inventario), 1), TRUE);
    PERFORM setval('pedidos_pedido_id_seq', COALESCE((SELECT MAX(pedido_id) FROM pedidos), 1), TRUE);
    PERFORM setval('pedido_detalle_pedido_detalle_id_seq', COALESCE((SELECT MAX(pedido_detalle_id) FROM pedido_detalle), 1), TRUE);
    PERFORM setval('pagos_pago_id_seq', COALESCE((SELECT MAX(pago_id) FROM pagos), 1), TRUE);
    PERFORM setval('movimientos_inventario_movimiento_id_seq', COALESCE((SELECT MAX(movimiento_id) FROM movimientos_inventario), 1), TRUE);

    RAISE NOTICE 'Datos de volumen cargados correctamente en nodo: %', v_nombre_nodo;
END $$;

-- =====================================================
-- 8. CONSULTAS DE VERIFICACION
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
-- FIN DEL SCRIPT 25_seed_volume_nodos.sql
--
-- Resultado esperado despues de ejecutar en cada nodo:
-- inventario              >= 120
-- pedidos                 >= 125
-- pedido_detalle          >= 120
-- pagos                   >= 120
-- movimientos_inventario  >= 80
--
-- Luego refrescar o volver a validar vistas distribuidas,
-- exportaciones MongoDB y job Spark.
-- =====================================================
