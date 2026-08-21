from pyspark.sql import SparkSession
from pyspark.sql.functions import col, round, sum as spark_sum

spark = (
    SparkSession.builder
    .appName("ComidaPeruchaBigDataKPIs")
    .getOrCreate()
)

input_path = "/app/bigdata-spark/data/ventas_diarias_global.csv"
output_path = "/app/bigdata-spark/output"

ventas = (
    spark.read
    .option("header", True)
    .option("inferSchema", True)
    .csv(input_path)
)

ventas_por_local = (
    ventas
    .groupBy("nodo", "local", "local_id")
    .agg(
        spark_sum("cantidad_pedidos").alias("total_pedidos"),
        round(spark_sum("total_ventas"), 2).alias("total_ventas")
    )
    .orderBy(col("total_ventas").desc())
)

ventas_por_fecha = (
    ventas
    .groupBy("fecha_venta")
    .agg(
        spark_sum("cantidad_pedidos").alias("total_pedidos"),
        round(spark_sum("total_ventas"), 2).alias("total_ventas")
    )
    .orderBy("fecha_venta")
)

kpis_globales = (
    ventas
    .agg(
        spark_sum("cantidad_pedidos").alias("total_pedidos"),
        round(spark_sum("total_ventas"), 2).alias("total_ventas"),
        round(
            spark_sum("total_ventas") / spark_sum("cantidad_pedidos"),
            2
        ).alias("ticket_promedio_global")
    )
)

ventas_por_local.coalesce(1).write.mode("overwrite").option("header", True).csv(f"{output_path}/ventas_por_local")
ventas_por_fecha.coalesce(1).write.mode("overwrite").option("header", True).csv(f"{output_path}/ventas_por_fecha")
kpis_globales.coalesce(1).write.mode("overwrite").option("header", True).csv(f"{output_path}/kpis_globales")

print("KPIs Big Data generados correctamente con Apache Spark.")

spark.stop()
