-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 05_indexes_nodos.sql
-- DESCRIPCIÓN:
-- Crea índices adicionales para las tablas operativas
-- de cada base de datos nodo/local.
-- MOTOR: PostgreSQL
-- BASES DE DATOS:
--   comidaperucha_nodo_aula_central_db
--   comidaperucha_nodo_cocina_norte_db
--   comidaperucha_nodo_cocina_sur_db
--   comidaperucha_nodo_cocina_este_db
-- =====================================================

-- IMPORTANTE:
-- Este script debe ejecutarse después de:
-- 04_schema_nodos.sql
--
-- Debe ejecutarse en cada base nodo/local.
-- No debe ejecutarse en comidaperucha_central_db.

BEGIN;

-- =====================================================
-- 1. ÍNDICES PARA INVENTARIO
-- =====================================================

-- Permite consultar inventario por local/nodo.
CREATE INDEX IF NOT EXISTS idx_inventario_local_id
ON inventario (local_id);

-- Permite consultar inventario por producto.
CREATE INDEX IF NOT EXISTS idx_inventario_producto_id
ON inventario (producto_id);

-- Permite validar stock por local y producto.
-- Aunque ya existe UNIQUE(local_id, producto_id),
-- este índice apoya la consulta principal de disponibilidad.
CREATE INDEX IF NOT EXISTS idx_inventario_local_producto
ON inventario (local_id, producto_id);

-- Permite detectar productos con bajo stock.
CREATE INDEX IF NOT EXISTS idx_inventario_stock_actual
ON inventario (stock_actual);

-- Permite consultar productos cuyo stock está por debajo o igual al mínimo.
CREATE INDEX IF NOT EXISTS idx_inventario_stock_minimo
ON inventario (stock_minimo);

-- =====================================================
-- 2. ÍNDICES PARA PEDIDOS
-- =====================================================

-- Permite consultar pedidos por cliente.
-- cliente_id es referencia lógica hacia la base central.
CREATE INDEX IF NOT EXISTS idx_pedidos_cliente_id
ON pedidos (cliente_id);

-- Permite consultar pedidos por local/nodo.
-- local_id es referencia lógica hacia la base central.
CREATE INDEX IF NOT EXISTS idx_pedidos_local_id
ON pedidos (local_id);

-- Permite consultar pedidos atendidos por operador.
-- usuario_id es referencia lógica hacia la base central.
CREATE INDEX IF NOT EXISTS idx_pedidos_usuario_id
ON pedidos (usuario_id);

-- Permite consultar pedidos por fecha.
CREATE INDEX IF NOT EXISTS idx_pedidos_fecha_pedido
ON pedidos (fecha_pedido);

-- Permite consultar pedidos por estado.
CREATE INDEX IF NOT EXISTS idx_pedidos_estado
ON pedidos (estado);

-- Índice compuesto para reportes por local y fecha.
CREATE INDEX IF NOT EXISTS idx_pedidos_local_fecha
ON pedidos (local_id, fecha_pedido);

-- Índice compuesto para reportes por estado y fecha.
CREATE INDEX IF NOT EXISTS idx_pedidos_estado_fecha
ON pedidos (estado, fecha_pedido);

-- =====================================================
-- 3. ÍNDICES PARA PEDIDO_DETALLE
-- =====================================================

-- Permite consultar todos los productos de un pedido.
CREATE INDEX IF NOT EXISTS idx_pedido_detalle_pedido_id
ON pedido_detalle (pedido_id);

-- Permite analizar ventas por producto.
-- producto_id es referencia lógica hacia productos de la central.
CREATE INDEX IF NOT EXISTS idx_pedido_detalle_producto_id
ON pedido_detalle (producto_id);

-- Índice compuesto para trazabilidad de productos vendidos.
CREATE INDEX IF NOT EXISTS idx_pedido_detalle_producto_pedido
ON pedido_detalle (producto_id, pedido_id);

-- =====================================================
-- 4. ÍNDICES PARA PAGOS
-- =====================================================

-- Permite consultar pagos asociados a un pedido.
CREATE INDEX IF NOT EXISTS idx_pagos_pedido_id
ON pagos (pedido_id);

-- Permite consultar pagos por método.
-- metodo_pago_id es referencia lógica hacia la central.
CREATE INDEX IF NOT EXISTS idx_pagos_metodo_pago_id
ON pagos (metodo_pago_id);

-- Permite consultar pagos por estado.
CREATE INDEX IF NOT EXISTS idx_pagos_estado_pago
ON pagos (estado_pago);

-- Permite consultar pagos por fecha.
CREATE INDEX IF NOT EXISTS idx_pagos_fecha_pago
ON pagos (fecha_pago);

-- Índice compuesto para reportes de pagos por estado y fecha.
CREATE INDEX IF NOT EXISTS idx_pagos_estado_fecha
ON pagos (estado_pago, fecha_pago);

-- =====================================================
-- 5. ÍNDICES PARA MOVIMIENTOS DE INVENTARIO
-- =====================================================

-- Permite consultar movimientos por inventario.
CREATE INDEX IF NOT EXISTS idx_movimientos_inventario_id
ON movimientos_inventario (inventario_id);

-- Permite consultar movimientos por producto.
CREATE INDEX IF NOT EXISTS idx_movimientos_producto_id
ON movimientos_inventario (producto_id);

-- Permite consultar movimientos por local/nodo.
CREATE INDEX IF NOT EXISTS idx_movimientos_local_id
ON movimientos_inventario (local_id);

-- Permite rastrear movimientos asociados a un pedido.
CREATE INDEX IF NOT EXISTS idx_movimientos_pedido_id
ON movimientos_inventario (pedido_id);

-- Permite filtrar entradas, salidas y ajustes.
CREATE INDEX IF NOT EXISTS idx_movimientos_tipo
ON movimientos_inventario (tipo_movimiento);

-- Permite consultar movimientos por fecha.
CREATE INDEX IF NOT EXISTS idx_movimientos_fecha
ON movimientos_inventario (fecha_movimiento);

-- Índice compuesto para reportes de movimientos por local y fecha.
CREATE INDEX IF NOT EXISTS idx_movimientos_local_fecha
ON movimientos_inventario (local_id, fecha_movimiento);

-- Índice compuesto para auditoría por producto y fecha.
CREATE INDEX IF NOT EXISTS idx_movimientos_producto_fecha
ON movimientos_inventario (producto_id, fecha_movimiento);

COMMIT;

-- =====================================================
-- FIN DEL SCRIPT 05_indexes_nodos.sql
--
-- Después de ejecutar:
-- 1. Verificar que los índices fueron creados en cada nodo.

SELECT indexname, tablename
FROM pg_indexes
WHERE schemaname = 'public'
ORDER BY tablename, indexname;

-- 2. Continuar con 06_seed_central.sql.
-- =====================================================
