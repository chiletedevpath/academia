# UTP ComidaPerucha BD Backend

Backend academico para el sistema ComidaPerucha, desarrollado como parte del curso Base de Datos II en la UTP.

## Autor

- Chilete DevPath
- Estudiante de Ingenieria de Sistemas e Informatica

## Contexto academico

- Institucion: UTP
- Ciclo: 05
- Curso: Base de Datos II
- Tipo: Proyecto academico

## Por que se hizo

Este proyecto se desarrollo para aplicar conceptos de base de datos, backend y consultas orientadas a reportes dentro de un caso academico inspirado en la gestion de locales, productos, categorias y ventas.

El objetivo principal es demostrar la integracion entre una API backend y una base de datos PostgreSQL preparada con scripts, vistas, funciones y consultas de validacion.

## Tecnologias usadas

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

## Que contiene el repositorio

```txt
utp-comidaperucha-bd-backend/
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

## Ejecucion local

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

## Scripts para sustentacion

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

## Estado del proyecto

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
| Ejemplos de request/response | Pendiente |
| Validacion completa en entorno limpio | Pendiente |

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

## Pendientes

- Agregar ejemplos de respuesta por endpoint.
- Agregar capturas o evidencias si el curso lo solicita.
- Ejecutar la validacion completa en un entorno limpio.
- Documentar capturas finales de la ejecucion Spark si el informe las requiere.
- Confirmar integrantes y rol de cada participante, si aplica.

## Relacion con Chilete DevPath

Este proyecto forma parte del registro academico de Chilete DevPath:

- [academia](https://github.com/chiletedevpath/academia)
- [aprendizaje](https://github.com/chiletedevpath/aprendizaje)
- [chiletedevpath](https://github.com/chiletedevpath/chiletedevpath)
