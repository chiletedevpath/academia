# Pruebas del sistema

## Entorno de validación

Las pruebas se realizaron sobre la versión `0.0.1-SNAPSHOT` del sistema.

| Componente                    | Pruebas de integración | Pruebas de servicios              |
| ----------------------------- | ---------------------- | --------------------------------- |
| Fecha                         | 13/12/2026             | 15/12/2026                        |
| Java                          | JDK 25.0.1             | OpenJDK 21.0.12.1                 |
| Compatibilidad de compilación | Java 17                | Java 17                           |
| Spring Boot                   | 4.1.2                  | 4.1.2                             |
| Persistencia                  | H2 2.4.240             | Repositorios simulados en memoria |
| Herramienta                   | Maven y JUnit          | Java y javac                      |

## Pruebas de integración

La clase `FlujosIntegradosTest` verifica las operaciones de abastecimiento, producción, ventas y pedidos mediante Spring Boot, Spring Data JPA y una base H2 en memoria.

### Resultados de ejecución

| Indicador          | Resultado |
| ------------------ | --------: |
| Pruebas ejecutadas |         3 |
| Pruebas aprobadas  |         3 |
| Fallos             |         0 |
| Errores            |         0 |
| Pruebas omitidas   |         0 |
| Tiempo total       |  11,231 s |

### Resultados por escenario

| Prueba | Datos de entrada | Resultado esperado | Resultado obtenido | Estado |
| --- | --- | --- | --- | --- |
| Flujo integrado | 10 kg de harina, consumo de 2,5 kg, producción de 20 unidades, venta de 3 unidades y pedido de 4 unidades. | 7,5 kg de harina, 17 productos disponibles y venta de S/ 4,50. | 7,5 kg de harina, 17 productos disponibles, venta de S/ 4,50 y pedido en estado `LISTO`. | Aprobada |
| Venta con existencias insuficientes | Solicitud de 2 unidades con inventario inicial de 0. | Rechazar la venta sin modificar las existencias ni incrementar el número de ventas. | Excepción `IllegalStateException`, inventario en 0 y número de ventas sin cambios. | Aprobada |
| Producción con insumos insuficientes | Producción de 12 unidades con consumo solicitado de 1 kg y disponibilidad de 0 kg. | Rechazar la producción sin incrementar las existencias del producto ni el número de producciones. | Excepción `IllegalStateException`, inventario del producto en 0 y número de producciones sin cambios. | Aprobada |

Los resultados corresponden al informe de Maven Surefire del 13 de diciembre de 2026.

### Reproducción

Desde la raíz del proyecto:

```bash
mvn test
```

Para ejecutar únicamente las pruebas de integración:

```bash
mvn -Dtest=FlujosIntegradosTest test
```

Los informes se generan en `target/surefire-reports/`.

## Pruebas de servicios

Se realizaron comprobaciones adicionales sobre los servicios del sistema utilizando repositorios simulados en memoria y datos de prueba independientes.

### Resultados de compilación

| Indicador                              | Resultado |
| -------------------------------------- | --------: |
| Archivos Java de producción compilados |        50 |
| Errores de compilación                 |         0 |
| Advertencias del compilador            |         0 |

La compilación utilizó las opciones `--release 17`, `-encoding UTF-8` y `-Xlint:all`.

### Resultados de las comprobaciones

| ID | Comprobación | Resultado obtenido | Estado |
| --- | --- | --- | --- |
| PS01 | Registro y actualización de producto. | Nombre actualizado a Pan editado; existencias iniciales de 0 unidades. | Aprobada |
| PS02 | Registro y actualización de insumo. | Nombre actualizado a Harina editada; existencias iniciales de 0 kg. | Aprobada |
| PS03 | Registro de cliente y proveedor. | Ambos registros recuperados mediante sus identificadores. | Aprobada |
| PS04 | Abastecimiento de dos insumos. | 2 detalles registrados; existencias de 10 kg de harina y 5 kg de azúcar. | Aprobada |
| PS05 | Producción de 20 unidades con dos insumos. | 2 consumos registrados; 20 productos disponibles, 7,5 kg de harina y 4 kg de azúcar. | Aprobada |
| PS06 | Venta de 3 unidades a S/ 1,50. | Total de S/ 4,50; existencias reducidas de 20 a 17 unidades. | Aprobada |
| PS07 | Consulta de venta. | 1 venta recuperada con 1 detalle asociado. | Aprobada |
| PS08 | Transición directa de `PENDIENTE` a `ENTREGADO`. | Transición rechazada. | Aprobada |
| PS09 | Pedido de 4 unidades de un producto y 1 unidad de otro. | 2 detalles registrados, estado `LISTO` y existencias del primer producto conservadas en 17 unidades. | Aprobada |
| PS10 | Registro de movimientos de inventario. | 2 movimientos de productos y 4 de insumos; referencias de venta y producción comprobadas. | Aprobada |
| PS11 | Salida de 18 productos con 17 disponibles. | Operación rechazada. | Aprobada |
| PS12 | Inventario después de la salida rechazada. | 17 unidades disponibles y 2 movimientos de productos, sin cambios. | Aprobada |
| PS13 | Salida de 8 kg de harina con 7,5 kg disponibles. | Operación rechazada. | Aprobada |
| PS14 | Inventario después del consumo rechazado. | 7,5 kg de harina disponibles y 4 movimientos de insumos, sin cambios. | Aprobada |
| PS15 | Venta con cantidad igual a 0. | Operación rechazada. | Aprobada |

Las 15 comprobaciones finalizaron satisfactoriamente mediante una clase de prueba temporal denominada `PruebaServicios`, independiente de la suite JUnit incluida en el proyecto.

## Validación funcional

Durante la validación académica se comprobó el rechazo de una venta con existencias insuficientes.

| Indicador             | Resultado                                                |
| --------------------- | -------------------------------------------------------- |
| Producto              | Pan integral                                             |
| Existencias iniciales | 15 unidades                                              |
| Cantidad solicitada   | 81 unidades                                              |
| Resultado esperado    | Rechazo de la venta y conservación de existencias.       |
| Resultado obtenido    | Venta rechazada; existencias posteriores de 15 unidades. |
| Evidencia             | Informe académico del proyecto.                          |

La comprobación acredita el rechazo de la operación y la conservación de existencias. No incluye una comparación del número de ventas y movimientos registrados antes y después del intento.

## Consultas de comprobación

Las siguientes consultas permiten contrastar las operaciones registradas en MySQL.

### Ventas y pedidos

```sql
USE ashuquito_db;

SELECT * FROM venta ORDER BY fecha DESC;
SELECT * FROM detalle_venta ORDER BY id DESC;

SELECT * FROM pedido ORDER BY fecha_pedido DESC;
SELECT * FROM detalle_pedido ORDER BY id DESC;
```

### Inventario

```sql
SELECT p.nombre, i.cantidad_disponible
FROM inventario_producto i
JOIN producto p ON p.id = i.producto_id;

SELECT s.nombre, s.unidad_medida, i.cantidad_disponible
FROM inventario_insumo i
JOIN insumo s ON s.id = i.insumo_id;
```

### Producción y abastecimiento

```sql
SELECT * FROM produccion ORDER BY fecha DESC;
SELECT * FROM consumo_insumo ORDER BY id DESC;

SELECT * FROM abastecimiento ORDER BY fecha DESC;
SELECT * FROM detalle_abastecimiento ORDER BY id DESC;
```

### Movimientos

```sql
SELECT * FROM movimiento_producto ORDER BY fecha DESC;
SELECT * FROM movimiento_insumo ORDER BY fecha DESC;
```

## Alcance de la validación

Las pruebas de integración respaldan el comportamiento transaccional de los escenarios evaluados mediante H2. Las pruebas de servicios complementan la validación de las reglas de negocio, los cálculos monetarios, las transiciones de estado y el control de existencias.

Los resultados no acreditan el comportamiento concurrente, la integración completa con MySQL ni la totalidad de las interacciones mediante la interfaz web.

## Documentación

- [Sistema Panadería Ashuquito](../README.md).
- [Arquitectura del sistema](ARQUITECTURA.md).
- [Guía de ejecución local](operacion-local.md).
