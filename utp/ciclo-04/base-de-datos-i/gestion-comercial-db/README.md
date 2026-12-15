<!-- Plantilla: CDP-R03 | Versión: 1.1.0 -->

# Gestión Comercial DB

Base de datos relacional desarrollada en Microsoft SQL Server para gestionar usuarios, clientes, productos, inventario y ventas. Implementa procedimientos almacenados, restricciones de integridad, auditoría de operaciones, valoración de inventario mediante el método PEPS y políticas de precios.

Forma parte de la colección de proyectos UTP de Chilete DevPath.

## Funcionalidades

- Registro de usuarios, roles y estados.
- Registro de clientes con validación de DNI y RUC.
- Clasificación de productos por familias, grupos, marcas, unidades de medida y líneas.
- Administración del catálogo de productos.
- Registro de entradas de inventario por lotes.
- Conversión de costos de compra de dólares a soles.
- Registro de ventas y sus respectivos detalles.
- Valoración de salidas de inventario mediante el método PEPS/FIFO.
- Cálculo del costo unitario y total de los productos vendidos.
- Administración y aplicación de políticas de precios por rangos de costo.
- Auditoría de creación y modificación de usuarios.
- Auditoría de creación, modificación y eliminación de ventas.
- Consulta de existencias, ventas, costos y márgenes.

## Modelo de datos

La base de datos `GestionComercialDB` está organizada en el esquema `dbo` y contiene 17 tablas distribuidas en los siguientes módulos:

| Módulo                     | Tablas                                                     |
| -------------------------- | ---------------------------------------------------------- |
| Usuarios                   | `Roles`, `EstadosUsuario`, `Usuarios`                      |
| Clientes                   | `Clientes`                                                 |
| Clasificación de productos | `Familias`, `Grupos`, `Marcas`, `UnidadesMedida`, `Lineas` |
| Inventario                 | `Productos`, `EntradasInventario`, `SalidasInventario`     |
| Ventas                     | `Ventas`, `DetalleVentas`                                  |
| Auditoría                  | `AuditoriaUsuarios`, `AuditoriaVentas`                     |
| Políticas de precios       | `PoliticaPrecios`                                          |

El modelo utiliza claves primarias, claves foráneas, restricciones de unicidad, restricciones de validación, índices y columnas calculadas.

### Objetos de base de datos

| Objeto | Cantidad | Finalidad |
| --- | --: | --- |
| Tablas | 17 | Almacenamiento de información. |
| Procedimientos almacenados | 8 | Registro de datos y ejecución de reglas de negocio. |
| Vistas | 4 | Consulta de existencias, ventas, costos y políticas de precios. |
| Triggers | 2 | Auditoría de usuarios y ventas. |

### Control de inventario

Las entradas de inventario se registran por lotes, conservando la cantidad adquirida, las existencias disponibles, el precio de compra, la moneda y la fecha de ingreso.

El procedimiento `AplicarPEPS_DetalleVenta` asigna las salidas de inventario a los lotes más antiguos, considerando primero la fecha de compra y después el identificador del lote.

El costo de venta se calcula a partir de las unidades consumidas de cada lote.

### Políticas de precios

Los precios de venta pueden actualizarse mediante recargos porcentuales sobre el costo de compra.

| Rango inicial de costo           | Recargo sobre el costo |
| -------------------------------- | ---------------------: |
| Desde S/ 0 hasta menos de S/ 10  |                   60 % |
| Desde S/ 10 hasta menos de S/ 50 |                   40 % |
| Desde S/ 50                      |                   25 % |

Las políticas pueden registrarse, modificarse, desactivarse y aplicarse mediante procedimientos almacenados. La aplicación de precios verifica que las políticas activas no contengan rangos de costo superpuestos.

## Estructura del proyecto

| Archivo | Responsabilidad |
| --- | --- |
| [`00-create-database.sql`](00-create-database.sql) | Creación y selección de la base de datos. |
| [`01-usuarios.sql`](01-usuarios.sql) | Usuarios, roles, estados y auditoría. |
| [`02-clientes.sql`](02-clientes.sql) | Registro de clientes y validaciones de identificación. |
| [`03-clasificacion-productos.sql`](03-clasificacion-productos.sql) | Catálogos de clasificación de productos. |
| [`04-productos.sql`](04-productos.sql) | Productos y entradas de inventario. |
| [`05-ventas-detalle-auditoria.sql`](05-ventas-detalle-auditoria.sql) | Ventas, detalles, auditoría y valoración PEPS. |
| [`06-politicas-precios.sql`](06-politicas-precios.sql) | Administración y aplicación de políticas de precios. |
| [`07-consultas-validacion.sql`](07-consultas-validacion.sql) | Consultas de verificación de los módulos. |
| [`codigo-fuente-gestion-comercial-db.sql`](codigo-fuente-gestion-comercial-db.sql) | Implementación consolidada de la base de datos. |
| [`reset-inventario-ventas.sql`](reset-inventario-ventas.sql) | Reinicio de datos de inventario y ventas en un entorno de prueba. |
| [`GLOSARIO.md`](GLOSARIO.md) | Referencia de términos y conceptos utilizados. |

## Tecnologías y recursos

- Microsoft SQL Server.
- Transact-SQL (T-SQL).
- SQL Server Management Studio (SSMS).
- Modelado y normalización de bases de datos relacionales.
- Integridad referencial y restricciones de dominio.
- Índices y columnas calculadas.
- Procedimientos almacenados, vistas y triggers.
- Transacciones y manejo de excepciones.
- Inventario por lotes y valoración PEPS/FIFO.

## Requisitos

- Instancia de Microsoft SQL Server compatible con `CREATE OR ALTER` y `SESSION_CONTEXT`.
- SQL Server Management Studio o un cliente compatible con T-SQL y el separador de lotes `GO`.
- Usuario con permisos para crear bases de datos y objetos del esquema.
- Instancia de desarrollo o prueba.

No requiere una aplicación cliente ni dependencias externas.

## Instalación y ejecución

El proyecto dispone de dos alternativas de instalación. Debe utilizarse únicamente una de ellas sobre una instancia de prueba que no contenga una implementación previa de `GestionComercialDB`.

### Ejecución modular

Abrir los scripts en SQL Server Management Studio y ejecutarlos en el siguiente orden:

```text
00-create-database.sql
01-usuarios.sql
02-clientes.sql
03-clasificacion-productos.sql
04-productos.sql
05-ventas-detalle-auditoria.sql
06-politicas-precios.sql
07-consultas-validacion.sql
```

### Ejecución consolidada

Abrir y ejecutar el archivo:

```text
codigo-fuente-gestion-comercial-db.sql
```

Esta alternativa reúne la creación de la base de datos, sus módulos y las consultas de validación en un único archivo.

Si se utiliza `sqlcmd`, incorporar las opciones `-I` y `-b` para habilitar los identificadores entrecomillados requeridos por los índices filtrados y devolver un estado de error cuando corresponda.

## Uso

Seleccionar la base de datos:

```sql
USE GestionComercialDB;
GO
```

Consultar las existencias disponibles:

```sql
SELECT * FROM dbo.vwStockDisponibleProductos;
```

Consultar las ventas y sus costos:

```sql
SELECT * FROM dbo.vwVentasDetalladas;

SELECT * FROM dbo.vwDetalleVentasCostoPEPS;
```

Consultar las políticas de precios:

```sql
SELECT * FROM dbo.vwPoliticaPrecios
ORDER BY RangoMin;
```

Aplicar las políticas de precios activas:

```sql
EXEC dbo.AplicarPoliticasDePrecio;
```

### Reinicio de datos de prueba

El archivo `reset-inventario-ventas.sql` elimina los productos, las entradas y salidas de inventario, las ventas, sus detalles y su auditoría. Conserva los usuarios, clientes, catálogos y políticas de precios.

Su ejecución requiere una autorización explícita en la misma conexión:

```sql
USE GestionComercialDB;
GO

EXEC sys.sp_set_session_context
    N'AcademiaReset', 1;
```

Después, ejecutar `reset-inventario-ventas.sql` en esa misma conexión.

Este procedimiento es destructivo y debe utilizarse exclusivamente en una instancia desechable. No forma parte de la instalación ni reinicia los identificadores de las tablas.

## Validación

El archivo `07-consultas-validacion.sql` reúne las comprobaciones de los módulos de usuarios, clientes, productos, inventario, ventas, auditoría y políticas de precios.

Para comprobar el cálculo del costo mediante PEPS, se considera el siguiente escenario:

| Lote         | Cantidad inicial | Costo unitario |
| ------------ | ---------------: | -------------: |
| Primer lote  |                3 |        S/ 4,00 |
| Segundo lote |                5 |        S/ 6,00 |

Al registrar una venta de cuatro unidades y aplicar el procedimiento PEPS, los resultados esperados son:

| Comprobación                           | Resultado esperado |
| -------------------------------------- | -----------------: |
| Unidades consumidas del primer lote    |                  3 |
| Unidades consumidas del segundo lote   |                  1 |
| Costo total                            |           S/ 18,00 |
| Costo unitario promedio                |            S/ 4,50 |
| Existencias restantes del segundo lote |                  4 |

El escenario debe ejecutarse dentro de una transacción de prueba y revertirse al finalizar.

## Limitaciones

- No incluye una aplicación cliente, interfaz gráfica ni API REST.
- Los roles registrados representan perfiles del modelo de datos, no permisos del motor de SQL Server.
- Las cuentas iniciales utilizan credenciales de demostración.
- El almacenamiento de contraseñas mediante SHA-256 directo no es adecuado para sistemas de autenticación reales.
- La valoración PEPS requiere la ejecución explícita del procedimiento correspondiente. No incorpora la reversión automática del inventario ante la cancelación de ventas previamente valoradas.
- Los registros de comprobantes representan operaciones del modelo de datos y no constituyen comprobantes electrónicos tributarios.
- Los scripts están destinados a entornos académicos y no a una implementación productiva.

## Documentación

- [Glosario técnico](GLOSARIO.md).
- [Consultas de validación](07-consultas-validacion.sql).

## Procedencia

Proyecto académico desarrollado durante el cuarto ciclo de Ingeniería de Sistemas e Informática de la Universidad Tecnológica del Perú (UTP), en el curso Base de Datos I.

Los datos utilizados son ficticios.
