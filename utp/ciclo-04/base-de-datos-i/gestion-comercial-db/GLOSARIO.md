# Glosario — Gestión Comercial DB

Referencia de los conceptos técnicos utilizados en el diseño, implementación y administración de la base de datos Gestión Comercial DB.

## Modelo relacional

| Término | Definición | Aplicación en el proyecto |
| --- | --- | --- |
| Base de datos relacional | Conjunto de datos organizados en tablas relacionadas mediante claves. | `GestionComercialDB` integra usuarios, clientes, productos, inventario y ventas. |
| Tabla | Estructura formada por filas y columnas que almacena información. | Almacenamiento de entidades y operaciones comerciales. |
| Esquema | Espacio lógico que organiza los objetos de una base de datos. | Los objetos se organizan bajo el esquema `dbo`. |
| Clave primaria | Campo o conjunto de campos que identifica de manera única cada registro. | Identificación de usuarios, clientes, productos, ventas y demás registros. |
| Clave foránea | Campo o conjunto de campos que referencia una clave de otra tabla o de la misma tabla. | Relación entre ventas y clientes, productos y categorías, y detalles de venta y productos. |
| Integridad referencial | Conjunto de reglas que mantiene la consistencia de las relaciones entre tablas. | Evita referencias a registros inexistentes. |
| Normalización | Proceso de organización de datos para reducir redundancias y dependencias inadecuadas. | Separación de catálogos, entidades y operaciones comerciales. |

## Objetos y operaciones de base de datos

| Término | Definición | Aplicación en el proyecto |
| --- | --- | --- |
| T-SQL | Extensión de SQL utilizada por Microsoft SQL Server. | Definición de estructuras, consultas y reglas de negocio. |
| Restricción | Regla que limita los valores y operaciones permitidos sobre los datos. | Validación de identificadores, estados, relaciones y valores obligatorios. |
| Índice | Estructura que facilita el acceso a los registros de una tabla. | Búsqueda de usuarios, productos y relaciones entre catálogos. |
| Índice filtrado | Índice aplicado únicamente a los registros que cumplen una condición. | Control de unicidad de los valores de RUC no nulos. |
| Identidad (`IDENTITY`) | Propiedad que genera automáticamente valores numéricos. | Generación de identificadores de registros. |
| Columna calculada | Columna cuyo valor se obtiene mediante una expresión. | Cálculo de importes de venta y costos de inventario. |
| Procedimiento almacenado | Conjunto de instrucciones SQL almacenadas y ejecutables en la base de datos. | Registro de usuarios, clientes, entradas de inventario y aplicación de políticas de precios. |
| Vista | Objeto que representa el resultado de una consulta SQL. | Consulta de existencias, ventas, costos PEPS y políticas de precios. |
| Trigger | Objeto que ejecuta instrucciones automáticamente ante determinados eventos de la base de datos. | Auditoría de operaciones sobre usuarios y ventas. |
| Cursor | Mecanismo que permite recorrer individualmente las filas de un conjunto de resultados. | Aplicación de políticas de precios según los rangos de costo. |
| Transacción | Conjunto de operaciones que se ejecutan como una unidad de trabajo. | Reinicio controlado de los datos de inventario y ventas. |
| Rollback | Operación que revierte los cambios de una transacción. | Recuperación ante errores durante el reinicio de datos. |

## Inventario y gestión comercial

| Término | Definición | Aplicación en el proyecto |
| --- | --- | --- |
| Inventario por lotes | Organización de existencias según sus respectivas entradas de inventario. | Identificación de cantidades, fechas y costos de adquisición. |
| Stock disponible | Cantidad de unidades disponibles en el inventario. | Seguimiento de las existencias restantes de cada lote. |
| Stock mínimo | Cantidad de referencia establecida para el control de existencias. | Parámetro registrado en el catálogo de productos. |
| PEPS/FIFO | Método que asigna primero las unidades correspondientes a las entradas más antiguas. | Valoración de salidas mediante el procedimiento `AplicarPEPS_DetalleVenta`. |
| Costo unitario | Costo correspondiente a una unidad de producto. | Valoración de las unidades consumidas de cada lote. |
| Costo de venta | Costo asociado a las unidades vendidas. | Cálculo del costo total de los productos mediante PEPS. |
| Tipo de cambio | Relación de valor entre dos monedas. | Conversión de costos de compra de dólares a soles. |
| Política de precios | Regla utilizada para establecer precios de venta según determinados criterios. | Aplicación de porcentajes sobre rangos de costo de compra. |
| Recargo sobre el costo | Porcentaje añadido al costo de compra para determinar el precio de venta. | Cálculo del precio mediante los porcentajes registrados en `PoliticaPrecios`. |

## Seguridad y auditoría

| Término | Definición | Aplicación en el proyecto |
| --- | --- | --- |
| Rol | Clasificación que representa las responsabilidades de un usuario. | Organización de perfiles mediante la tabla `Roles`. |
| Hash | Resultado de una función que transforma datos en un valor de longitud fija. | Transformación de contraseñas mediante SHA-256 en el entorno académico. |
| Auditoría | Registro de operaciones relevantes sobre los datos. | Seguimiento de operaciones mediante `AuditoriaUsuarios` y `AuditoriaVentas`. |
| Contexto de sesión | Información asociada a una conexión de SQL Server. | Identificación del administrador, dirección IP y autorización del reinicio de datos mediante `SESSION_CONTEXT`. |

## Organización y validación

| Término | Definición | Aplicación en el proyecto |
| --- | --- | --- |
| Script modular | Archivo SQL que implementa una parte específica de la base de datos. | Organización de la implementación mediante scripts numerados. |
| Script consolidado | Archivo SQL que reúne los módulos de implementación. | Instalación mediante `codigo-fuente-gestion-comercial-db.sql`. |
| Consulta de validación | Consulta utilizada para comprobar estructuras, registros o resultados. | Verificación de los módulos mediante `07-consultas-validacion.sql`. |
| Datos de prueba | Información utilizada para comprobar operaciones y resultados. | Ejecución de escenarios académicos con datos ficticios. |

## Documentación

- [Gestión Comercial DB](README.md).
