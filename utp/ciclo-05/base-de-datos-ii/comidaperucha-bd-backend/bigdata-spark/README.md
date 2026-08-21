# Integracion Big Data con Apache Spark

## Objetivo

Integrar Apache Spark como herramienta Big Data para procesar datos historicos exportados desde PostgreSQL y generar KPIs batch del proyecto ComidaPerucha.

Esta integracion responde a la pauta del curso que solicita trabajar herramientas Big Data. Spark se ejecuta mediante Docker para evitar instalaciones locales complejas y asegurar un entorno reproducible.

## Flujo tecnico

```txt
PostgreSQL
    |
Vista distribuida vw_dist_ventas_diarias_global
    |
CSV local en bigdata-spark/data/
    |
Apache Spark 3.5.1 en Docker
    |
Job PySpark comidaperucha_kpis_spark.py
    |
Resultados CSV en bigdata-spark/output/
```

## Estructura

```txt
bigdata-spark/
|-- README.md
|-- data/
|   `-- README.md
|-- output/
|   `-- README.md
`-- scripts/
    `-- comidaperucha_kpis_spark.py
```

Los archivos CSV de `data/` y `output/` son generados localmente y no se versionan. Solo se versionan scripts y documentacion.

## 1. Verificar Spark en Docker

```powershell
# Verifica que la imagen Spark pueda ejecutar spark-submit.
docker run --rm apache/spark:3.5.1 /opt/spark/bin/spark-submit --version
```

Resultado esperado:

```txt
version 3.5.1
```

## 2. Exportar dataset desde PostgreSQL

Ejecutar desde la raiz del proyecto:

```powershell
# Exporta ventas diarias consolidadas desde PostgreSQL hacia CSV para Spark.
# Cambiar -U, -h, -p y -d si el entorno PostgreSQL usa otros valores.
psql -U postgres -h localhost -p 5432 -d comidaperucha_central_db -c "\copy (SELECT nodo, local, local_id, fecha_venta, cantidad_pedidos, total_ventas, ticket_promedio FROM vw_dist_ventas_diarias_global ORDER BY fecha_venta, local_id) TO 'bigdata-spark/data/ventas_diarias_global.csv' WITH (FORMAT csv, HEADER true, ENCODING 'UTF8')"
```

Resultado validado:

```txt
COPY 76
```

Validar el archivo:

```powershell
Get-Content bigdata-spark/data/ventas_diarias_global.csv -TotalCount 5
```

## 3. Ejecutar job Spark

```powershell
# Ejecuta el job PySpark dentro de un contenedor Spark temporal.
# ${PWD} monta la raiz del proyecto como /app dentro del contenedor.
docker run --rm -v "${PWD}:/app" apache/spark:3.5.1 /opt/spark/bin/spark-submit /app/bigdata-spark/scripts/comidaperucha_kpis_spark.py
```

Resultado esperado:

```txt
KPIs Big Data generados correctamente con Apache Spark.
```

## 4. Revisar resultados

```powershell
Get-Content (Get-ChildItem bigdata-spark/output/ventas_por_local/part-*.csv).FullName
Get-Content (Get-ChildItem bigdata-spark/output/ventas_por_fecha/part-*.csv).FullName
Get-Content (Get-ChildItem bigdata-spark/output/kpis_globales/part-*.csv).FullName
```

Resultados validados en la ejecucion local:

```txt
total_pedidos,total_ventas,ticket_promedio_global
208,8168.0,39.27
```

Ventas por fecha:

```txt
fecha_venta,total_pedidos,total_ventas
2026-05-08,8,429.6
2026-05-09,12,544.0
2026-05-10,8,293.6
...
```

Ventas por local:

```txt
nodo,local,local_id,total_pedidos,total_ventas
AULA_CENTRAL,Aula Demo Central,1,52,2042.0
COCINA_NORTE,Nodo Cocina Norte,2,52,2042.0
COCINA_SUR,Nodo Cocina Sur,3,52,2042.0
COCINA_ESTE,Nodo Cocina Este,4,52,2042.0
```

## Interpretacion academica

La integracion Spark demuestra procesamiento batch sobre datos consolidados desde PostgreSQL. En un entorno de mayor escala, el CSV podria reemplazarse por archivos particionados en un lago de datos, y Spark podria ejecutar el mismo tipo de agregaciones sobre volumenes historicos mayores.

En este prototipo academico, Spark cumple el rol de herramienta Big Data para calcular KPIs historicos y generar salidas analiticas separadas del motor transaccional.
