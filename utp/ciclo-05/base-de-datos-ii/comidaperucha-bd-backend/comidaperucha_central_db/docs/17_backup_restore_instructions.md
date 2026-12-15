# Query 17 — Backup y restauración de bases de datos

## Proyecto

Sistema de Gestión de Pedidos, Ventas e Inventario para ComidaPerucha.

## Curso

Base de Datos II.

## Motor

PostgreSQL.

## Objetivo

Definir el procedimiento de respaldo y restauración de la base central y las bases nodo/local del proyecto.

---

## 1. Bases de datos involucradas

El proyecto utiliza una arquitectura distribuida académica compuesta por una base central y cuatro bases nodo/local.

### Base central

```txt
comidaperucha_central_db
```

### Bases nodo/local

```txt
comidaperucha_nodo_aula_central_db
comidaperucha_nodo_cocina_norte_db
comidaperucha_nodo_cocina_sur_db
comidaperucha_nodo_cocina_este_db
```

---

## 2. Crear carpeta para backups

Antes de generar los respaldos, se recomienda crear una carpeta local:

```txt
backups/
```

Ejemplo de estructura:

```txt
comidaperucha-bd-backend/
├── comidaperucha_central_db/
├── backups/
└── README.md
```

La carpeta `backups/` no debe subirse a GitHub porque puede contener respaldos locales de las bases de datos.

Agregar al archivo `.gitignore`:

```gitignore
backups/
*.backup
*.dump
*.sql.gz
```

---

## 3. Backup de la base central

Comando recomendado desde terminal:

```bash
pg_dump -U postgres -h localhost -p 5432 -F c -b -v -f backups/comidaperucha_central_db.backup comidaperucha_central_db
```

### Explicación

```txt
pg_dump              Herramienta de respaldo de PostgreSQL.
-U postgres          Usuario de conexión.
-h localhost         Servidor local.
-p 5432              Puerto de PostgreSQL.
-F c                 Formato custom.
-b                   Incluye objetos grandes si existieran.
-v                   Modo detallado.
-f                   Ruta del archivo generado.
comidaperucha_central_db  Base de datos respaldada.
```

---

## 4. Backup de las bases nodo/local

### Nodo Aula Demo Central

```bash
pg_dump -U postgres -h localhost -p 5432 -F c -b -v -f backups/comidaperucha_nodo_aula_central_db.backup comidaperucha_nodo_aula_central_db
```

### Nodo Cocina Norte

```bash
pg_dump -U postgres -h localhost -p 5432 -F c -b -v -f backups/comidaperucha_nodo_cocina_norte_db.backup comidaperucha_nodo_cocina_norte_db
```

### Nodo Cocina Sur

```bash
pg_dump -U postgres -h localhost -p 5432 -F c -b -v -f backups/comidaperucha_nodo_cocina_sur_db.backup comidaperucha_nodo_cocina_sur_db
```

### Nodo Cocina Este

```bash
pg_dump -U postgres -h localhost -p 5432 -F c -b -v -f backups/comidaperucha_nodo_cocina_este_db.backup comidaperucha_nodo_cocina_este_db
```

---

## 5. Restaurar la base central

Primero se debe crear una base vacía desde PostgreSQL:

```sql
CREATE DATABASE comidaperucha_central_db_restore;
```

Luego, desde terminal:

```bash
pg_restore --exit-on-error -U postgres -h localhost -p 5432 -d comidaperucha_central_db_restore -v backups/comidaperucha_central_db.backup
```

---

## 6. Restaurar bases nodo/local

### Restaurar nodo Aula Demo Central

Crear base vacía:

```sql
CREATE DATABASE comidaperucha_nodo_aula_central_db_restore;
```

Restaurar backup:

```bash
pg_restore --exit-on-error -U postgres -h localhost -p 5432 -d comidaperucha_nodo_aula_central_db_restore -v backups/comidaperucha_nodo_aula_central_db.backup
```

### Restaurar nodo Cocina Norte

Crear base vacía:

```sql
CREATE DATABASE comidaperucha_nodo_cocina_norte_db_restore;
```

Restaurar backup:

```bash
pg_restore --exit-on-error -U postgres -h localhost -p 5432 -d comidaperucha_nodo_cocina_norte_db_restore -v backups/comidaperucha_nodo_cocina_norte_db.backup
```

### Restaurar nodo Cocina Sur

Crear base vacía:

```sql
CREATE DATABASE comidaperucha_nodo_cocina_sur_db_restore;
```

Restaurar backup:

```bash
pg_restore --exit-on-error -U postgres -h localhost -p 5432 -d comidaperucha_nodo_cocina_sur_db_restore -v backups/comidaperucha_nodo_cocina_sur_db.backup
```

### Restaurar nodo Cocina Este

Crear base vacía:

```sql
CREATE DATABASE comidaperucha_nodo_cocina_este_db_restore;
```

Restaurar backup:

```bash
pg_restore --exit-on-error -U postgres -h localhost -p 5432 -d comidaperucha_nodo_cocina_este_db_restore -v backups/comidaperucha_nodo_cocina_este_db.backup
```

---

## 7. Configuración FDW después de restaurar

La restauración debe realizarse en un entorno de prueba, utilizando bases de datos independientes de las originales.

Los respaldos de PostgreSQL conservan las definiciones de los servidores foráneos y sus configuraciones de conexión. Por ello, restaurar la base central no garantiza que sus conexiones FDW apunten automáticamente a los nodos restaurados.

Después de restaurar las cinco bases de datos, ejecutar las siguientes instrucciones exclusivamente en `comidaperucha_central_db_restore`:

```sql
ALTER SERVER srv_aula_central
OPTIONS (SET dbname 'comidaperucha_nodo_aula_central_db_restore');

ALTER SERVER srv_cocina_norte
OPTIONS (SET dbname 'comidaperucha_nodo_cocina_norte_db_restore');

ALTER SERVER srv_cocina_sur
OPTIONS (SET dbname 'comidaperucha_nodo_cocina_sur_db_restore');

ALTER SERVER srv_cocina_este
OPTIONS (SET dbname 'comidaperucha_nodo_cocina_este_db_restore');
```

Verificar la configuración:

```sql
SELECT srvname, srvoptions
FROM pg_foreign_server
ORDER BY srvname;
```

Comprobar que el usuario `comidaperucha_fdw_user` exista y tenga permisos de conexión y lectura sobre los nodos restaurados.

Si la restauración se realiza en otra instancia PostgreSQL, los roles necesarios deben recrearse previamente, puesto que `pg_dump` no respalda los roles globales del servidor.

Si los nodos restaurados usan otro host o puerto, ajustar también esas opciones en los servidores FDW y verificar que ninguna conexión apunte a los nodos originales antes de ejecutar la consulta de validación.

No volver a ejecutar `12_distributed_fdw_central.sql` sobre la base restaurada sin adaptar su configuración, ya que contiene operaciones de eliminación en cascada y utiliza los nombres de las bases originales.

Los archivos de respaldo deben mantenerse fuera del repositorio y protegerse porque pueden contener datos y configuraciones sensibles.

## 8. Validación posterior al backup o restauración

Después de restaurar las bases de datos, se recomienda ejecutar una consulta de validación en la base central para confirmar que la arquitectura distribuida continúa funcionando correctamente.

La consulta permite verificar que la base central puede seguir consolidando información desde los nodos mediante `postgres_fdw`.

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

El resultado debe ser coherente con los datos cargados en el sistema al momento de la validación.

La cantidad de nodos consolidados debe mantenerse en `4`, porque el proyecto trabaja con cuatro bases nodo/local:

```txt
comidaperucha_nodo_aula_central_db
comidaperucha_nodo_cocina_norte_db
comidaperucha_nodo_cocina_sur_db
comidaperucha_nodo_cocina_este_db
```

Los demás valores pueden variar conforme se agreguen nuevos registros al sistema:

- `registros_stock_global` aumentará si se agregan más productos o más registros de inventario por nodo.
- `pedidos_validos_globales` aumentará si se registran nuevos pedidos pagados o entregados.
- `ventas_globales` aumentará según el total de ventas registradas en los nodos.
- `ticket_promedio_general` se recalculará dinámicamente según las ventas y pedidos válidos existentes.

Ejemplo de resultado obtenido durante la validación inicial:

```txt
nodos_consolidados       = 4
registros_stock_global   = 80
pedidos_validos_globales = 16
ventas_globales          = 601.20
ticket_promedio_general  = 37.58
```

Este resultado no representa un valor fijo del sistema, sino una evidencia del estado de datos existente durante la prueba inicial de consolidación distribuida.

---

## 9. Evidencias para el informe

Esta sección no corresponde a un comando adicional, sino a las capturas que deben guardarse para demostrar que el procedimiento de backup y restauración fue realizado correctamente.

Se recomienda guardar evidencias de:

1. Ejecución del backup de la base central.
2. Ejecución del backup de al menos una base nodo/local.
3. Archivos `.backup` generados en la carpeta `backups/`.
4. Restauración de prueba en una base temporal.
5. Consulta de validación después de restaurar la base.

Estas evidencias permiten comprobar que el respaldo fue generado, que los archivos existen y que la información puede recuperarse correctamente.

---

## 10. Conclusión

El procedimiento de backup y restauración permite proteger la información del sistema ante pérdida de datos o fallos locales. Debido a que el proyecto trabaja con una arquitectura distribuida académica, se respalda tanto la base central como cada base nodo/local.

La base central almacena datos maestros y vistas consolidadas, mientras que los nodos almacenan información operativa. Por ello, el respaldo debe considerar todas las bases involucradas para mantener la consistencia completa del sistema.
