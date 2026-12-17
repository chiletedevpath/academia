<!-- Plantilla: CDP-G01 | Versión: 1.0.0 -->

# Glosario — Gestión Comercial DB

Referencia de los términos técnicos utilizados en el proyecto, sus definiciones y su aplicación en la implementación.

## Modelo relacional

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Base de datos relacional | Conjunto de datos organizados en tablas que pueden relacionarse mediante claves. | `GestionComercialDB` integra usuarios, clientes, productos, inventario y ventas. | [1] |
| Clave foránea | Columna o conjunto de columnas que referencia una clave de otra tabla o de la misma tabla. | Relaciones entre ventas, clientes, productos y catálogos. | [1], [2] |
| Clave primaria | Columna o conjunto de columnas que identifica de manera única cada fila de una tabla. | Identificación de los registros mediante columnas `ID`. | [1], [2] |
| Esquema | Espacio lógico que agrupa y organiza objetos de una base de datos. | Los objetos del proyecto se organizan bajo el esquema `dbo`. | [2] |
| Integridad referencial | Propiedad que garantiza la validez de las referencias entre registros relacionados. | Restricciones de clave foránea entre las tablas del modelo. | [1], [2] |
| Normalización | Proceso de organización de datos que busca reducir redundancias y evitar anomalías de actualización. | Separación de catálogos, entidades y operaciones comerciales. | [1] |

## Objetos y operaciones de base de datos

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Columna calculada | Columna cuyo valor se obtiene mediante una expresión definida en la tabla. | `CostoUnitarioEnSoles` y `CostoTotalEnSoles` en los registros de inventario. | [3] |
| Cursor | Mecanismo que permite procesar individualmente las filas de un conjunto de resultados. | `AplicarPoliticasDePrecio` recorre las políticas activas por rangos de costo. | [3] |
| Identidad (`IDENTITY`) | Propiedad que genera valores numéricos automáticamente según una semilla y un incremento. | Generación de identificadores en las tablas del proyecto. | [3] |
| Índice | Estructura que facilita el acceso a los datos y puede reducir el costo de determinadas consultas. | Índices sobre nombres, estados y relaciones entre catálogos. | [2] |
| Índice filtrado | Índice que incluye únicamente las filas que cumplen una condición determinada. | `IX_Clientes_RUC_NoNull` garantiza la unicidad de los RUC no nulos. | [2], [3] |
| Procedimiento almacenado | Conjunto de instrucciones SQL almacenadas en la base de datos que pueden ejecutarse mediante una invocación. | `CrearUsuario`, `CargarCliente`, `RegistrarEntradaInventario` y `AplicarPEPS_DetalleVenta`, entre otros. | [2], [3] |
| Restricción | Regla definida sobre los datos para garantizar el cumplimiento de determinadas condiciones de integridad. | Restricciones `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, `CHECK` y `NOT NULL`. | [3] |
| Rollback | Operación que revierte los cambios de una transacción o los realizados desde un punto de guardado. | Manejo de errores durante la valoración PEPS y el reinicio de inventario y ventas. | [3] |
| Transacción | Unidad lógica de trabajo que agrupa operaciones sobre una base de datos. | Valoración de salidas de inventario y reinicio controlado de datos de prueba. | [3] |
| Trigger | Objeto de base de datos que ejecuta instrucciones automáticamente ante determinados eventos. | `TR_Usuarios_Acciones` y `TR_Ventas_Acciones` registran operaciones de auditoría. | [3] |
| T-SQL (Transact-SQL) | Extensión del lenguaje SQL utilizada por Microsoft SQL Server. | Implementación de estructuras, consultas, procedimientos y reglas de negocio. | [3] |
| Vista | Objeto de base de datos que presenta información mediante una consulta definida. | `vwStockDisponibleProductos`, `vwVentasDetalladas`, `vwDetalleVentasCostoPEPS` y `vwPoliticaPrecios`. | [2], [3] |

## Inventario y gestión comercial

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Costo de venta | Costo atribuible a los productos vendidos durante una operación o periodo. | Valoración de las unidades vendidas mediante los costos de los lotes consumidos. | [4] |
| Costo unitario | Costo correspondiente a una unidad de producto. | Registro del costo de adquisición por lote y cálculo del costo unitario promedio de las salidas. | [4] |
| Inventario por lotes | Organización de existencias en grupos identificables según sus entradas de inventario. | `EntradasInventario` registra cantidades, fechas y costos de adquisición por lote. | [4] |
| PEPS/FIFO | Método de asignación de costos que considera primero las unidades adquiridas o producidas con mayor antigüedad. | `AplicarPEPS_DetalleVenta` consume las existencias disponibles según la fecha de compra y el identificador del lote. | [4] |
| Recargo sobre el costo | Importe o porcentaje añadido al costo de un producto para establecer su precio de venta. | `AplicarPoliticasDePrecio` calcula el precio mediante los porcentajes registrados en `PoliticaPrecios`. | [5] |

## Seguridad y auditoría

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Auditoría | Registro y seguimiento de operaciones relevantes realizadas sobre los datos. | `AuditoriaUsuarios` y `AuditoriaVentas` almacenan las operaciones registradas por los triggers. | [2], [3] |
| Contexto de sesión | Información asociada a una sesión de base de datos y disponible durante su ejecución. | `SESSION_CONTEXT` permite recuperar el identificador del administrador, la dirección IP y el indicador de autorización del reinicio de datos. | [3] |
| Hash | Resultado de una función que transforma una entrada en un valor de longitud determinada por el algoritmo utilizado. | `HASHBYTES` con SHA-256 transforma las contraseñas de demostración. | [3] |
| Rol | Agrupación lógica que representa responsabilidades o perfiles de acceso. | La tabla `Roles` clasifica los perfiles de usuario del modelo de datos, sin asignar permisos al motor de SQL Server. | [2] |

## Referencias

1. Microsoft. (s. f.). _Conceptos básicos del diseño de una base de datos_. Microsoft Support. https://support.microsoft.com/es-es/access/database-design-basics
2. Microsoft. (s. f.). _SQL Server Technical Documentation_. Microsoft Learn. https://learn.microsoft.com/en-us/sql/sql-server/
3. Microsoft. (s. f.). _Referencia de Transact-SQL (Motor de base de datos)_. Microsoft Learn. https://learn.microsoft.com/es-es/sql/t-sql/language-reference
4. IFRS Foundation. (s. f.). _IAS 2 Inventories_. https://www.ifrs.org/issued-standards/list-of-standards/ias-2-inventories/
5. OpenStax. (s. f.). _Contemporary Mathematics: Discounts, Markups, and Sales Tax_. https://openstax.org/books/contemporary-mathematics/pages/6-2-discounts-markups-and-sales-tax

## Documentación

- [Gestión Comercial DB](README.md).
