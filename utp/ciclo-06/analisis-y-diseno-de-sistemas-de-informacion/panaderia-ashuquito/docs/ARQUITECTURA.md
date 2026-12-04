# Arquitectura del sistema

La aplicación sigue una arquitectura en capas y utiliza MVC para atender las solicitudes del navegador. Thymeleaf genera las vistas, los controladores reciben los formularios y los servicios ejecutan las operaciones del negocio. La persistencia se realiza mediante Spring Data JPA y MySQL.

## Componentes

| Componente | Responsabilidad |
|---|---|
| `controller` | Recibir solicitudes, procesar formularios y seleccionar vistas. |
| `dto` | Transportar los datos de los formularios. |
| `service` | Validar reglas y coordinar las operaciones transaccionales. |
| `repository` | Consultar y guardar entidades mediante interfaces `JpaRepository`. |
| `model` | Representar las entidades y sus relaciones. |
| `templates` | Presentar formularios, listados y detalles con Thymeleaf. |

Los repositorios cumplen la función de acceso a datos del patrón DAO. Las escrituras se coordinan desde los servicios; algunos controladores consultan directamente los repositorios para cargar catálogos y detalles.

## Módulos y requerimientos

Los códigos corresponden a los requerimientos y casos de uso del informe del proyecto.

| Requerimiento | Caso de uso | Módulo | Ruta |
|---|---|---|---|
| RF01 | CUS01 | Productos | `/productos` |
| RF02 | CUS02 | Insumos | `/insumos` |
| RF03 | CUS03 | Clientes | `/clientes` |
| RF04 | CUS04 | Proveedores | `/proveedores` |
| RF05–RF06 | CUS05 | Registro de ventas | `/ventas/nueva` |
| RF07 | CUS06 | Pedidos | `/pedidos` |
| RF08, RF10 | CUS07 | Producción | `/produccion/nueva` |
| RF09 | CUS08 | Consumo de insumos | `/produccion/{id}/consumos` |
| RF11 | CUS09 | Inventario | `/inventario` |
| RF12–RF13 | CUS10 | Abastecimiento | `/abastecimientos/nuevo` |
| RF14 | CUS11 | Consulta de ventas | `/ventas` |
| RF15 | CUS12 | Movimientos | `/movimientos` |

Los consumos se registran junto con la producción; la ruta de consumos permite consultar lo utilizado en una operación existente.

## Operaciones e inventario

Un abastecimiento registra el proveedor, los insumos recibidos, sus cantidades y costos unitarios. Al guardarlo, aumentan las existencias de insumos. Cada insumo aparece una sola vez en el abastecimiento.

Una producción registra el producto elaborado, las unidades obtenidas y los insumos consumidos. La operación descuenta los insumos y aumenta las existencias del producto. Si se repite un insumo en el formulario, sus cantidades se acumulan.

Una venta agrupa las cantidades de cada producto y calcula el total con los precios almacenados. `VentaService` guarda la venta y sus detalles; `InventarioService` descuenta las existencias y registra los movimientos con la referencia `VENTA-id`. El importe calculado en el navegador es orientativo: el servidor determina el total definitivo.

Estas tres operaciones utilizan `@Transactional`. Las filas del inventario se consultan con bloqueo pesimista de escritura antes de modificar sus cantidades. Una salida sin existencias suficientes provoca una excepción y la reversión de la transacción.

Los productos se manejan en unidades enteras y los insumos admiten hasta tres decimales. Los precios y costos unitarios admiten hasta dos decimales. Las cantidades de las operaciones deben ser positivas.

### Pedidos

Un pedido relaciona un cliente con los productos solicitados y una fecha de entrega. No reserva ni descuenta existencias; la salida se registra mediante una venta independiente.

El seguimiento avanza de `PENDIENTE` a `EN_PREPARACION`, `LISTO` y `ENTREGADO`. Desde cualquiera de los tres primeros estados se puede pasar a `CANCELADO`. Los estados entregado y cancelado no permiten nuevas transiciones.

### Alertas

El inicio muestra productos con 10 unidades o menos e insumos con cantidad igual o inferior a 5. Los umbrales son fijos; en los insumos se aplica el mismo valor para todas las unidades de medida.

## Persistencia

La base `ashuquito_db` contiene 16 tablas:

| Grupo | Tablas |
|---|---|
| Catálogos | `producto`, `insumo`, `cliente`, `proveedor` |
| Ventas y pedidos | `venta`, `detalle_venta`, `pedido`, `detalle_pedido` |
| Producción y abastecimiento | `produccion`, `consumo_insumo`, `abastecimiento`, `detalle_abastecimiento` |
| Inventario | `inventario_producto`, `inventario_insumo`, `movimiento_producto`, `movimiento_insumo` |

Todas las tablas tienen una clave primaria `id` autoincremental. Cada registro de inventario corresponde a un único producto o insumo. Los detalles y consumos se relacionan con sus operaciones mediante claves foráneas. Los movimientos guardan una referencia textual al origen de la entrada o salida.

El script `database/ashuquito_db.sql` crea la base y las tablas que todavía no existen. No modifica las tablas existentes ni carga datos del negocio. Hibernate utiliza `ddl-auto=update` para actualizar el esquema al iniciar la aplicación.

Algunas restricciones se expresan en distintas capas: la fecha de entrega es obligatoria en el servicio y en el SQL, pero su anotación JPA no declara `nullable=false`. Los CHECK del script tampoco están definidos en todas las entidades. Por ello, el esquema generado únicamente por Hibernate puede diferir en sus restricciones del creado con el script.

La carga inicial de productos se ejecuta cuando el catálogo está vacío. Sus existencias de ejemplo se guardan directamente y no generan movimientos de inventario.

## Interfaz y ejecución

Las vistas se organizan mediante un menú lateral que se adapta a pantallas pequeñas. Los formularios permiten agregar y quitar líneas; JavaScript mantiene los índices que utiliza Spring MVC para recibir las listas de productos e insumos. Los listados incluyen búsqueda de texto y desplazamiento horizontal cuando la tabla lo requiere.

La aplicación se ejecuta en una JVM con el servidor web integrado de Spring Boot. El navegador accede al puerto 8080 y la aplicación se conecta a MySQL mediante JDBC. La configuración incluida utiliza una conexión local sin TLS.
