<!-- Plantilla: CDP-G01 | Versión: 1.0.0 -->

# Glosario — ComidaPerucha BD Backend

Referencia de los términos técnicos utilizados en el proyecto, sus definiciones y su aplicación en la implementación.

## Bases de datos distribuidas

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Base de datos central | Base de datos que concentra información compartida y coordina el acceso a datos distribuidos. | `comidaperucha_central_db` administra los datos maestros y las vistas consolidadas. | [1] |
| Base de datos distribuida | Conjunto de datos relacionados que se almacenan en diferentes ubicaciones y pueden consultarse de manera integrada. | Arquitectura compuesta por una base central y cuatro bases nodo conectadas mediante FDW. | [1] |
| Foreign Data Wrapper (FDW) | Mecanismo que permite acceder a fuentes de datos externas mediante objetos de PostgreSQL. | `postgres_fdw` permite consultar información operativa de los cuatro nodos. | [1] |
| Fragmentación horizontal | Distribución de los registros de una relación en diferentes subconjuntos de filas. | Separación de pedidos, pagos e inventario según el local al que pertenecen. | [1] |
| Nodo | Componente de una arquitectura distribuida que administra o proporciona acceso a una parte de los datos. | Bases de datos Aula Central, Cocina Norte, Cocina Sur y Cocina Este. | [1] |
| Servidor foráneo | Objeto que contiene la configuración necesaria para establecer una conexión con una fuente de datos externa. | `srv_aula_central`, `srv_cocina_norte`, `srv_cocina_sur` y `srv_cocina_este`. | [1] |
| Tabla foránea | Objeto relacional que permite acceder a datos almacenados en una fuente externa. | Objetos importados mediante `IMPORT FOREIGN SCHEMA` desde las bases nodo. | [1] |
| User Mapping | Configuración que relaciona un usuario local de PostgreSQL con sus credenciales de acceso a un servidor foráneo. | Conexiones configuradas en `12_distributed_fdw_central.sql`. | [1] |
| Vista distribuida | Consulta almacenada que integra información procedente de diferentes fuentes de datos. | `vw_dist_stock_global` y `vw_dist_ventas_diarias_global`, entre otras vistas de consolidación. | [1] |

## Administración y seguridad de datos

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Función almacenada | Conjunto de instrucciones definido en la base de datos que puede recibir parámetros y devolver resultados. | `validar_stock`, `registrar_pedido_simple` y `registrar_pago`. | [1] |
| Índice | Estructura que facilita la localización de registros y puede mejorar el rendimiento de determinadas consultas. | Índices sobre productos, categorías, usuarios y tablas operativas. | [1] |
| Privilegio | Permiso que autoriza a un usuario o rol a ejecutar determinadas operaciones sobre un objeto. | Instrucciones `GRANT` y `REVOKE` para controlar el acceso a tablas y vistas. | [1] |
| Respaldo y restauración | Procesos de conservación y recuperación de información de una base de datos. | Procedimientos documentados mediante `pg_dump` y `pg_restore`. | [1] |
| Rol | Identidad de PostgreSQL a la que pueden asignarse privilegios y capacidad de conexión. | `comidaperucha_fdw_user` y `comidaperucha_app_user`. | [1] |
| Transacción | Unidad lógica de trabajo cuyas operaciones se confirman o revierten como un conjunto. | Operaciones de registro de pedidos y actualización de inventario mediante funciones SQL. | [1] |

## Integración mediante API REST

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| API REST | Interfaz de comunicación basada en principios REST que permite acceder a recursos mediante operaciones HTTP. | Servicios de consulta de catálogos y reportes desarrollados con Spring Boot. | [2] |
| CORS (Cross-Origin Resource Sharing) | Mecanismo basado en encabezados HTTP que permite controlar el acceso a recursos desde orígenes diferentes. | `WebConfig` configura los orígenes permitidos para el frontend. | [2] |
| Endpoint | Punto de acceso de una API identificado mediante una ruta y una operación HTTP. | `GET /api/productos` y `GET /api/reportes/stock-global`. | [2] |
| JPA (Jakarta Persistence API) | Especificación de Java para gestionar la persistencia y el mapeo de objetos a estructuras relacionales. | Entidades `Producto`, `Categoria`, `Local` y `Promocion`. | [3] |
| Repositorio | Componente que encapsula las operaciones de acceso a datos. | Interfaces basadas en `JpaRepository` y repositorios de reportes mediante `EntityManager`. | [3] |

## Bases de datos documentales

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Agregación | Procesamiento de documentos mediante operaciones que permiten agrupar, transformar y resumir información. | Uso de `aggregate()`, `$group` y `$sum` para consultar el inventario por local. | [4] |
| BSON (Binary JSON) | Formato binario utilizado por MongoDB para representar documentos y sus tipos de datos. | Almacenamiento interno de los documentos importados desde PostgreSQL. | [4] |
| Colección | Agrupación de documentos dentro de una base de datos MongoDB. | `productos_catalogo`, `inventario_distribuido` y las demás colecciones de consulta. | [4] |
| Documento | Unidad de almacenamiento compuesta por campos y valores, que puede contener estructuras anidadas. | Representación de productos con categorías e inventarios con información del local. | [4] |
| NoSQL | Categoría de sistemas de almacenamiento que utilizan modelos de datos diferentes del modelo relacional tradicional. | MongoDB como componente documental complementario de PostgreSQL. | [4] |

## Procesamiento analítico de datos

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Apache Spark | Motor de procesamiento de datos que permite ejecutar operaciones analíticas sobre conjuntos de información. | Procesamiento de ventas consolidadas mediante el script `comidaperucha_kpis_spark.py`. | [5] |
| DataFrame | Conjunto de datos estructurados en columnas identificadas por nombre. | Lectura y procesamiento del archivo `ventas_diarias_global.csv`. | [5] |
| Procesamiento batch | Procesamiento de un conjunto delimitado de datos mediante una ejecución por lotes. | Generación de reportes comerciales a partir de archivos CSV exportados. | [5] |
| PySpark | Interfaz de programación de Apache Spark para el lenguaje Python. | Implementación de agrupaciones, sumatorias y cálculos de indicadores comerciales. | [5] |

## Referencias

1. PostgreSQL Global Development Group. (s. f.). _PostgreSQL 18 Documentation_. https://www.postgresql.org/docs/18/
2. Spring. (s. f.). _Spring Web MVC_. Spring Framework 7.0 Reference Documentation. https://docs.spring.io/spring-framework/reference/7.0/web/webmvc.html
3. Spring. (s. f.). _Spring Data JPA 4.0 Reference Documentation_. https://docs.spring.io/spring-data/jpa/reference/4.0/
4. MongoDB. (s. f.). _MongoDB Database Manual_. https://www.mongodb.com/docs/manual/
5. Apache Software Foundation. (s. f.). _Spark SQL, DataFrames and Datasets Guide_. Apache Spark 3.5.1. https://spark.apache.org/docs/3.5.1/sql-programming-guide.html

## Documentación

- [ComidaPerucha BD Backend](README.md).
