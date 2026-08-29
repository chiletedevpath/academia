# ComidaPerucha BD Backend

Backend académico para el sistema demostrativo ComidaPerucha, desarrollado como parte del curso **Base de Datos II** de la UTP. Reúne una API Spring Boot y evidencia de integración con PostgreSQL distribuido, MongoDB y Apache Spark.

## Contexto académico

- Institución: UTP
- Ciclo: 05
- Curso: Base de Datos II
- Tipo: Proyecto académico
- Área: bases de datos, backend e integración de datos

## Objetivo

Este proyecto se desarrolló para aplicar conceptos de bases de datos, backend y consultas orientadas a reportes dentro de un caso académico inspirado en la gestión de locales, productos, categorías y ventas.

El objetivo principal es demostrar la integración entre una API backend y una base de datos PostgreSQL preparada con scripts, vistas, funciones y consultas de validación.

## Tecnologías y conceptos aplicados

- Java 17
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- Spring Validation
- PostgreSQL
- Lombok
- Maven Wrapper
- SQL
- postgres_fdw
- MongoDB en Docker como capa documental NoSQL
- Apache Spark en Docker para procesamiento Big Data batch

## Arquitectura y estructura

```txt
comidaperucha-bd-backend/
|-- backend-api/
|   `-- comidaperucha-backend-api/
|       |-- src/
|       |-- pom.xml
|       |-- mvnw
|       `-- mvnw.cmd
|-- comidaperucha_central_db/
|   |-- docs/
|   `-- scripts/
|-- bigdata-spark/
|   |-- data/
|   |-- output/
|   `-- scripts/
|-- .gitignore
`-- README.md
```

## Funcionalidades principales

- Consulta de estado del backend.
- Listado de categorias.
- Listado de locales.
- Listado y busqueda de productos.
- Listado de promociones.
- Reportes de stock global.
- Reportes de ventas diarias.
- Reportes de productos mas vendidos.
- Reportes de pagos.
- Reportes de ticket promedio.
- Resumen ejecutivo para consulta general.

## Endpoints principales

| Modulo | Metodo | Ruta |
|---|---|---|
| Health | GET | `/api/health` |
| Readiness | GET | `/api/health/readiness` |
| Categorias | GET | `/api/categorias` |
| Locales | GET | `/api/locales` |
| Productos | GET | `/api/productos` |
| Productos | GET | `/api/productos/{id}` |
| Promociones | GET | `/api/promociones` |
| Reportes | GET | `/api/reportes/stock-global` |
| Reportes | GET | `/api/reportes/ventas-diarias` |
| Reportes | GET | `/api/reportes/productos-mas-vendidos` |
| Reportes | GET | `/api/reportes/resumen-pagos` |
| Reportes | GET | `/api/reportes/ticket-promedio` |
| Reportes | GET | `/api/reportes/resumen-ejecutivo` |

`/api/health` confirma que el proceso está activo. `/api/health/readiness` comprueba además la conexión con la base de datos y responde `503 Service Unavailable` cuando la fuente no está disponible.

## Ejemplos de respuesta

Producto consultado correctamente:

```json
{
  "productoId": 1,
  "categoriaId": 2,
  "nombre": "Lomo saltado",
  "descripcion": "Plato demostrativo",
  "precio": 32.90,
  "imagenUrl": "/assets/productos/lomo-saltado.webp",
  "destacado": true,
  "estado": true
}
```

Recurso inexistente:

```json
{
  "timestamp": "2026-08-21T19:53:00",
  "status": 404,
  "error": "Not Found",
  "message": "No se encontró el producto con ID: 99",
  "path": "/api/productos/99"
}
```

Base de datos no disponible:

```json
{
  "timestamp": "2026-08-21T19:53:00",
  "status": 503,
  "error": "Service Unavailable",
  "message": "La fuente de datos no está disponible temporalmente.",
  "path": "/api/productos"
}
```

## Variables de entorno

```env
PORT=8080
DB_URL=jdbc:postgresql://localhost:5432/comidaperucha_central_db
DB_USERNAME=comidaperucha_app_user
DB_PASSWORD=REEMPLAZAR_SOLO_EN_LOCAL
APP_CORS_ALLOWED_ORIGINS=http://localhost:5173,http://127.0.0.1:5173
JPA_SHOW_SQL=false
```

La aplicacion usa `ddl-auto=none`, por lo que la estructura de base de datos debe estar creada antes de iniciar el backend.

## Alcance del despliegue

El proyecto tiene dos alcances tecnicos:

| Alcance | Entorno | Proposito |
|---|---|---|
| BD II completa | Local | Demostrar PostgreSQL central, nodos, `postgres_fdw`, vistas distribuidas, MongoDB y Spark |
| Demo frontend | Render + Neon | Exponer catalogos centrales para integracion web |

En Render/Neon se usa una base central simplificada para el frontend. Por eso los endpoints de catalogo (`/api/productos`, `/api/categorias`, `/api/locales`, `/api/promociones`) son los endpoints recomendados para la demo publica.

Los endpoints `/api/reportes/**` dependen de vistas distribuidas (`vw_dist_*`) y vistas JSON (`vw_mongo_*`). Esos endpoints forman parte de la evidencia BD II local, porque requieren las bases nodo y la configuracion FDW.

Variables usadas en Render:

```env
DB_URL=jdbc:postgresql://<host-neon>/<database>?sslmode=require&channel_binding=require
DB_USERNAME=comidaperucha_app_user
DB_PASSWORD=<password-configurado-en-neon>
APP_CORS_ALLOWED_ORIGINS=https://<frontend-desplegado>
JPA_SHOW_SQL=false
```

## Ejecución local

Desde la raiz del repositorio:

```powershell
cd backend-api\comidaperucha-backend-api
.\mvnw.cmd spring-boot:run
```

Si el Maven Wrapper de Windows no inicia correctamente en una ruta con espacios, ejecutar:

```powershell
$env:MVNW_VERBOSE="true"
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

En Git Bash o sistemas Unix:

```bash
cd backend-api/comidaperucha-backend-api
./mvnw spring-boot:run
```

## Base de datos

Los scripts SQL se encuentran en:

```txt
comidaperucha_central_db/scripts/
```

Documentacion de soporte:

```txt
comidaperucha_central_db/docs/
```

Documentos principales:

| Documento | Uso |
|---|---|
| `comidaperucha_central_db/docs/17_backup_restore_instructions.md` | Guia de backup y restauracion |
| `comidaperucha_central_db/docs/20_mongodb_import_instructions.md` | Guia de implementacion NoSQL con MongoDB |
| `comidaperucha_central_db/docs/21_run_order_final.md` | Orden final de ejecucion de scripts |
| `comidaperucha_central_db/docs/22_project_validation_checklist.md` | Checklist final de validacion tecnica |

## Validación académica

El repositorio incluye scripts de sustentación, un orden final de ejecución y un checklist técnico. El flujo completo fue validado el 29 de agosto de 2026 en contenedores aislados con PostgreSQL 18, MongoDB 7 y Apache Spark 3.5.1.

La ejecución comprobó la creación de la base central y cuatro nodos, las funciones de pedidos, pagos e inventario, la consolidación con `postgres_fdw`, la exportación documental, la importación e indexación en MongoDB y el procesamiento batch con Spark. Con los datos ampliados se obtuvieron 120 productos, 120 clientes, 480 registros de inventario, 208 pedidos válidos, S/ 8,168.00 en ventas y un ticket promedio global de S/ 39.27.

## Scripts para sustentación

Estos scripts estan preparados para ejecutar consultas durante la exposicion del proyecto.

### PostgreSQL

Ejecutar desde la raiz del proyecto:

```powershell
psql -U postgres -h localhost -p 5432 -d comidaperucha_central_db -f "comidaperucha_central_db/scripts/26_demo_sustentacion_postgresql.sql"
```

Este script demuestra: base central, nodos, datos maestros, indices, seguridad, FDW, vistas distribuidas, vistas JSON para MongoDB y fuente de datos para Spark.

### MongoDB instalado localmente

Ejecutar desde la raiz del proyecto:

```powershell
mongosh "mongodb://localhost:27017" mongodb/scripts/demo_sustentacion_mongodb.js
```

Este script demuestra: colecciones NoSQL, documentos JSON, campos anidados, consultas `find`, agregacion `aggregate`, resumen ejecutivo e indices de MongoDB.

Si PowerShell no reconoce `mongosh`, instalar MongoDB Shell o ejecutar el contenido de `mongodb/scripts/demo_sustentacion_mongodb.js` desde MongoDB Compass usando un Playground conectado a `mongodb://localhost:27017`.

Los archivos `.local.sql`, `.env*`, backups, dumps y exportaciones `.jsonl` no se versionan porque pueden contener configuracion local, datos sensibles o evidencias generadas del entorno.

## Estado actual

| Punto | Estado |
|---|---|
| Backend Spring Boot | Implementado |
| Conexion PostgreSQL | Configurada por variables de entorno |
| Scripts SQL | Incluidos |
| Orden final de ejecucion | Documentado en `21_run_order_final.md` |
| Checklist tecnico | Documentado en `22_project_validation_checklist.md` |
| Seguridad de usuario app | Implementada con `comidaperucha_app_user` |
| Capa NoSQL MongoDB | Implementada como read model documental con Docker, JSONL e indices |
| Integracion Big Data Spark | Implementada con job batch en `bigdata-spark/` |
| Datos de volumen | Implementados como scripts opcionales para ampliar clientes, productos y operacion por nodo |
| Endpoints principales | Implementados |
| Despliegue Render + Neon | Implementado para demo central de frontend |
| Liveness y readiness | Implementados |
| Manejo explícito de indisponibilidad | Implementado con respuesta 503 |
| Pruebas reproducibles con H2 | 10 pruebas aprobadas |
| Ejemplos de respuesta | Documentados |
| Validacion completa en entorno limpio | Verificada con PostgreSQL 18, MongoDB 7 y Spark 3.5.1 en Docker |

## Aprendizajes aplicados

- Diseno de API REST con Spring Boot.
- Uso de PostgreSQL como motor relacional.
- Separacion entre controlador, servicio y repositorio.
- Uso de DTO para respuestas de reportes.
- Preparacion de scripts SQL para estructura, datos y consultas.
- Consolidacion distribuida mediante `postgres_fdw`.
- Implementacion de una capa documental MongoDB alimentada desde vistas JSON.
- Procesamiento batch con Apache Spark sobre datos exportados desde PostgreSQL.
- Preparacion de datos ampliados para validar consultas, NoSQL y Spark con mayor volumen.
- Separacion de usuarios administrativos, FDW y aplicacion.
- Manejo de configuracion mediante variables de entorno.

## Fuera de alcance

- Operación comercial real.
- Procesamiento de pagos o pedidos productivos.
- Disponibilidad garantizada de los servicios externos de demostración.
- Presentar la demo central de Render y Neon como equivalente al escenario distribuido completo de BD II.

## Mejoras futuras

- Automatizar el checklist integral para reducir la intervención manual en futuras validaciones.
- Incorporar evidencias visuales de la sustentación cuando el curso o la presentación pública las requieran.

## Relación con Chilete DevPath

Este proyecto forma parte del registro académico de Chilete DevPath:

- [academia](https://github.com/chiletedevpath/academia)
- [Ruta de Bases de datos en aprendizaje](https://github.com/chiletedevpath/aprendizaje/tree/main/06-bases-de-datos)
- [Web de Chilete DevPath](https://chiletedevpath.com/)

Se conserva como evidencia de Base de Datos II: la demo pública complementa la sustentación, pero no reemplaza el escenario distribuido local ni convierte el trabajo en un producto comercial.
