# Resultados de Apache Spark

Directorio destinado a almacenar los resultados del procesamiento batch realizado mediante `comidaperucha_kpis_spark.py`.

## Resultados generados

| Directorio          | Contenido                                                     |
| ------------------- | ------------------------------------------------------------- |
| `ventas_por_local/` | Cantidad de pedidos e importe de ventas por local.            |
| `ventas_por_fecha/` | Cantidad de pedidos e importe de ventas por fecha.            |
| `kpis_globales/`    | Total de pedidos, ventas acumuladas y ticket promedio global. |

Los resultados se generan en formato CSV, se sobrescriben en cada ejecución y se excluyen del control de versiones mediante `.gitignore`.

## Documentación

- [Procedimiento de procesamiento y consulta de resultados](../README.md).
