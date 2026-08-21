-- =====================================================
-- PROYECTO: ComidaPerucha
-- CURSO: Base de Datos II
-- SCRIPT: 03_indexes_central.sql
-- DESCRIPCIÓN:
-- Crea índices adicionales para las tablas maestras
-- de la base central.
-- MOTOR: PostgreSQL
-- BASE DE DATOS: comidaperucha_central_db
-- =====================================================

-- IMPORTANTE:
-- Este script debe ejecutarse después de:
-- 02_schema_central.sql
-- porque los índices dependen de que las tablas maestras ya existan.

BEGIN;

-- =====================================================
-- 1. ÍNDICES PARA USUARIOS
-- Tabla: usuarios
-- =====================================================

-- Búsqueda rápida de usuarios por rol.
CREATE INDEX IF NOT EXISTS idx_usuarios_rol_id
ON usuarios (rol_id);

-- Búsqueda de usuarios activos o inactivos.
CREATE INDEX IF NOT EXISTS idx_usuarios_estado
ON usuarios (estado);

-- =====================================================
-- 2. ÍNDICES PARA CLIENTES
-- Tabla: clientes
-- =====================================================

-- Búsqueda rápida por teléfono.
-- Útil para ubicar clientes por canal de contacto.
CREATE INDEX IF NOT EXISTS idx_clientes_telefono
ON clientes (telefono);

-- Búsqueda rápida por correo.
CREATE INDEX IF NOT EXISTS idx_clientes_correo
ON clientes (correo);

-- Búsqueda rápida por estado del cliente.
CREATE INDEX IF NOT EXISTS idx_clientes_estado
ON clientes (estado);

-- =====================================================
-- 3. ÍNDICES PARA PRODUCTOS
-- Tabla: productos
-- =====================================================

-- Permite listar productos por categoría.
CREATE INDEX IF NOT EXISTS idx_productos_categoria_id
ON productos (categoria_id);

-- Permite listar solo productos activos.
CREATE INDEX IF NOT EXISTS idx_productos_estado
ON productos (estado);

-- Permite listar productos destacados para la página principal.
CREATE INDEX IF NOT EXISTS idx_productos_destacado
ON productos (destacado);

-- Permite búsquedas por nombre de producto.
CREATE INDEX IF NOT EXISTS idx_productos_nombre
ON productos (nombre);

-- Índice compuesto para listar productos activos por categoría.
CREATE INDEX IF NOT EXISTS idx_productos_categoria_estado
ON productos (categoria_id, estado);

-- =====================================================
-- 4. ÍNDICES PARA LOCALES / NODOS OPERATIVOS
-- Tabla: locales
-- =====================================================

-- Permite buscar locales por código de nodo.
CREATE INDEX IF NOT EXISTS idx_locales_codigo_nodo
ON locales (codigo_nodo);

-- Permite consultar locales por distrito.
CREATE INDEX IF NOT EXISTS idx_locales_distrito
ON locales (distrito);

-- Permite listar locales activos.
CREATE INDEX IF NOT EXISTS idx_locales_estado
ON locales (estado);

-- Permite filtrar por tipo de nodo: LOCAL, CENTRAL, DELIVERY.
CREATE INDEX IF NOT EXISTS idx_locales_tipo_nodo
ON locales (tipo_nodo);

-- Permite ubicar la base de datos asociada a cada nodo/local.
CREATE INDEX IF NOT EXISTS idx_locales_nombre_base_datos
ON locales (nombre_base_datos);

-- =====================================================
-- 5. ÍNDICES PARA PROMOCIONES
-- Tabla: promociones
-- =====================================================

-- Permite listar promociones activas.
CREATE INDEX IF NOT EXISTS idx_promociones_estado
ON promociones (estado);

-- Permite consultar promociones por vigencia.
CREATE INDEX IF NOT EXISTS idx_promociones_fechas
ON promociones (fecha_inicio, fecha_fin);

-- Índice compuesto para promociones activas y vigentes.
CREATE INDEX IF NOT EXISTS idx_promociones_estado_fechas
ON promociones (estado, fecha_inicio, fecha_fin);

-- =====================================================
-- 6. ÍNDICES PARA PROMOCION_PRODUCTO
-- Tabla: promocion_producto
-- =====================================================

-- Permite consultar productos asociados a una promoción.
CREATE INDEX IF NOT EXISTS idx_promocion_producto_promocion_id
ON promocion_producto (promocion_id);

-- Permite consultar promociones donde aparece un producto.
CREATE INDEX IF NOT EXISTS idx_promocion_producto_producto_id
ON promocion_producto (producto_id);

-- =====================================================
-- 7. ÍNDICES PARA MÉTODOS DE PAGO
-- Tabla: metodos_pago
-- =====================================================

-- Permite listar métodos de pago activos.
CREATE INDEX IF NOT EXISTS idx_metodos_pago_estado
ON metodos_pago (estado);

COMMIT;

-- =====================================================
-- FIN DEL SCRIPT 03_indexes_central.sql
--
-- Después de ejecutar:
-- 1. Verificar que los índices de la central fueron creados.
-- 2. Continuar con 04_schema_nodos.sql.
-- =====================================================
