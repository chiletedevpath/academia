# Pruebas del sistema

## Pruebas de integración

`FlujosIntegradosTest` ejecuta los servicios con Spring Boot, repositorios JPA y una base H2 en memoria. El perfil `test` mantiene esta base separada de MySQL.

```bash
mvn test
```

La ejecución del 30 de noviembre de 2026 terminó con tres pruebas aprobadas, sin fallos, errores ni omisiones. El empaquetado con `mvn clean package` también finalizó correctamente. Se utilizó JDK 25.0.1 con compilación para Java 17.

| Prueba | Resultado |
|---|---|
| Abastecimiento, producción, venta y pedido | Se reciben 10 kg de insumo y se consumen 2.5 kg para producir 20 unidades. La venta de 3 unidades suma S/ 4.50 y deja 17 unidades. El pedido posterior conserva ese stock. |
| Venta sin existencias suficientes | Se rechaza la operación; el número de ventas y el stock permanecen sin cambios. |
| Producción sin insumos suficientes | Se rechaza la operación; el número de producciones y el stock de producto permanecen sin cambios. |

Estas pruebas cubren los servicios y la persistencia en H2. No incluyen interacción con formularios, concurrencia ni fallos después de varios descuentos sucesivos. La compatibilidad con MySQL requiere pruebas sobre ese motor.

## Pruebas funcionales

La matriz recoge los escenarios de aceptación. PF06 cuenta con un resultado parcial documentado en el informe: se intentó vender 81 unidades de Pan integral con 15 disponibles. El sistema rechazó la venta y la consulta posterior mantuvo las 15 unidades. Falta la comparación de ventas y movimientos antes y después de la operación.

Los demás casos permanecen pendientes de un resultado individual registrado.

| ID | Requerimientos | Acción | Resultado esperado | Resultado real / evidencia |
|---|---|---|---|---|
| PF01 | RF01 | Crear un producto con precio válido y editar su descripción | Producto guardado; inventario inicial en cero | Pendiente |
| PF02 | RF02 | Crear un insumo con unidad kg y modificar su nombre | Insumo actualizado; inventario inicial en cero | Pendiente |
| PF03 | RF03 | Registrar un cliente | Cliente disponible para pedidos | Pendiente |
| PF04 | RF04 | Registrar un proveedor | Proveedor disponible para abastecimientos | Pendiente |
| PF05 | RF05–RF06 | Vender 2 unidades de un producto con stock suficiente | Venta y detalle guardados; stock disminuye en 2 | Pendiente |
| PF06 | RF05–RF06, RNF04 | Vender más unidades que el stock disponible | Mensaje de stock insuficiente; no se guarda la venta ni se modifica inventario | Parcial: rechazo y stock posterior comprobados; falta comparar ventas y movimientos antes y después. |
| PF07 | RF07 | Crear pedido con cliente y 2 productos; avanzar su estado | Pedido guardado, detalle consultable y estados válidos | Pendiente |
| PF08 | RF08–RF10 | Registrar producción con 1 producto y 2 insumos | Producción y consumos guardados, producto aumenta e insumos disminuyen | Pendiente |
| PF09 | RF08–RF10, RNF04 | Registrar producción con consumo superior al stock | No hay producción, consumo ni cambio de inventario persistido | Pendiente |
| PF10 | RF11 | Consultar inventario | Stock actual de productos e insumos | Pendiente |
| PF11 | RF12–RF13 | Registrar abastecimiento con proveedor y 2 insumos | Abastecimiento y detalles guardados; ambos insumos aumentan | Pendiente |
| PF12 | RF14 | Consultar ventas y abrir un detalle | Historial con fecha, totales, cantidades y precios | Pendiente |
| PF13 | RF15 | Consultar movimientos después de PF05, PF08 y PF11 | Salidas y entradas con fecha y referencia de origen | Pendiente |
| PF14 | RNF03 | Usar menú, formularios y tablas con teclado y escala móvil | Etiquetas asociadas, foco visible y tablas navegables | Pendiente |

## Consultas de comprobación

Las siguientes consultas permiten contrastar las operaciones y sus existencias en MySQL.

```sql
USE ashuquito_db;
SELECT * FROM venta ORDER BY fecha DESC;
SELECT * FROM detalle_venta ORDER BY id DESC;
SELECT p.nombre, i.cantidad_disponible FROM inventario_producto i JOIN producto p ON p.id=i.producto_id;
SELECT s.nombre, i.cantidad_disponible FROM inventario_insumo i JOIN insumo s ON s.id=i.insumo_id;
SELECT * FROM movimiento_producto ORDER BY fecha DESC;
SELECT * FROM movimiento_insumo ORDER BY fecha DESC;
SELECT * FROM produccion ORDER BY fecha DESC;
SELECT * FROM consumo_insumo ORDER BY id DESC;
SELECT * FROM abastecimiento ORDER BY fecha DESC;
SELECT * FROM detalle_abastecimiento ORDER BY id DESC;
```

Cada resultado funcional se registra con su fecha, datos iniciales, acción realizada, resultado obtenido y evidencia. En las operaciones rechazadas se comparan las existencias y los registros de la operación antes y después del intento.
