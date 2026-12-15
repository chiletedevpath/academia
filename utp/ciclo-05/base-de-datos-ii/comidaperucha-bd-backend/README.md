<!-- Plantilla: CDP-R03 | Versión: 1.2.0 -->

# ComidaPerucha BD Backend

Sistema académico de gestión de pedidos, ventas e inventario basado en una arquitectura de bases de datos distribuidas con PostgreSQL. Integra una API REST desarrollada con Spring Boot, una capa documental en MongoDB y procesamiento analítico mediante Apache Spark.

Forma parte de la colección de proyectos UTP de Chilete DevPath.

## Funcionalidades

- Administración centralizada de datos maestros y catálogos.
- Distribución de datos operativos entre cuatro bases nodo.
- Registro de pedidos, pagos y movimientos de inventario mediante funciones SQL.
- Consolidación de información distribuida mediante `postgres_fdw`.
- Consulta de categorías, productos, locales y promociones mediante API REST.
- Generación de reportes de inventario, ventas, pagos y ticket promedio.
- Exportación de información relacional hacia MongoDB.
- Procesamiento batch de indicadores comerciales mediante Apache Spark.
- Administración de usuarios y permisos de acceso a PostgreSQL.
- Respaldo y restauración de bases de datos.

## Arquitectura del sistema

La arquitectura está compuesta por una base central que administra los datos maestros y cuatro bases nodo que almacenan la información operativa de cada local.

La comunicación entre la base central y los nodos se realiza mediante `postgres_fdw`, permitiendo consultar y consolidar información distribuida sin replicar las tablas operativas en la base central.

```mermaid
flowchart TD
    WEB[Frontend ComidaPerucha]
    API[API REST - Spring Boot]
    CENTRAL[(PostgreSQL central)]

    WEB --> API
    API --> CENTRAL

    CENTRAL -->|FDW| N1[(Aula Central)]
    CENTRAL -->|FDW| N2[(Cocina Norte)]
    CENTRAL -->|FDW| N3[(Cocina Sur)]
    CENTRAL -->|FDW| N4[(Cocina Este)]

    CENTRAL -->|JSONL| MONGO[(MongoDB)]
    CENTRAL -->|CSV| SPARK[Apache Spark]
    SPARK --> KPI[Indicadores comerciales]
```

### Arquitectura del backend

La API utiliza una organización por capas que separa las solicitudes HTTP, la lógica de aplicación y el acceso a datos.

| Capa         | Responsabilidad                                    |
| ------------ | -------------------------------------------------- |
| `controller` | Exposición de endpoints REST.                      |
| `service`    | Coordinación de operaciones de consulta.           |
| `repository` | Acceso a datos mediante JPA y consultas SQL.       |
| `entity`     | Representación de entidades del modelo relacional. |
| `dto`        | Transferencia de resultados de reportes.           |
| `exception`  | Manejo centralizado de excepciones.                |
| `config`     | Configuración de comunicación mediante CORS.       |

MongoDB y Apache Spark funcionan como componentes complementarios y no constituyen dependencias directas de la API.

## Estructura del proyecto

```text
comidaperucha-bd-backend/
├── GLOSARIO.md
├── backend-api/
│   └── comidaperucha-backend-api/
│       ├── .dockerignore
│       ├── .mvn/
│       ├── src/
│       │   ├── main/
│       │   └── test/
│       ├── Dockerfile
│       ├── mvnw
│       ├── mvnw.cmd
│       └── pom.xml
├── comidaperucha_central_db/
│   ├── docs/
│   └── scripts/
├── mongodb/
│   └── scripts/
├── bigdata-spark/
│   ├── data/
│   ├── output/
│   ├── scripts/
│   └── README.md
├── .gitignore
└── README.md
```

| Componente | Descripción |
| --- | --- |
| `backend-api/` | Código fuente, configuración y pruebas de la API REST. |
| `comidaperucha_central_db/` | Scripts SQL de estructura, datos, seguridad, distribución y validación. |
| `mongodb/` | Consultas y demostración de la capa documental. |
| `bigdata-spark/` | Procesamiento analítico de ventas y generación de indicadores. |

## Tecnologías y recursos

| Tecnología       | Versión o referencia       | Responsabilidad                             |
| ---------------- | -------------------------- | ------------------------------------------- |
| Java             | 17                         | Desarrollo del backend.                     |
| Spring Boot      | 4.0.6                      | Configuración y ejecución de la aplicación. |
| Spring Web MVC   | Gestionada por Spring Boot | Servicios REST.                             |
| Spring Data JPA  | Gestionada por Spring Boot | Acceso a datos relacionales.                |
| PostgreSQL       | 18                         | Persistencia central y distribuida.         |
| `postgres_fdw`   | Extensión de PostgreSQL    | Acceso a datos de bases nodo.               |
| Maven            | 3.9.16                     | Gestión de dependencias y compilación.      |
| Lombok           | Gestionada por Maven       | Generación de código auxiliar.              |
| H2               | Dependencia de pruebas     | Base de datos en memoria.                   |
| MongoDB          | 7                          | Almacenamiento documental.                  |
| Apache Spark     | 3.5.1                      | Procesamiento batch de datos.               |
| Python / PySpark | Entorno Spark              | Agregaciones e indicadores comerciales.     |
| Docker           | Contenedores               | Ejecución aislada de componentes.           |

Las versiones de PostgreSQL, MongoDB y Spark corresponden al entorno de validación documentado durante el desarrollo del proyecto.

## Modelo de datos

### Base central

La base `comidaperucha_central_db` administra los datos maestros del sistema.

| Tabla                | Responsabilidad                             |
| -------------------- | ------------------------------------------- |
| `roles`              | Perfiles de usuario del modelo.             |
| `usuarios`           | Información de usuarios.                    |
| `clientes`           | Datos de clientes.                          |
| `categorias`         | Clasificación de productos.                 |
| `productos`          | Catálogo de productos.                      |
| `locales`            | Identificación de establecimientos y nodos. |
| `promociones`        | Información promocional.                    |
| `promocion_producto` | Relación entre promociones y productos.     |
| `metodos_pago`       | Catálogo de métodos de pago.                |

### Bases nodo

| Base de datos                        | Nodo         |
| ------------------------------------ | ------------ |
| `comidaperucha_nodo_aula_central_db` | Aula Central |
| `comidaperucha_nodo_cocina_norte_db` | Cocina Norte |
| `comidaperucha_nodo_cocina_sur_db`   | Cocina Sur   |
| `comidaperucha_nodo_cocina_este_db`  | Cocina Este  |

Cada base nodo contiene la misma estructura de tablas operativas.

| Tabla                    | Responsabilidad                             |
| ------------------------ | ------------------------------------------- |
| `inventario`             | Existencias de productos.                   |
| `pedidos`                | Registro de pedidos por local.              |
| `pedido_detalle`         | Productos y cantidades asociados a pedidos. |
| `pagos`                  | Registro de operaciones de pago.            |
| `movimientos_inventario` | Entradas y salidas de existencias.          |

Las operaciones se gestionan mediante funciones SQL y la información se consolida desde la base central utilizando tablas foráneas y vistas distribuidas.

### Capa documental

La base `comidaperucha_nosql_db` contiene seis colecciones:

- `productos_catalogo`
- `inventario_distribuido`
- `ventas_por_local`
- `productos_mas_vendidos`
- `resumen_pagos`
- `resumen_ejecutivo_distribuido`

Los documentos se generan mediante vistas JSON de PostgreSQL, se exportan como archivos JSONL y se importan en MongoDB.

### Procesamiento analítico

Apache Spark procesa los datos exportados desde la vista `vw_dist_ventas_diarias_global`.

El script `comidaperucha_kpis_spark.py` genera tres conjuntos de resultados:

| Resultado          | Información                                        |
| ------------------ | -------------------------------------------------- |
| `ventas_por_local` | Cantidad de pedidos e importe de ventas por local. |
| `ventas_por_fecha` | Cantidad de pedidos e importe de ventas por fecha. |
| `kpis_globales`    | Total de pedidos, ventas y ticket promedio global. |

Los archivos de entrada y los resultados se generan localmente en formato CSV.

## Requisitos

### Backend

- JDK 17.
- PostgreSQL con la estructura y los datos previamente inicializados.
- Maven Wrapper incluido en el proyecto.
- Conexión a Internet para descargar dependencias cuando no estén disponibles localmente.

### Entorno distribuido

- PostgreSQL con soporte para `postgres_fdw`.
- Cliente `psql`.
- Usuario administrador autorizado para inicializar las bases de datos.
- Docker para ejecutar MongoDB y Apache Spark en contenedores.

## Configuración del entorno

La configuración de la API se encuentra en `src/main/resources/application.properties`, dentro del módulo backend.

| Variable | Finalidad | Obligatoria | Valor predeterminado o ejemplo |
| --- | --- | --- | --- |
| `PORT` | Puerto HTTP. | No | `8080` |
| `DB_URL` | Conexión JDBC. | No | `jdbc:postgresql://localhost:5432/comidaperucha_central_db` |
| `DB_USERNAME` | Usuario PostgreSQL. | No | `comidaperucha_app_user` |
| `DB_PASSWORD` | Contraseña PostgreSQL. | Sí | Contraseña configurada localmente. |
| `APP_CORS_ALLOWED_ORIGINS` | Orígenes web permitidos. | No | `http://localhost:*,http://127.0.0.1:*` |
| `JPA_SHOW_SQL` | Visualización de consultas SQL. | No | `false` |

La aplicación utiliza `spring.jpa.hibernate.ddl-auto=none`, por lo que la estructura PostgreSQL debe existir antes de iniciar el backend.

## Instalación y ejecución

### 1. Inicializar las bases de datos

Los scripts SQL se encuentran en:

```text
comidaperucha_central_db/scripts/
```

Seguir el [orden de ejecución de scripts](comidaperucha_central_db/docs/21_run_order_final.md), que establece las dependencias y las bases de datos correspondientes a cada archivo.

Los scripts que requieren credenciales deben ejecutarse mediante copias locales excluidas del repositorio.

### 2. Configurar las variables de entorno

En PowerShell:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/comidaperucha_central_db"
$env:DB_USERNAME = "comidaperucha_app_user"
$env:DB_PASSWORD = "<contraseña-local>"
$env:PORT = "8080"
$env:APP_CORS_ALLOWED_ORIGINS = "http://localhost:5173,http://127.0.0.1:5173"
$env:JPA_SHOW_SQL = "false"
```

Sustituir el marcador de contraseña por el valor configurado localmente.

### 3. Ejecutar el backend

Desde la raíz del proyecto, en PowerShell:

```powershell
cd backend-api/comidaperucha-backend-api

.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

En sistemas Unix:

```bash
cd backend-api/comidaperucha-backend-api

chmod +x mvnw
./mvnw clean test
./mvnw spring-boot:run
```

### 4. Comprobar la disponibilidad

Consultar las siguientes direcciones:

```text
http://localhost:8080/api/health
http://localhost:8080/api/health/readiness
http://localhost:8080/api/productos
```

### 5. Inicializar MongoDB

Seguir la [guía de implementación de MongoDB](comidaperucha_central_db/docs/20_mongodb_import_instructions.md) para exportar los documentos, importar las colecciones y crear sus índices.

### 6. Ejecutar Apache Spark

Seguir la [guía de procesamiento analítico](bigdata-spark/README.md) para exportar el dataset, ejecutar el job PySpark y consultar los indicadores generados.

## API e integraciones

URL base local: `http://localhost:8080/api`

### Estado y catálogos

| Método | Ruta                    | Finalidad                                  |
| ------ | ----------------------- | ------------------------------------------ |
| GET    | `/api/health`           | Estado del proceso.                        |
| GET    | `/api/health/readiness` | Disponibilidad de la conexión central.     |
| GET    | `/api/categorias`       | Listado de categorías.                     |
| GET    | `/api/locales`          | Listado de locales.                        |
| GET    | `/api/productos`        | Listado de productos.                      |
| GET    | `/api/productos/{id}`   | Consulta de un producto por identificador. |
| GET    | `/api/promociones`      | Listado de promociones.                    |

### Reportes distribuidos

| Método | Ruta                                   | Finalidad                              |
| ------ | -------------------------------------- | -------------------------------------- |
| GET    | `/api/reportes/stock-global`           | Existencias consolidadas.              |
| GET    | `/api/reportes/ventas-diarias`         | Ventas agrupadas por fecha y local.    |
| GET    | `/api/reportes/productos-mas-vendidos` | Productos con mayor volumen de ventas. |
| GET    | `/api/reportes/resumen-pagos`          | Resumen de operaciones de pago.        |
| GET    | `/api/reportes/ticket-promedio`        | Importe promedio por pedido.           |
| GET    | `/api/reportes/resumen-ejecutivo`      | Indicadores comerciales consolidados.  |

Todos los endpoints corresponden a operaciones de lectura y no requieren autenticación HTTP.

### Respuestas HTTP

| Código                      | Descripción                               |
| --------------------------- | ----------------------------------------- |
| `200 OK`                    | Solicitud ejecutada correctamente.        |
| `400 Bad Request`           | Parámetro de solicitud inválido.          |
| `404 Not Found`             | Recurso solicitado no encontrado.         |
| `503 Service Unavailable`   | Error de acceso a la fuente de datos.     |
| `500 Internal Server Error` | Error interno del servidor.               |
| `405 Method Not Allowed`    | Método HTTP no permitido para el recurso. |

El endpoint `/api/health/readiness` comprueba la conexión central mediante `SELECT 1`. No verifica individualmente la disponibilidad de los cuatro nodos.

## Seguridad

- Usuario `comidaperucha_fdw_user` para la consulta de datos distribuidos.
- Usuario `comidaperucha_app_user` para el acceso de lectura requerido por la API.
- Separación de permisos administrativos y de aplicación.
- Configuración de credenciales mediante variables de entorno y archivos locales.
- Configuración CORS para los orígenes autorizados.
- Manejo centralizado de errores HTTP.
- Exclusión del nombre interno de la base nodo en las respuestas JSON de locales.
- Exclusión de credenciales y archivos generados mediante `.gitignore`.

Los roles registrados en el modelo relacional no constituyen un mecanismo de autenticación ni autorización HTTP.

## Despliegue

El proyecto contempla dos entornos diferenciados.

| Entorno | Componentes | Alcance |
| --- | --- | --- |
| Local | PostgreSQL central, cuatro nodos, MongoDB, Spark y API REST. | Demostración académica integral. |
| Demostración web | Render y Neon PostgreSQL. | Consulta de catálogos centrales desde el frontend. |

El backend incluye un `Dockerfile` con etapas independientes de compilación y ejecución mediante Java 17.

Para la demostración web se utiliza una base central simplificada. Los reportes distribuidos requieren las vistas y los nodos configurados en el entorno académico local.

La disponibilidad de los servicios externos depende de la configuración y las condiciones de las plataformas utilizadas.

## Validación

Durante el desarrollo se documentó la validación integral del proyecto el 29 de agosto de 2026, utilizando PostgreSQL 18, MongoDB 7 y Apache Spark 3.5.1 en contenedores aislados.

| Comprobación                      | Resultado registrado             |
| --------------------------------- | -------------------------------- |
| Pruebas automatizadas del backend | 10 pruebas aprobadas.            |
| Arquitectura distribuida          | Una base central y cuatro nodos. |
| Funciones operativas SQL          | Pedidos, pagos e inventario.     |
| Consolidación FDW                 | Consultas y vistas distribuidas. |
| Integración MongoDB               | Seis colecciones.                |
| Procesamiento Spark               | Tres conjuntos de resultados.    |

### Indicadores obtenidos con datos ampliados

| Indicador               |   Resultado |
| ----------------------- | ----------: |
| Productos               |         120 |
| Clientes                |         120 |
| Registros de inventario |         480 |
| Pedidos válidos         |         208 |
| Ventas acumuladas       | S/ 8 168,00 |
| Ticket promedio global  |    S/ 39,27 |

Los resultados corresponden al conjunto de datos ampliados utilizado durante la validación académica.

## Demostración

El proyecto incluye scripts destinados a la sustentación de sus componentes.

### PostgreSQL

Desde la raíz del proyecto:

```powershell
psql -U postgres -h localhost -p 5432 -d comidaperucha_central_db -f "comidaperucha_central_db/scripts/26_demo_sustentacion_postgresql.sql"
```

### MongoDB

```powershell
mongosh "mongodb://localhost:27017" mongodb/scripts/demo_sustentacion_mongodb.js
```

La demostración de Apache Spark se encuentra documentada en su [guía de ejecución](bigdata-spark/README.md).

## Limitaciones

- El sistema tiene finalidad académica y no procesa operaciones comerciales reales.
- La API ofrece consultas; las operaciones de pedidos, pagos e inventario se realizan mediante funciones SQL.
- Las funciones operativas SQL representan escenarios demostrativos y no incorporan un control completo de pagos parciales, devoluciones, transiciones de estados y concurrencia.
- No incorpora autenticación ni autorización mediante HTTP.
- MongoDB utiliza exportaciones e importaciones de datos, sin sincronización automática en tiempo real.
- Apache Spark realiza procesamiento batch sobre archivos CSV.
- La demostración web no reproduce la arquitectura distribuida completa.
- Los respaldos, datasets y resultados generados se mantienen fuera del repositorio.

### Operaciones en los nodos

Las [funciones SQL de los nodos](comidaperucha_central_db/scripts/14_functions_nodos.sql) sirven para demostrar el registro de pedidos, pagos y movimientos de inventario. No implementan pagos parciales ni devoluciones.

- `validar_stock()` compara la cantidad solicitada con el stock disponible. No rechaza explícitamente cantidades negativas o nulas.
- `registrar_pedido_simple()` consulta el stock antes de descontarlo, sin bloquear previamente la fila. Dos pedidos concurrentes pueden superar la comprobación inicial; el esquema rechaza una actualización que deje `stock_actual` por debajo de cero.
- `registrar_pago()` marca el pedido como `PAGADO` cuando el pago es aprobado, sin comprobar si el importe cubre el total del pedido.
- `actualizar_estado_pedido()` valida que el estado solicitado esté entre los permitidos, pero no comprueba la transición desde el estado actual.
- `registrar_movimiento_inventario()` registra el movimiento sin modificar las existencias. Al registrar un pedido, el descuento de stock se hace por separado antes de registrar la salida.

## Documentación

- [Glosario técnico](GLOSARIO.md).
- [Respaldo y restauración](comidaperucha_central_db/docs/17_backup_restore_instructions.md).
- [Implementación de MongoDB](comidaperucha_central_db/docs/20_mongodb_import_instructions.md).
- [Orden de ejecución de scripts](comidaperucha_central_db/docs/21_run_order_final.md).
- [Lista de verificación técnica](comidaperucha_central_db/docs/22_project_validation_checklist.md).
- [Procesamiento analítico con Apache Spark](bigdata-spark/README.md).
- [Ruta de aprendizaje de bases de datos](https://github.com/chiletedevpath/aprendizaje/tree/main/06-bases-de-datos).

## Procedencia

Proyecto académico desarrollado durante el quinto ciclo de Ingeniería de Sistemas e Informática de la Universidad Tecnológica del Perú (UTP), en el curso Base de Datos II.

Los datos operativos se utilizan con fines demostrativos.
