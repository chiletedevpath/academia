# Análisis de ventas con Apache Spark

Componente de procesamiento batch que analiza información de ventas consolidadas desde PostgreSQL mediante PySpark. Genera indicadores comerciales por local, fecha y total global.

Su ejecución es independiente de la API REST de ComidaPerucha.

## Flujo de datos

```mermaid
flowchart TD
    DB[(PostgreSQL)]
    VIEW[vw_dist_ventas_diarias_global]
    CSV[Dataset CSV]
    SPARK[Apache Spark 3.5.1]
    JOB[comidaperucha_kpis_spark.py]
    LOCAL[Ventas por local]
    FECHA[Ventas por fecha]
    KPI[Indicadores globales]

    DB --> VIEW
    VIEW --> CSV
    CSV --> SPARK
    SPARK --> JOB
    JOB --> LOCAL
    JOB --> FECHA
    JOB --> KPI
```

## Estructura

| Componente                            | Responsabilidad                                       |
| ------------------------------------- | ----------------------------------------------------- |
| `data/`                               | Dataset CSV exportado desde PostgreSQL.               |
| `scripts/comidaperucha_kpis_spark.py` | Procesamiento y agregación de datos mediante PySpark. |
| `output/`                             | Resultados generados por el procesamiento batch.      |

Los datasets y resultados se generan localmente y se excluyen del control de versiones.

## Requisitos

- PostgreSQL con la vista `vw_dist_ventas_diarias_global` disponible.
- Cliente `psql`.
- Docker en ejecución.
- Imagen Docker `apache/spark:3.5.1`.

## Ejecución

Ejecutar los siguientes comandos en PowerShell desde la raíz de `comidaperucha-bd-backend/`.

### 1. Verificar Apache Spark

```powershell
docker run --rm apache/spark:3.5.1 /opt/spark/bin/spark-submit --version
```

La versión esperada es Apache Spark 3.5.1.

### 2. Exportar el dataset

```powershell
psql -U postgres -h localhost -p 5432 -d comidaperucha_central_db -c "\copy (SELECT nodo, local, local_id, fecha_venta, cantidad_pedidos, total_ventas, ticket_promedio FROM vw_dist_ventas_diarias_global ORDER BY fecha_venta, local_id) TO 'bigdata-spark/data/ventas_diarias_global.csv' WITH (FORMAT csv, HEADER true, ENCODING 'UTF8')"
```

Ajustar los parámetros de conexión según la configuración local de PostgreSQL.

Comprobar el contenido del archivo generado:

```powershell
Get-Content bigdata-spark/data/ventas_diarias_global.csv -TotalCount 5
```

### 3. Ejecutar el procesamiento batch

```powershell
docker run --rm -v "${PWD}:/app" apache/spark:3.5.1 /opt/spark/bin/spark-submit /app/bigdata-spark/scripts/comidaperucha_kpis_spark.py
```

El contenedor accede al dataset mediante el directorio montado en `/app`.

Al finalizar correctamente, el script muestra el siguiente mensaje:

```text
KPIs Big Data generados correctamente con Apache Spark.
```

### 4. Consultar los resultados

```powershell
Get-Content (Get-ChildItem bigdata-spark/output/ventas_por_local/part-*.csv).FullName

Get-Content (Get-ChildItem bigdata-spark/output/ventas_por_fecha/part-*.csv).FullName

Get-Content (Get-ChildItem bigdata-spark/output/kpis_globales/part-*.csv).FullName
```

## Resultados generados

| Directorio                 | Indicadores                                                   |
| -------------------------- | ------------------------------------------------------------- |
| `output/ventas_por_local/` | Total de pedidos e importe de ventas por local.               |
| `output/ventas_por_fecha/` | Total de pedidos e importe de ventas por fecha.               |
| `output/kpis_globales/`    | Total de pedidos, ventas acumuladas y ticket promedio global. |

El ticket promedio global se calcula dividiendo el importe total de ventas entre la cantidad total de pedidos.

Los resultados se exportan en formato CSV con encabezados y se sobrescriben en cada ejecución.

## Validación

Los resultados registrados durante la ejecución con el conjunto de datos ampliados fueron:

| Indicador                             |   Resultado |
| ------------------------------------- | ----------: |
| Registros exportados desde PostgreSQL |          76 |
| Total de pedidos                      |         208 |
| Ventas acumuladas                     | S/ 8 168,00 |
| Ticket promedio global                |    S/ 39,27 |

### Ventas por local

| Nodo         | Pedidos |          Ventas |
| ------------ | ------: | --------------: |
| Aula Central |      52 |     S/ 2 042,00 |
| Cocina Norte |      52 |     S/ 2 042,00 |
| Cocina Sur   |      52 |     S/ 2 042,00 |
| Cocina Este  |      52 |     S/ 2 042,00 |
| **Total**    | **208** | **S/ 8 168,00** |

Los resultados dependen de los datos disponibles en la vista distribuida al momento de la exportación.

## Limitaciones

- El procesamiento se realiza por lotes mediante archivos CSV.
- No existe sincronización automática con PostgreSQL.
- El volumen de datos corresponde a una demostración académica, no a una evaluación de rendimiento a gran escala.

## Documentación

- [ComidaPerucha BD Backend](../README.md).
- [Orden de ejecución de scripts PostgreSQL](../comidaperucha_central_db/docs/21_run_order_final.md).
