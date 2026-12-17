# Query 21 — Orden final de ejecución del proyecto

## Proyecto

Sistema de Gestión de Pedidos, Ventas e Inventario para ComidaPerucha.

## Curso

Base de Datos II.

## Motor principal

PostgreSQL.

## Motor NoSQL implementado

MongoDB.

## Objetivo

Documentar el orden correcto de ejecución de todos los scripts del proyecto, indicando en qué base de datos debe ejecutarse cada archivo y cuáles son documentos técnicos que no se ejecutan en PostgreSQL.

---

## 1. Arquitectura general del proyecto

El proyecto trabaja con una arquitectura distribuida académica compuesta por una base central y cuatro bases nodo/local.

### Base central

```txt
comidaperucha_central_db
```

La base central almacena datos maestros, catálogos, usuarios, productos, clientes, locales, promociones, métodos de pago, vistas distribuidas consolidadas y vistas JSON exportables hacia MongoDB.

### Bases nodo/local

```txt
comidaperucha_nodo_aula_central_db
comidaperucha_nodo_cocina_norte_db
comidaperucha_nodo_cocina_sur_db
comidaperucha_nodo_cocina_este_db
```

Cada base nodo/local almacena datos operativos propios del local:

```txt
inventario
pedidos
pedido_detalle
pagos
movimientos_inventario
```

---

## 2. Consideraciones antes de ejecutar

En una instalación nueva, ejecutar `01_create_database.sql` desde la base `postgres`. Si alguna de las cinco bases ya existe, ejecutar únicamente las instrucciones `CREATE DATABASE` correspondientes a las bases faltantes.

```txt
comidaperucha_central_db
comidaperucha_nodo_aula_central_db
comidaperucha_nodo_cocina_norte_db
comidaperucha_nodo_cocina_sur_db
comidaperucha_nodo_cocina_este_db
```

También se debe tener acceso administrativo con el usuario `postgres` para crear roles, permisos y conexiones FDW.

---

## 3. Orden final de ejecución

| Orden | Archivo                                 | Base donde se ejecuta      | Tipo          |
| ----: | --------------------------------------- | -------------------------- | ------------- |
|     1 | `01_create_database.sql`                | `postgres`                 | SQL           |
|     2 | `02_schema_central.sql`                 | `comidaperucha_central_db` | SQL           |
|     3 | `03_indexes_central.sql`                | `comidaperucha_central_db` | SQL           |
|     4 | `04_schema_nodos.sql`                   | Cada base nodo/local       | SQL           |
|     5 | `05_indexes_nodos.sql`                  | Cada base nodo/local       | SQL           |
|     6 | `06_seed_central.sql`                   | `comidaperucha_central_db` | SQL           |
|     7 | `07_seed_nodos.sql`                     | Cada base nodo/local       | SQL           |
|     8 | `08_views_kpi_nodos.sql`                | Cada base nodo/local       | SQL           |
|     9 | `09_queries_tests_nodos.sql`            | Cada base nodo/local       | SQL           |
|    10 | `10_security_fdw_user.sql`              | `postgres`                 | SQL plantilla |
|    11 | `11_grants_fdw_nodos.sql`               | Cada base nodo/local       | SQL           |
|    12 | `12_distributed_fdw_central.sql`        | `comidaperucha_central_db` | SQL plantilla |
|    13 | `13_queries_tests_distributed.sql`      | `comidaperucha_central_db` | SQL           |
|    14 | `14_functions_nodos.sql`                | Cada base nodo/local       | SQL           |
|    15 | `15_queries_tests_functions_nodos.sql`  | Cada base nodo/local       | SQL           |
|    16 | `16_refresh_distributed_views_test.sql` | `comidaperucha_central_db` | SQL           |
|    17 | `17_backup_restore_instructions.md`     | No se ejecuta              | Documentación |
|    18 | `18_mongodb_export_preparation.sql`     | `comidaperucha_central_db` | SQL           |
|    19 | `19_mongodb_export_tests.sql`           | `comidaperucha_central_db` | SQL           |
|    20 | `20_mongodb_import_instructions.md`     | No se ejecuta              | Documentación |
|    21 | `21_run_order_final.md`                 | No se ejecuta              | Documentación |
|    22 | `22_project_validation_checklist.md`    | No se ejecuta              | Documentación |
|    23 | `23_security_app_user.sql`              | `comidaperucha_central_db` | SQL plantilla |
|    24 | `24_seed_volume_central.sql`            | `comidaperucha_central_db` | SQL opcional  |
|    25 | `25_seed_volume_nodos.sql`              | Cada base nodo/local       | SQL opcional  |
|    26 | `26_demo_sustentacion_postgresql.sql`   | `comidaperucha_central_db` | SQL demo      |

---

## 4. Detalle de ejecución por script

### 1. `01_create_database.sql`

Se ejecuta desde la base administrativa:

```txt
postgres
```

Crea la base central:

```txt
comidaperucha_central_db
```

También crea las cuatro bases nodo/local:

```txt
comidaperucha_nodo_aula_central_db
comidaperucha_nodo_cocina_norte_db
comidaperucha_nodo_cocina_sur_db
comidaperucha_nodo_cocina_este_db
```

Este script debe ejecutarse solo cuando las bases aún no existen. Si las bases ya fueron creadas previamente desde pgAdmin o mediante una ejecución anterior del script, no debe volver a ejecutarse directamente, porque `CREATE DATABASE` generará error al intentar crear bases existentes.

Después de ejecutar este script, se debe continuar con `02_schema_central.sql` en la base `comidaperucha_central_db`.

---

### 2. `02_schema_central.sql`

Se ejecuta en:

```txt
comidaperucha_central_db
```

Crea las tablas maestras de la base central:

```txt
roles
usuarios
clientes
categorias
productos
locales
promociones
promocion_producto
metodos_pago
```

Estas tablas representan los datos generales compartidos por todos los nodos.

---

### 3. `03_indexes_central.sql`

Se ejecuta en:

```txt
comidaperucha_central_db
```

Crea índices para optimizar búsquedas y consultas sobre las tablas maestras de la central.

Incluye índices para:

```txt
usuarios
clientes
productos
locales
promociones
promocion_producto
metodos_pago
```

---

### 4. `04_schema_nodos.sql`

Se ejecuta en cada base nodo/local:

```txt
comidaperucha_nodo_aula_central_db
comidaperucha_nodo_cocina_norte_db
comidaperucha_nodo_cocina_sur_db
comidaperucha_nodo_cocina_este_db
```

Crea las tablas operativas en cada nodo:

```txt
inventario
pedidos
pedido_detalle
pagos
movimientos_inventario
```

Los campos como `cliente_id`, `producto_id`, `local_id`, `usuario_id` y `metodo_pago_id` funcionan como referencias lógicas hacia la base central.

---

### 5. `05_indexes_nodos.sql`

Se ejecuta en cada base nodo/local.

Crea índices sobre las tablas operativas de cada nodo para mejorar consultas de:

```txt
inventario por producto
pedidos por fecha
pedidos por estado
pagos por método
movimientos de inventario
```

---

### 6. `06_seed_central.sql`

Se ejecuta en:

```txt
comidaperucha_central_db
```

Carga datos maestros:

```txt
roles
usuarios
clientes
categorias
productos
locales
metodos_pago
promociones
promocion_producto
```

Este script también registra la relación entre cada local y su base nodo mediante el campo `nombre_base_datos`.

---

### 7. `07_seed_nodos.sql`

Se ejecuta en cada base nodo/local.

Carga datos operativos:

```txt
inventario
pedidos
pedido_detalle
pagos
movimientos_inventario
```

El script detecta automáticamente la base actual usando `current_database()` y asigna el `local_id` correspondiente.

---

### 8. `08_views_kpi_nodos.sql`

Se ejecuta en cada base nodo/local.

Crea vistas KPI locales, entre ellas:

```txt
vw_ventas_diarias_nodo
vw_pedidos_por_estado_nodo
vw_productos_mas_vendidos_nodo
vw_resumen_pagos_nodo
vw_stock_por_producto_nodo
vw_movimientos_inventario_nodo
vw_ticket_promedio_nodo
vw_trazabilidad_pedido_nodo
```

Estas vistas permiten analizar el rendimiento operativo de cada local.

---

### 9. `09_queries_tests_nodos.sql`

Se ejecuta en cada base nodo/local.

Valida que cada nodo tenga datos consistentes:

```txt
inventario
pedidos
pedido_detalle
pagos
movimientos_inventario
```

También valida que no existan errores como:

```txt
stock negativo
pedidos sin detalle
pagos sin pedido
diferencias entre total de pedido y detalle
```

---

### 10. `10_security_fdw_user.sql`

Se ejecuta desde:

```txt
postgres
```

Este archivo es una plantilla segura para crear el usuario dedicado:

```txt
comidaperucha_fdw_user
```

Este usuario se usa para que la base central consulte los nodos mediante `postgres_fdw`.

Por seguridad, no se debe guardar la contraseña real en este archivo.

Para ejecución local se debe crear una copia:

```txt
10_security_fdw_user.local.sql
```

Ese archivo local sí contiene la contraseña real, pero no debe subirse a GitHub.

---

### 11. `11_grants_fdw_nodos.sql`

Se ejecuta en cada base nodo/local.

Otorga permisos mínimos de lectura al usuario:

```txt
comidaperucha_fdw_user
```

Permisos otorgados:

```txt
USAGE sobre schema public
SELECT sobre tablas operativas
SELECT sobre vistas KPI del nodo
```

Este usuario no tiene permisos de escritura, modificación ni administración.

---

### 12. `12_distributed_fdw_central.sql`

Se ejecuta en:

```txt
comidaperucha_central_db
```

Crea la conexión distribuida desde la central hacia los nodos usando:

```txt
postgres_fdw
```

Crea servidores FDW hacia:

```txt
comidaperucha_nodo_aula_central_db
comidaperucha_nodo_cocina_norte_db
comidaperucha_nodo_cocina_sur_db
comidaperucha_nodo_cocina_este_db
```

Importa vistas KPI de cada nodo y crea vistas globales consolidadas:

```txt
vw_dist_ventas_diarias_global
vw_dist_pedidos_por_estado_global
vw_dist_productos_mas_vendidos_global
vw_dist_stock_global
vw_dist_resumen_pagos_global
vw_dist_ticket_promedio_global
```

Por seguridad, el archivo oficial debe tener:

```txt
REEMPLAZAR_SOLO_EN_LOCAL
```

La contraseña real solo debe estar en:

```txt
12_distributed_fdw_central.local.sql
```

Si se vuelve a ejecutar este script sobre una instalación existente, deben regenerarse las vistas de exportación mediante el script 18 y restablecerse los permisos de aplicación mediante el script 23. La eliminación en cascada de los esquemas FDW puede afectar los objetos dependientes.

---

### 13. `13_queries_tests_distributed.sql`

Se ejecuta en:

```txt
comidaperucha_central_db
```

Valida la consolidación distribuida.

Permite comprobar:

```txt
ventas globales
stock global
productos más vendidos
pagos consolidados
ticket promedio
cantidad de nodos consolidados
```

---

### 14. `14_functions_nodos.sql`

Se ejecuta en cada base nodo/local.

Crea funciones operativas como:

```txt
validar_stock
registrar_movimiento_inventario
registrar_pedido_simple
actualizar_estado_pedido
registrar_pago
```

Estas funciones demuestran lógica transaccional dentro de cada nodo.

---

### 15. `15_queries_tests_functions_nodos.sql`

Se ejecuta en cada base nodo/local.

Este script modifica los datos del entorno al registrar un pedido y su pago. Debe ejecutarse únicamente en bases de prueba. Su ejecución repetida modifica los conteos, el stock y los indicadores comerciales.

Prueba las funciones creadas en el Query 14.

Valida que se pueda:

```txt
registrar un pedido
insertar detalle
descontar stock
registrar movimiento de inventario
registrar pago
actualizar pedido a PAGADO
```

---

### 16. `16_refresh_distributed_views_test.sql`

Se ejecuta en:

```txt
comidaperucha_central_db
```

Valida que la central pueda ver los nuevos pedidos registrados en los nodos después de ejecutar las funciones.

Este script confirma que la conexión FDW sigue reflejando datos actualizados.

---

### 17. `17_backup_restore_instructions.md`

No se ejecuta en PostgreSQL.

Es documentación técnica sobre backup y restauración.

Incluye instrucciones para respaldar:

```txt
comidaperucha_central_db
comidaperucha_nodo_aula_central_db
comidaperucha_nodo_cocina_norte_db
comidaperucha_nodo_cocina_sur_db
comidaperucha_nodo_cocina_este_db
```

También explica cómo restaurar bases y validar que la arquitectura distribuida continúe funcionando.

---

### 18. `18_mongodb_export_preparation.sql`

Se ejecuta en:

```txt
comidaperucha_central_db
```

Crea vistas JSON exportables hacia MongoDB:

```txt
vw_mongo_productos_catalogo
vw_mongo_inventario_distribuido
vw_mongo_ventas_por_local
vw_mongo_productos_mas_vendidos
vw_mongo_resumen_pagos
vw_mongo_resumen_ejecutivo_distribuido
```

Estas vistas transforman datos relacionales y distribuidos en documentos JSON.

---

### 19. `19_mongodb_export_tests.sql`

Se ejecuta en:

```txt
comidaperucha_central_db
```

Valida las vistas JSON creadas para MongoDB.

Comprueba:

```txt
documentos JSON generados
conteo de documentos por vista
ausencia de documentos nulos
salida exportable como texto JSON
```

---

### 20. `20_mongodb_import_instructions.md`

No se ejecuta en PostgreSQL.

Es documentación técnica para implementar la capa documental en MongoDB.

Incluye:

```txt
colecciones implementadas
comandos de exportación JSONL desde PostgreSQL
comandos mongoimport
consultas de validación en mongosh
índices sugeridos en MongoDB
```

---

### 21. `21_run_order_final.md`

No se ejecuta.

Este documento define el orden final de ejecución del proyecto y sirve como guía técnica general.

---

### 22. `22_project_validation_checklist.md`

No se ejecuta.

Este documento permite validar bases, tablas, datos, vistas, permisos, funciones, archivos sensibles y evidencias antes de presentar el proyecto.

---

### 23. `23_security_app_user.sql`

Se ejecuta en:

```txt
comidaperucha_central_db
```

Debe ejecutarse con un usuario administrador capaz de crear roles y otorgar permisos.

Crea el usuario dedicado:

```txt
comidaperucha_app_user
```

Este usuario se usa para que el backend Spring Boot consulte la base central sin conectarse como `postgres`.

Permisos otorgados:

```txt
CONNECT sobre comidaperucha_central_db
USAGE sobre schema public
SELECT sobre categorias, productos, locales y promociones
SELECT sobre las vistas distribuidas autorizadas en el script 23
SELECT sobre las vistas JSON autorizadas en el script 23
```

Por seguridad, el archivo oficial debe mantener:

```txt
REEMPLAZAR_SOLO_EN_LOCAL
```

La contraseña real solo debe estar en:

```txt
23_security_app_user.local.sql
```

Después de ejecutar este script, el backend debe usar:

```txt
DB_USERNAME=comidaperucha_app_user
DB_PASSWORD=REEMPLAZAR_SOLO_EN_LOCAL
```

---

### 24. `24_seed_volume_central.sql`

Se ejecuta en:

```txt
comidaperucha_central_db
```

Este script es opcional y sirve para pruebas de mayor volumen. Amplía los datos maestros sin modificar los datos iniciales:

```txt
clientes  de 30 a 120
productos de 20 a 120
```

Debe ejecutarse después de `06_seed_central.sql`. Sirve para probar consultas, vistas distribuidas, exportaciones NoSQL y procesamiento con Spark sobre un conjunto de datos más grande.

---

### 25. `25_seed_volume_nodos.sql`

Se ejecuta en cada base nodo/local:

```txt
comidaperucha_nodo_aula_central_db
comidaperucha_nodo_cocina_norte_db
comidaperucha_nodo_cocina_sur_db
comidaperucha_nodo_cocina_este_db
```

Este script es opcional y amplía los datos operativos por local:

```txt
inventario
pedidos
pedido_detalle
pagos
movimientos_inventario
```

Debe ejecutarse después de `07_seed_nodos.sql` y de `24_seed_volume_central.sql`, porque usa los clientes y productos añadidos a la base central.

---

## 5. Archivos locales que no deben subirse a GitHub

Cambiar la contraseña en una plantilla o copia `.local.sql` no modifica automáticamente la contraseña de un rol ya existente. Si necesitas rotarla, cámbiala explícitamente en PostgreSQL y actualiza la configuración que usa ese rol.

Por seguridad, los siguientes archivos no deben subirse al repositorio:

```txt
*.local.sql
.env
.env.*
backups/
exports/
*.backup
*.dump
*.sql.gz
*.json
*.jsonl
bigdata-spark/data/*
bigdata-spark/output/*
```

Estos archivos pueden contener:

```txt
contraseñas
credenciales locales
backups de bases de datos
exportaciones de datos
archivos JSON generados
```

---

## 6. Configuración recomendada de `.gitignore`

El archivo `.gitignore` debe incluir como mínimo:

```gitignore
# Archivos locales con credenciales
*.local.sql
.env
.env.*
!.env.example

# Backups y dumps locales
backups/
*.backup
*.dump
*.sql.gz

# Exportaciones locales
exports/
*.json
*.jsonl

# Big Data local
bigdata-spark/data/*
!bigdata-spark/data/README.md
bigdata-spark/output/*
!bigdata-spark/output/README.md

# Archivos temporales
*.log
*.tmp

# Sistema operativo
.DS_Store
Thumbs.db

# IDE
.vscode/
.idea/
```

---

## 7. Validación final esperada

Después de ejecutar todos los scripts, el sistema debe contar con:

```txt
1 base central
4 bases nodo/local
tablas maestras en la central
tablas operativas en cada nodo
índices en central y nodos
datos de prueba
vistas KPI locales
consultas de prueba por nodo
usuario FDW dedicado
permisos mínimos de lectura
usuario dedicado para API
vistas distribuidas globales
funciones operativas en nodos
pruebas de funciones
validación de refresco distribuido
documentación de backup
vistas JSON para MongoDB
documentación de importación NoSQL
MongoDB en Docker como capa documental
colecciones NoSQL importadas y validadas
Apache Spark en Docker como herramienta Big Data
KPIs batch generados en bigdata-spark/output/
scripts opcionales de volumen para pruebas con 120 clientes y 120 productos
```

---

## 8. Resumen de arquitectura final

```txt
PostgreSQL
│
├── comidaperucha_central_db
│   ├── tablas maestras
│   ├── vistas distribuidas globales
│   ├── vistas JSON para MongoDB
│   └── conexión FDW hacia nodos
│
├── comidaperucha_nodo_aula_central_db
│   ├── tablas operativas
│   ├── vistas KPI locales
│   └── funciones operativas
│
├── comidaperucha_nodo_cocina_norte_db
│   ├── tablas operativas
│   ├── vistas KPI locales
│   └── funciones operativas
│
├── comidaperucha_nodo_cocina_sur_db
│   ├── tablas operativas
│   ├── vistas KPI locales
│   └── funciones operativas
│
└── comidaperucha_nodo_cocina_este_db
    ├── tablas operativas
    ├── vistas KPI locales
    └── funciones operativas
```

---

## 9. Conclusión

El proyecto queda estructurado como una solución de base de datos distribuida académica usando PostgreSQL.

La base central administra los datos maestros y consolida información desde los nodos. Cada nodo/local gestiona sus propios datos operativos. La comunicación distribuida se realiza mediante `postgres_fdw`, usando un usuario dedicado con permisos mínimos de lectura.

Además, el proyecto implementa una capa documental NoSQL con MongoDB en Docker. Las vistas JSON de PostgreSQL se exportan como archivos JSONL y se importan como colecciones MongoDB para consultas y reportes documentales.

Finalmente, el proyecto integra Apache Spark en Docker como herramienta Big Data. La vista distribuida de ventas diarias se exporta a CSV y se procesa con un job PySpark para generar KPIs batch por local, por fecha y a nivel global.
