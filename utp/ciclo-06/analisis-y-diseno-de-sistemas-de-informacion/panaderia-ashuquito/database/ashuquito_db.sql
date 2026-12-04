-- PANADERÍA ASHUQUITO | Modelo físico para MySQL 8.x
-- Crea las tablas si aún no existen; no elimina ni reinicia registros existentes.
-- En un entorno nuevo también puede usarse Hibernate ddl-auto=update (configurado en application.properties).
CREATE DATABASE IF NOT EXISTS ashuquito_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ashuquito_db;

CREATE TABLE IF NOT EXISTS producto (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  descripcion VARCHAR(255) NULL,
  precio_venta DECIMAL(10,2) NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT ck_producto_precio CHECK (precio_venta > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS insumo (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL,
  unidad_medida VARCHAR(150) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cliente (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombres VARCHAR(150) NOT NULL,
  apellidos VARCHAR(150) NOT NULL,
  telefono VARCHAR(150) NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS proveedor (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL,
  telefono VARCHAR(150) NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS inventario_producto (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  producto_id BIGINT NOT NULL UNIQUE,
  cantidad_disponible INT NOT NULL DEFAULT 0,
  FOREIGN KEY (producto_id) REFERENCES producto(id),
  CONSTRAINT ck_stock_producto CHECK (cantidad_disponible >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS inventario_insumo (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  insumo_id BIGINT NOT NULL UNIQUE,
  cantidad_disponible DECIMAL(12,3) NOT NULL DEFAULT 0,
  FOREIGN KEY (insumo_id) REFERENCES insumo(id),
  CONSTRAINT ck_stock_insumo CHECK (cantidad_disponible >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS venta (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  fecha DATETIME NOT NULL,
  total DECIMAL(10,2) NOT NULL,
  estado VARCHAR(20) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalle_venta (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  venta_id BIGINT NOT NULL,
  producto_id BIGINT NOT NULL,
  cantidad INT NOT NULL,
  precio_unitario DECIMAL(10,2) NOT NULL,
  subtotal DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (venta_id) REFERENCES venta(id),
  FOREIGN KEY (producto_id) REFERENCES producto(id),
  CONSTRAINT ck_detalle_venta_cantidad CHECK (cantidad > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pedido (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  cliente_id BIGINT NOT NULL,
  fecha_pedido DATETIME NOT NULL,
  fecha_entrega DATE NOT NULL,
  estado VARCHAR(150) NOT NULL,
  FOREIGN KEY (cliente_id) REFERENCES cliente(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalle_pedido (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  pedido_id BIGINT NOT NULL,
  producto_id BIGINT NOT NULL,
  cantidad INT NOT NULL,
  FOREIGN KEY (pedido_id) REFERENCES pedido(id),
  FOREIGN KEY (producto_id) REFERENCES producto(id),
  CONSTRAINT ck_detalle_pedido_cantidad CHECK (cantidad > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS produccion (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  producto_id BIGINT NOT NULL,
  fecha DATETIME NOT NULL,
  cantidad_producida INT NOT NULL,
  FOREIGN KEY (producto_id) REFERENCES producto(id),
  CONSTRAINT ck_produccion_cantidad CHECK (cantidad_producida > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS consumo_insumo (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  produccion_id BIGINT NOT NULL,
  insumo_id BIGINT NOT NULL,
  cantidad_utilizada DECIMAL(12,3) NOT NULL,
  FOREIGN KEY (produccion_id) REFERENCES produccion(id),
  FOREIGN KEY (insumo_id) REFERENCES insumo(id),
  CONSTRAINT ck_consumo_cantidad CHECK (cantidad_utilizada > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS abastecimiento (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  proveedor_id BIGINT NOT NULL,
  fecha DATETIME NOT NULL,
  FOREIGN KEY (proveedor_id) REFERENCES proveedor(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalle_abastecimiento (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  abastecimiento_id BIGINT NOT NULL,
  insumo_id BIGINT NOT NULL,
  cantidad DECIMAL(12,3) NOT NULL,
  costo_unitario DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (abastecimiento_id) REFERENCES abastecimiento(id),
  FOREIGN KEY (insumo_id) REFERENCES insumo(id),
  CONSTRAINT ck_abastecimiento_cantidad CHECK (cantidad > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS movimiento_producto (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  producto_id BIGINT NOT NULL,
  tipo_movimiento VARCHAR(20) NOT NULL,
  cantidad INT NOT NULL,
  fecha DATETIME NOT NULL,
  referencia VARCHAR(100) NULL,
  FOREIGN KEY (producto_id) REFERENCES producto(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS movimiento_insumo (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  insumo_id BIGINT NOT NULL,
  tipo_movimiento VARCHAR(150) NOT NULL,
  cantidad DECIMAL(12,3) NOT NULL,
  fecha DATETIME NOT NULL,
  referencia VARCHAR(150) NULL,
  FOREIGN KEY (insumo_id) REFERENCES insumo(id)
) ENGINE=InnoDB;
