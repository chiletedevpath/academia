# Query 22 — Checklist de validación final del proyecto

## Proyecto

Sistema de Gestión de Pedidos, Ventas e Inventario para ComidaPerucha.

## Curso

Base de Datos II.

## Motor principal

PostgreSQL.

## Motor NoSQL implementado

MongoDB.

## Objetivo

Validar que todos los scripts, bases de datos, permisos, vistas, funciones, datos y documentos técnicos del proyecto estén correctamente organizados antes de continuar con el informe final o con el backend.

---

## 1. Validación de bases de datos

Ejecutar desde la base administrativa `postgres`:

```sql
SELECT datname
FROM pg_database
WHERE datname LIKE 'comidaperucha%'
ORDER BY datname;
```

Resultado esperado:

```txt
comidaperucha_central_db
comidaperucha_nodo_cocina_este_db
comidaperucha_nodo_aula_central_db
comidaperucha_nodo_cocina_sur_db
comidaperucha_nodo_cocina_norte_db
```

Checklist:

- [ ] Existe la base central `comidaperucha_central_db`.
- [ ] Existe la base nodo `comidaperucha_nodo_aula_central_db`.
- [ ] Existe la base nodo `comidaperucha_nodo_cocina_norte_db`.
- [ ] Existe la base nodo `comidaperucha_nodo_cocina_sur_db`.
- [ ] Existe la base nodo `comidaperucha_nodo_cocina_este_db`.

---

## 2. Validación de tablas maestras en la central

Ejecutar en:

```txt
comidaperucha_central_db
```

Consulta:

```sql
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
ORDER BY table_name;
```

Tablas esperadas en la central:

```txt
categorias
clientes
locales
metodos_pago
productos
promocion_producto
promociones
roles
usuarios
```

Checklist:

- [ ] La central contiene solo tablas maestras.
- [ ] La central no contiene tablas operativas de nodos.
- [ ] No existen en la central las tablas `pedidos`, `pedido_detalle`, `pagos`, `inventario` ni `movimientos_inventario`.

---

## 3. Validación de tablas operativas en cada nodo

Ejecutar en cada nodo:

```txt
comidaperucha_nodo_aula_central_db
comidaperucha_nodo_cocina_norte_db
comidaperucha_nodo_cocina_sur_db
comidaperucha_nodo_cocina_este_db
```

Consulta:

```sql
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
ORDER BY table_name;
```

Tablas esperadas en cada nodo:

```txt
inventario
movimientos_inventario
pagos
pedido_detalle
pedidos
```

Checklist:

- [ ] Cada nodo contiene las 5 tablas operativas.
- [ ] Los nodos no contienen tablas maestras como `productos`, `clientes`, `categorias` o `usuarios`.
- [ ] Cada nodo representa la operación independiente de un local.

---

## 4. Validación de datos maestros en central

Ejecutar en:

```txt
comidaperucha_central_db
```

Consulta:

```sql
SELECT 'roles' AS tabla, COUNT(*) AS total FROM roles
UNION ALL
SELECT 'usuarios', COUNT(*) FROM usuarios
UNION ALL
SELECT 'clientes', COUNT(*) FROM clientes
UNION ALL
SELECT 'categorias', COUNT(*) FROM categorias
UNION ALL
SELECT 'productos', COUNT(*) FROM productos
UNION ALL
SELECT 'locales', COUNT(*) FROM locales
UNION ALL
SELECT 'metodos_pago', COUNT(*) FROM metodos_pago
UNION ALL
SELECT 'promociones', COUNT(*) FROM promociones
UNION ALL
SELECT 'promocion_producto', COUNT(*) FROM promocion_producto;
```

Resultado inicial esperado:

```txt
roles                 3
usuarios              5
clientes              30
categorias            6
productos             20
locales               5
metodos_pago           5
promociones            7
promocion_producto    18
```

Resultado esperado despues de ejecutar `24_seed_volume_central.sql`:

```txt
clientes             120
productos            120
```

Checklist:

- [ ] Existen roles cargados.
- [ ] Existen usuarios cargados.
- [ ] Existen clientes cargados.
- [ ] Existen categorías cargadas.
- [ ] Existen productos cargados.
- [ ] Existen locales/nodos cargados.
- [ ] Cada local tiene asociado su `nombre_base_datos`.
- [ ] Existen métodos de pago.
- [ ] Existen promociones.
- [ ] Existen relaciones entre promociones y productos.
- [ ] Si se ejecuta el seed de volumen central, clientes y productos llegan a 120 registros.

---

## 5. Validación de datos operativos en nodos

Ejecutar en cada nodo:

```sql
SELECT 'inventario' AS tabla, COUNT(*) AS total FROM inventario
UNION ALL
SELECT 'pedidos', COUNT(*) FROM pedidos
UNION ALL
SELECT 'pedido_detalle', COUNT(*) FROM pedido_detalle
UNION ALL
SELECT 'pagos', COUNT(*) FROM pagos
UNION ALL
SELECT 'movimientos_inventario', COUNT(*) FROM movimientos_inventario;
```

Resultado mínimo esperado después del seed inicial:

```txt
inventario                20
pedidos                    5
pedido_detalle             9
pagos                      5
movimientos_inventario     8
```

Resultado esperado despues de ejecutar `25_seed_volume_nodos.sql` en cada nodo:

```txt
inventario              >= 120
pedidos                 >= 125
pedido_detalle          >= 120
pagos                   >= 120
movimientos_inventario  >= 80
```

Después de ejecutar pruebas de funciones, los pedidos, pagos, detalle y movimientos pueden aumentar.

Checklist:

- [ ] Cada nodo tiene inventario cargado.
- [ ] Cada nodo tiene pedidos cargados.
- [ ] Cada nodo tiene detalle de pedidos.
- [ ] Cada nodo tiene pagos.
- [ ] Cada nodo tiene movimientos de inventario.
- [ ] Si se ejecuta el seed de volumen, cada nodo supera los conteos minimos esperados.
- [ ] Los datos operativos están separados por local/nodo.

---

## 6. Validación de índices en central

Ejecutar en:

```txt
comidaperucha_central_db
```

Consulta:

```sql
SELECT indexname, tablename
FROM pg_indexes
WHERE schemaname = 'public'
ORDER BY tablename, indexname;
```

Checklist:

- [ ] Existen índices para usuarios.
- [ ] Existen índices para clientes.
- [ ] Existen índices para productos.
- [ ] Existen índices para locales.
- [ ] Existen índices para promociones.
- [ ] Existen índices para `promocion_producto`.
- [ ] Existen índices para métodos de pago.

---

## 7. Validación de índices en nodos

Ejecutar en cada nodo:

```sql
SELECT indexname, tablename
FROM pg_indexes
WHERE schemaname = 'public'
ORDER BY tablename, indexname;
```

Checklist:

- [ ] Existen índices para `inventario`.
- [ ] Existen índices para `pedidos`.
- [ ] Existen índices para `pedido_detalle`.
- [ ] Existen índices para `pagos`.
- [ ] Existen índices para `movimientos_inventario`.

---

## 8. Validación de vistas KPI en nodos

Ejecutar en cada nodo:

```sql
SELECT table_name
FROM information_schema.views
WHERE table_schema = 'public'
ORDER BY table_name;
```

Vistas esperadas:

```txt
vw_movimientos_inventario_nodo
vw_pedidos_por_estado_nodo
vw_productos_mas_vendidos_nodo
vw_resumen_pagos_nodo
vw_stock_por_producto_nodo
vw_ticket_promedio_nodo
vw_trazabilidad_pedido_nodo
vw_ventas_diarias_nodo
```

Checklist:

- [ ] Cada nodo tiene vistas KPI locales.
- [ ] Las vistas devuelven datos.
- [ ] Las vistas trabajan con IDs lógicos hacia la central.
- [ ] Las vistas no dependen de tablas maestras locales.

---

## 9. Validación del usuario FDW

Ejecutar desde:

```txt
postgres
```

Consulta:

```sql
SELECT
    rolname,
    rolcanlogin,
    rolsuper,
    rolcreatedb,
    rolcreaterole
FROM pg_roles
WHERE rolname = 'comidaperucha_fdw_user';
```

Resultado esperado:

```txt
comidaperucha_fdw_user | true | false | false | false
```

Checklist:

- [ ] Existe el usuario `comidaperucha_fdw_user`.
- [ ] Puede iniciar sesión.
- [ ] No es superusuario.
- [ ] No puede crear bases de datos.
- [ ] No puede crear roles.
- [ ] Se usa solo para lectura distribuida.

---

## 10. Validación de permisos FDW en nodos

Ejecutar en cada nodo:

```sql
SELECT
    grantee,
    table_schema,
    table_name,
    privilege_type
FROM information_schema.role_table_grants
WHERE grantee = 'comidaperucha_fdw_user'
  AND table_schema = 'public'
ORDER BY table_name, privilege_type;
```

Checklist:

- [ ] `comidaperucha_fdw_user` tiene permiso `SELECT` sobre tablas operativas.
- [ ] `comidaperucha_fdw_user` tiene permiso `SELECT` sobre vistas KPI.
- [ ] No tiene permisos `INSERT`.
- [ ] No tiene permisos `UPDATE`.
- [ ] No tiene permisos `DELETE`.

---

## 10.1. Validación del usuario de aplicación

Ejecutar desde:

```txt
comidaperucha_central_db
```

Consulta:

```sql
SELECT
    rolname,
    rolcanlogin,
    rolsuper,
    rolcreatedb,
    rolcreaterole
FROM pg_roles
WHERE rolname = 'comidaperucha_app_user';
```

Resultado esperado:

```txt
comidaperucha_app_user | true | false | false | false
```

Validar permisos de lectura:

```sql
SELECT
    grantee,
    table_schema,
    table_name,
    privilege_type
FROM information_schema.role_table_grants
WHERE grantee = 'comidaperucha_app_user'
  AND table_schema = 'public'
ORDER BY table_name, privilege_type;
```

Checklist:

- [ ] Existe el usuario `comidaperucha_app_user`.
- [ ] Puede iniciar sesión.
- [ ] No es superusuario.
- [ ] No puede crear bases de datos.
- [ ] No puede crear roles.
- [ ] Tiene permiso `SELECT` sobre tablas maestras usadas por el backend.
- [ ] Tiene permiso `SELECT` sobre vistas distribuidas globales.
- [ ] Tiene permiso `SELECT` sobre vistas JSON preparadas para MongoDB.
- [ ] No tiene permisos `INSERT`.
- [ ] No tiene permisos `UPDATE`.
- [ ] No tiene permisos `DELETE`.
- [ ] El backend usa `DB_USERNAME=comidaperucha_app_user` y no `postgres`.

---

## 11. Validación de FDW en central

Ejecutar en:

```txt
comidaperucha_central_db
```

Consulta:

```sql
SELECT foreign_table_schema, foreign_table_name
FROM information_schema.foreign_tables
ORDER BY foreign_table_schema, foreign_table_name;
```

Checklist:

- [ ] Existen foreign tables importadas desde Aula Demo Central.
- [ ] Existen foreign tables importadas desde Nodo Cocina Norte.
- [ ] Existen foreign tables importadas desde Nodo Cocina Sur.
- [ ] Existen foreign tables importadas desde Nodo Cocina Este.
- [ ] Las foreign tables pertenecen a esquemas `fdw_*`.

---

## 12. Validación de vistas distribuidas globales

Ejecutar en:

```txt
comidaperucha_central_db
```

Consulta:

```sql
SELECT table_name
FROM information_schema.views
WHERE table_schema = 'public'
  AND table_name LIKE 'vw_dist_%'
ORDER BY table_name;
```

Vistas esperadas:

```txt
vw_dist_pedidos_por_estado_global
vw_dist_productos_mas_vendidos_global
vw_dist_resumen_pagos_global
vw_dist_stock_global
vw_dist_ticket_promedio_global
vw_dist_ventas_diarias_global
```

Checklist:

- [ ] Existen vistas distribuidas globales.
- [ ] La central consolida datos desde los 4 nodos.
- [ ] Las vistas globales cruzan información operativa con datos maestros.
- [ ] `vw_dist_stock_global` devuelve 4 nodos.
- [ ] `vw_dist_stock_global` devuelve productos con nombre y categoría.

---

## 13. Validación de resumen ejecutivo distribuido

Ejecutar en:

```txt
comidaperucha_central_db
```

Consulta:

```sql
SELECT
    (SELECT COUNT(DISTINCT nodo) FROM vw_dist_stock_global) AS nodos_consolidados,
    (SELECT COUNT(*) FROM vw_dist_stock_global) AS registros_stock_global,
    (SELECT SUM(cantidad_pedidos) FROM vw_dist_ventas_diarias_global) AS pedidos_validos_globales,
    (SELECT SUM(total_ventas) FROM vw_dist_ventas_diarias_global) AS ventas_globales,
    (
        SELECT ROUND(
            SUM(total_vendido) /
            NULLIF(SUM(cantidad_pedidos_validos), 0),
            2
        )
        FROM vw_dist_ticket_promedio_global
    ) AS ticket_promedio_general;
```

Checklist:

- [ ] `nodos_consolidados` devuelve 4.
- [ ] `registros_stock_global` es coherente con la cantidad de productos por nodo.
- [ ] `pedidos_validos_globales` aumenta si se registran nuevos pedidos pagados o entregados.
- [ ] `ventas_globales` aumenta si se registran nuevos pedidos válidos.
- [ ] `ticket_promedio_general` se recalcula dinámicamente.

---

## 14. Validación de funciones en nodos

Ejecutar en cada nodo:

```sql
SELECT
    routine_name,
    routine_type
FROM information_schema.routines
WHERE routine_schema = 'public'
  AND routine_name IN (
      'validar_stock',
      'registrar_movimiento_inventario',
      'registrar_pedido_simple',
      'actualizar_estado_pedido',
      'registrar_pago'
  )
ORDER BY routine_name;
```

Funciones esperadas:

```txt
actualizar_estado_pedido
registrar_movimiento_inventario
registrar_pago
registrar_pedido_simple
validar_stock
```

Checklist:

- [ ] Existe función para validar stock.
- [ ] Existe función para registrar pedido.
- [ ] Existe función para registrar movimiento de inventario.
- [ ] Existe función para actualizar estado de pedido.
- [ ] Existe función para registrar pago.
- [ ] Las funciones fueron probadas en cada nodo.

---

## 15. Validación de consistencia de pedidos

Ejecutar en cada nodo:

```sql
SELECT
    p.pedido_id,
    p.total AS total_pedido,
    SUM(pd.subtotal) AS total_detalle,
    p.total - SUM(pd.subtotal) AS diferencia
FROM pedidos p
INNER JOIN pedido_detalle pd
    ON p.pedido_id = pd.pedido_id
GROUP BY
    p.pedido_id,
    p.total
ORDER BY p.pedido_id;
```

Checklist:

- [ ] La diferencia es `0.00` para pedidos sin descuento.
- [ ] No existen pedidos sin detalle.
- [ ] No existen pagos sin pedido.
- [ ] No existen stocks negativos.

---

## 16. Validación de capa NoSQL con MongoDB

Ejecutar en:

```txt
comidaperucha_central_db
```

Consulta:

```sql
SELECT
    table_name
FROM information_schema.views
WHERE table_schema = 'public'
  AND table_name LIKE 'vw_mongo_%'
ORDER BY table_name;
```

Vistas esperadas:

```txt
vw_mongo_inventario_distribuido
vw_mongo_productos_catalogo
vw_mongo_productos_mas_vendidos
vw_mongo_resumen_ejecutivo_distribuido
vw_mongo_resumen_pagos
vw_mongo_ventas_por_local
```

Checklist:

- [ ] Existen vistas JSON para MongoDB.
- [ ] Las vistas devuelven documentos JSON.
- [ ] La vista de inventario distribuido incluye nodo, local, producto y stock.
- [ ] La vista de resumen ejecutivo incluye métricas globales.
- [ ] La salida JSON puede exportarse hacia archivos `.jsonl`.
- [ ] Docker ejecuta el contenedor `comidaperucha_mongo`.
- [ ] Los archivos `.jsonl` fueron generados en la carpeta local `exports/`.
- [ ] Los archivos `.jsonl` fueron copiados al contenedor MongoDB.
- [ ] Las 6 colecciones fueron importadas en la base `comidaperucha_nosql_db`.
- [ ] Las importaciones muestran `0 document(s) failed to import`.
- [ ] Los conteos esperados en MongoDB con datos de volumen son: productos 120, inventario 480, ventas por local 4 y resumen ejecutivo 1.
- [ ] Las colecciones `productos_mas_vendidos` y `resumen_pagos` tienen documentos generados segun la agrupacion vigente de ventas y pagos.
- [ ] Existe al menos una consulta `findOne` validada en `productos_catalogo`.
- [ ] Existe al menos una consulta `findOne` validada en `inventario_distribuido`.
- [ ] Se crearon indices en las colecciones principales de MongoDB.

---

## 17. Validacion de integracion Big Data con Spark

Checklist:

- [ ] Existe la carpeta `bigdata-spark/`.
- [ ] Existe el script `bigdata-spark/scripts/comidaperucha_kpis_spark.py`.
- [ ] Docker tiene disponible la imagen `apache/spark:3.5.1`.
- [ ] `spark-submit --version` muestra Apache Spark 3.5.1.
- [ ] La vista `vw_dist_ventas_diarias_global` se exporta a `bigdata-spark/data/ventas_diarias_global.csv`.
- [ ] El job Spark se ejecuta con `spark-submit`.
- [ ] Spark genera salidas en `bigdata-spark/output/ventas_por_local`.
- [ ] Spark genera salidas en `bigdata-spark/output/ventas_por_fecha`.
- [ ] Spark genera salidas en `bigdata-spark/output/kpis_globales`.
- [ ] El KPI global validado con datos de volumen es: 208 pedidos, 8168.0 de ventas y ticket promedio 39.27.

---

## Validación de la API REST

- [ ] El backend compila mediante Maven Wrapper.
- [ ] Las pruebas automatizadas finalizan sin errores.
- [ ] La API utiliza `comidaperucha_app_user`.
- [ ] `/api/health` devuelve HTTP 200.
- [ ] `/api/health/readiness` comprueba la conexión central.
- [ ] Los endpoints de categorías, productos, locales y promociones devuelven HTTP 200.
- [ ] Los seis endpoints de reportes responden correctamente en el entorno distribuido.
- [ ] La consulta de un producto inexistente devuelve HTTP 404.
- [ ] Una solicitud con un identificador inválido devuelve HTTP 400.
- [ ] Los errores de conexión no exponen credenciales ni detalles internos.
- [ ] La respuesta de locales no expone `nombreBaseDatos`.
- [ ] El ticket promedio global coincide con el resultado generado mediante Apache Spark.
- [ ] Una ruta inexistente devuelve HTTP 404.
- [ ] Un método HTTP no permitido devuelve HTTP 405.
- [ ] La indisponibilidad de PostgreSQL genera HTTP 503 en los endpoints afectados.

## 18. Validación de archivos sensibles

Checklist:

- [ ] No existe contraseña real en archivos `.sql` públicos.
- [ ] Los archivos `.local.sql` no se subirán a GitHub.
- [ ] El archivo `.gitignore` incluye `*.local.sql`.
- [ ] El archivo `.gitignore` incluye `.env`.
- [ ] El archivo `.gitignore` incluye `backups/`.
- [ ] El archivo `.gitignore` incluye `exports/`.
- [ ] El archivo `.gitignore` ignora datasets y salidas generadas en `bigdata-spark/data/` y `bigdata-spark/output/`.
- [ ] No se suben archivos `.backup`.
- [ ] No se suben archivos `.jsonl` generados.
- [ ] No se suben CSV ni salidas Spark generadas localmente.

---

## 19. Validación documental

Checklist:

- [ ] Existe `17_backup_restore_instructions.md`.
- [ ] Existe `20_mongodb_import_instructions.md`.
- [ ] Existe `21_run_order_final.md`.
- [ ] Existe `22_project_validation_checklist.md`.
- [ ] Existe `bigdata-spark/README.md`.
- [ ] La documentación diferencia scripts SQL de documentos Markdown.
- [ ] La documentación indica en qué base se ejecuta cada script.
- [ ] La documentación explica qué archivos no deben subirse a GitHub.

---

## 20. Evidencias recomendadas

Para el informe Word, se recomienda guardar capturas de:

```txt
1. Bases de datos creadas.
2. Tablas maestras en la central.
3. Tablas operativas en los nodos.
4. Datos cargados en central.
5. Datos cargados en nodos.
6. Vistas KPI en nodos.
7. Usuario FDW creado.
8. Permisos SELECT otorgados.
9. Usuario de aplicación `comidaperucha_app_user` creado.
10. Permisos SELECT del usuario de aplicación.
11. Vistas distribuidas en central.
12. Resumen ejecutivo distribuido.
13. Funciones operativas creadas.
14. Prueba de función registrar pedido.
15. Vistas JSON para MongoDB.
16. Archivos JSONL generados en `exports/`.
17. Importaciones `mongoimport` con cero fallos.
18. Colecciones y conteos validados en MongoDB.
19. Consulta documental `findOne` validada.
20. Indices MongoDB creados.
21. Imagen Docker `apache/spark:3.5.1` disponible.
22. Ejecucion de `spark-submit --version`.
23. Exportacion CSV de `vw_dist_ventas_diarias_global`.
24. Ejecucion del job Spark.
25. Resultados Spark: ventas por local, ventas por fecha y KPIs globales.
26. Checklist final completado.
```

---

## 21. Conclusión

Este checklist permite verificar que el proyecto cumple con una arquitectura de base de datos distribuida académica basada en PostgreSQL.

La solución incluye separación entre base central y nodos, control de permisos, consolidación distribuida mediante `postgres_fdw`, funciones transaccionales, vistas KPI, pruebas de consistencia, documentación de backup, implementación de una capa documental NoSQL con MongoDB e integración Big Data con Apache Spark.

El proyecto queda listo para pasar a la etapa de documentación formal o integración backend.
