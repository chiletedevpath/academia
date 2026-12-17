# Arquitectura del sistema

## Diseño arquitectónico

El sistema utiliza una arquitectura en capas basada en el patrón Modelo-Vista-Controlador (MVC). Spring MVC gestiona las solicitudes HTTP, Thymeleaf genera las vistas y Spring Data JPA administra el acceso a MySQL mediante Hibernate.

```mermaid
flowchart TD
    A[Navegador web] --> B[Controladores MVC]
    B --> C[Servicios]
    B --> D[Repositorios]
    C --> D
    D --> E[(MySQL)]
    B --> F[Vistas Thymeleaf]
    F --> A
```

### Responsabilidades

| Componente   | Responsabilidad                                                           |
| ------------ | ------------------------------------------------------------------------- |
| `controller` | Procesar solicitudes, recibir formularios y seleccionar vistas.           |
| `dto`        | Transportar los datos de las operaciones ingresadas mediante formularios. |
| `service`    | Validar reglas de negocio y coordinar operaciones transaccionales.        |
| `repository` | Consultar y persistir entidades mediante `JpaRepository`.                 |
| `model`      | Representar las entidades y relaciones del dominio.                       |
| `config`     | Inicializar los datos de demostración.                                    |
| `templates`  | Generar formularios, listados y detalles mediante Thymeleaf.              |

Los repositorios cumplen la responsabilidad de acceso a datos del patrón DAO. Las escrituras se coordinan desde los servicios, mientras que algunos controladores consultan directamente los repositorios para recuperar catálogos e indicadores.

## Trazabilidad de requerimientos

Los siguientes identificadores corresponden a los requerimientos funcionales y casos de uso establecidos en el informe académico del proyecto.

| Requerimiento | Caso de uso | Módulo             | Ruta                        |
| ------------- | ----------- | ------------------ | --------------------------- |
| RF01          | CUS01       | Productos          | `/productos`                |
| RF02          | CUS02       | Insumos            | `/insumos`                  |
| RF03          | CUS03       | Clientes           | `/clientes`                 |
| RF04          | CUS04       | Proveedores        | `/proveedores`              |
| RF05–RF06     | CUS05       | Registro de ventas | `/ventas/nueva`             |
| RF07          | CUS06       | Pedidos            | `/pedidos`                  |
| RF08, RF10    | CUS07       | Producción         | `/produccion/nueva`         |
| RF09          | CUS08       | Consumo de insumos | `/produccion/{id}/consumos` |
| RF11          | CUS09       | Inventario         | `/inventario`               |
| RF12–RF13     | CUS10       | Abastecimiento     | `/abastecimientos/nuevo`    |
| RF14          | CUS11       | Consulta de ventas | `/ventas`                   |
| RF15          | CUS12       | Movimientos        | `/movimientos`              |

El consumo de insumos se registra como parte de la producción. Su ruta permite consultar los insumos utilizados en una operación existente.

## Reglas de negocio

### Catálogos

`CatalogoService` administra productos, insumos, clientes y proveedores. Valida los campos obligatorios, las longitudes de texto y los precios de los productos.

Al registrar un producto o insumo sin inventario asociado, se crea su registro de existencias con cantidad inicial cero.

### Abastecimiento

`AbastecimientoService` registra el proveedor, los insumos recibidos, sus cantidades y costos unitarios.

- Cada insumo puede aparecer una sola vez por abastecimiento.
- Las cantidades deben ser positivas.
- El costo unitario debe ser mayor o igual a cero.
- Las existencias de insumos aumentan al completar la operación.

### Producción

`ProduccionService` registra el producto elaborado, la cantidad obtenida y los insumos consumidos.

- El producto debe estar activo.
- Se requiere al menos un insumo.
- Las cantidades repetidas de un mismo insumo se acumulan.
- Se descuentan los insumos consumidos y se incrementan las existencias del producto elaborado.

### Ventas

`VentaService` registra la venta, sus detalles y el importe total.

- Las cantidades de productos repetidos se acumulan.
- Solo se admiten productos activos.
- Los precios se recuperan desde la base de datos.
- El importe definitivo se calcula en el servidor.
- Las existencias se descuentan mediante `InventarioService`.

### Pedidos

`PedidoService` registra los productos solicitados por un cliente, su fecha de entrega y el seguimiento de su estado.

Los pedidos no reservan ni descuentan existencias. La salida de productos corresponde al registro de una venta independiente.

Las transiciones permitidas se describen en el [modelo de estados del README](../README.md#estados-de-los-pedidos).

## Integridad del inventario

`InventarioService` centraliza las entradas y salidas de productos e insumos.

Los servicios de abastecimiento, producción y ventas utilizan `@Transactional` para agrupar sus modificaciones dentro de una misma transacción.

```mermaid
flowchart TD
    A[Registrar operación] --> B[Validar datos]
    B --> C[Guardar operación y detalles]
    C --> D[Bloquear registros de inventario]
    D --> E{Existencias suficientes en las salidas}
    E -->|Sí o entrada| F[Actualizar existencias]
    F --> G[Registrar movimientos]
    G --> H[Confirmar transacción]
    E -->|No| I[Revertir transacción]
```

Los repositorios `InventarioProductoRepository` e `InventarioInsumoRepository` utilizan `PESSIMISTIC_WRITE` para bloquear los registros de inventario durante su modificación.

Los movimientos mantienen una referencia textual a la operación de origen, como `VENTA-id` o `PRODUCCION-id`.

### Cantidades e importes

| Dato                       | Representación                     |
| -------------------------- | ---------------------------------- |
| Cantidad de productos      | `Integer`                          |
| Cantidad de insumos        | `BigDecimal`, hasta tres decimales |
| Precios y costos unitarios | `BigDecimal`, hasta dos decimales  |
| Importes de venta          | `BigDecimal`                       |

### Alertas de existencias

| Elemento  | Umbral                        |
| --------- | ----------------------------- |
| Productos | 10 unidades o menos           |
| Insumos   | Cantidad igual o inferior a 5 |

Los umbrales son fijos. En los insumos se aplica el mismo valor independientemente de su unidad de medida.

## Persistencia

El modelo relacional utiliza MySQL con tablas InnoDB, claves primarias autoincrementales, claves foráneas y restricciones de unicidad para los registros de inventario.

El esquema físico se encuentra en [`database/ashuquito_db.sql`](../database/ashuquito_db.sql).

El script crea las tablas que todavía no existen, sin eliminar registros ni modificar estructuras existentes.

Hibernate utiliza `ddl-auto=update`. Las restricciones declaradas en las entidades JPA no reproducen necesariamente todas las restricciones `CHECK` y `NOT NULL` del script SQL.

`DataInitializer` incorpora cuatro productos con existencias de demostración cuando el catálogo de productos está vacío. Estas existencias iniciales no generan movimientos de inventario.

## Interfaz y entorno de ejecución

Las vistas Thymeleaf presentan los módulos mediante un menú lateral adaptable. JavaScript permite agregar y retirar líneas de los formularios, mantener sus índices y realizar búsquedas en los listados.

La aplicación se ejecuta mediante el servidor web integrado de Spring Boot y se comunica con MySQL mediante JDBC.

El entorno está destinado a la ejecución local, sin autenticación de usuarios ni TLS en la conexión MySQL incluida.

## Documentación

- [Sistema Panadería Ashuquito](../README.md).
- [Guía de ejecución local](operacion-local.md).
- [Pruebas del sistema](PRUEBAS.md).
