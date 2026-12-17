<!-- Plantilla: CDP-R03 | Versión: 1.2.0 -->

# Gestión de Ventas con Patrones de Diseño

Aplicación de consola desarrollada en Java que representa el proceso de gestión de ventas de una ferretería mediante patrones de diseño, principios GRASP y programación orientada a objetos. Permite registrar productos en una venta, controlar existencias, calcular importes, gestionar estados y generar comprobantes demostrativos.

Forma parte de la colección de proyectos UTP de Chilete DevPath.

## Funcionalidades

- Creación de productos mediante fábricas especializadas por categoría.
- Registro de ventas asociadas a clientes y usuarios.
- Validación de cantidades y disponibilidad de stock.
- Descuento de existencias y emisión de alertas de stock mínimo.
- Cálculo de subtotales, IGV y total de venta.
- Confirmación y anulación de ventas mediante comandos.
- Reposición de existencias al anular una venta.
- Generación de comprobantes demostrativos.
- Exportación simulada de ventas confirmadas a un servicio de facturación externa.

## Arquitectura del sistema

La aplicación utiliza una organización modular por responsabilidades. `Main` inicializa los objetos y ejecuta el escenario demostrativo, mientras que `VentaController` coordina las operaciones mediante `VentaFacade`.

Las entidades del modelo administran las reglas de negocio relacionadas con productos, inventario, importes y estados. Los patrones de diseño separan las responsabilidades de creación, comportamiento e integración.

```mermaid
flowchart TD
    MAIN[Main] --> CONTROLLER[VentaController]
    MAIN --> FACTORY[ProductoFactory]
    CONTROLLER --> FACADE[VentaFacade]
    FACADE --> VENTA[Venta]
    FACADE --> COMMAND[ComandoVenta]
    FACADE --> BUILDER[ComprobanteVentaBuilder]
    FACADE --> ADAPTER[ExportadorVenta]
    VENTA --> STATE[EstadoVenta]
    VENTA --> OBSERVER[StockObserver]
    VENTA --> DETALLE[DetalleVenta]
    DETALLE --> PRODUCTO[Producto]
    FACTORY --> PRODUCTO
    ADAPTER --> SERVICIO[Servicio de facturación simulado]
```

### Patrones de diseño

| Clasificación | Patrón | Implementación |
| --- | --- | --- |
| Creacional | Singleton | `ConfiguracionSistema` centraliza la configuración del sistema. |
| Creacional | Factory Method | `ProductoFactory` y sus fábricas concretas crean productos por categoría. |
| Creacional | Builder | `ComprobanteVentaBuilder` construye comprobantes por partes. |
| Estructural | Adapter | `FacturacionExternaAdapter` adapta los datos de una venta al servicio externo simulado. |
| Estructural | Facade | `VentaFacade` simplifica el acceso a las operaciones del subsistema de ventas. |
| Comportamiento | Command | `ConfirmarVentaCommand` y `AnularVentaCommand` encapsulan operaciones sobre una venta. |
| Comportamiento | Observer | `StockObserver` y `AlertaStockObserver` permiten notificar cambios de stock. |
| Comportamiento | State | `EstadoVenta` y sus implementaciones administran el comportamiento según el estado de la venta. |

### Principios GRASP

| Principio | Aplicación |
| --- | --- |
| Experto en información | `Producto` administra existencias, `DetalleVenta` calcula subtotales y `Venta` calcula los importes generales. |
| Controlador | `VentaController` coordina las operaciones del caso de uso. |
| Bajo acoplamiento | Las operaciones se delegan a interfaces y componentes especializados. |

## Estructura del proyecto

El código fuente se encuentra organizado bajo el paquete `pe.edu.utp.gestionventas`.

| Paquete      | Responsabilidad                                          |
| ------------ | -------------------------------------------------------- |
| `adapter`    | Adaptación y exportación simulada de ventas.             |
| `app`        | Punto de entrada de la aplicación.                       |
| `builder`    | Construcción de comprobantes.                            |
| `command`    | Confirmación y anulación de ventas.                      |
| `config`     | Configuración general del sistema.                       |
| `controller` | Coordinación de las operaciones de venta.                |
| `facade`     | Interfaz simplificada del subsistema.                    |
| `factory`    | Creación de productos por categoría.                     |
| `modelo`     | Entidades, enumeraciones y reglas del dominio comercial. |
| `observer`   | Suscripción y notificación de cambios de stock.          |
| `state`      | Comportamiento asociado a los estados de una venta.      |

## Tecnologías y recursos

| Tecnología o recurso | Versión o referencia | Responsabilidad |
| --- | --- | --- |
| Java | Compatibilidad de compilación con Java 17 | Desarrollo de la aplicación. |
| OpenJDK | 21, entorno verificado | Compilación y ejecución. |
| Java Collections Framework | Java SE | Gestión de detalles de venta y observadores. |
| Patrones GoF | Ocho patrones de diseño | Organización y reutilización del diseño orientado a objetos. |
| GRASP | Principios de asignación de responsabilidades | Distribución de responsabilidades entre clases. |

El proyecto utiliza exclusivamente recursos de la biblioteca estándar de Java.

## Modelo de datos

| Entidad            | Responsabilidad                                              |
| ------------------ | ------------------------------------------------------------ |
| `Persona`          | Información común de clientes y usuarios.                    |
| `Cliente`          | Identificación y clasificación comercial del comprador.      |
| `Usuario`          | Representación del operador y su rol.                        |
| `Producto`         | Información comercial, precio, categoría y existencias.      |
| `Venta`            | Registro de detalles, importes, estados y observadores.      |
| `DetalleVenta`     | Producto, cantidad y precio unitario registrado en la venta. |
| `ComprobanteVenta` | Representación textual del comprobante generado.             |

### Estados de la venta

```mermaid
stateDiagram-v2
    [*] --> CREADA
    CREADA --> CONFIRMADA: Confirmar
    CREADA --> ANULADA: Anular
    CONFIRMADA --> ANULADA: Anular
    ANULADA --> [*]
```

Una venta creada admite el registro de productos. Una venta confirmada permite su exportación, mientras que una venta anulada impide nuevas confirmaciones y adiciones de productos.

## Requisitos

- JDK 17 o posterior.
- Terminal con acceso a los comandos `java` y `javac`.

No requiere bases de datos, gestores de dependencias ni servicios externos.

La clase `ConfiguracionSistema` establece la moneda en soles y una tasa de IGV del 18 % para el escenario demostrativo.

## Compilación y ejecución

Desde la raíz del proyecto, ejecutar en PowerShell:

```powershell
$fuentes = Get-ChildItem -Path src -Recurse -File -Filter *.java |
    Select-Object -ExpandProperty FullName

javac --release 17 -encoding UTF-8 -d out $fuentes

if ($LASTEXITCODE -eq 0) {
    java -cp out pe.edu.utp.gestionventas.app.Main
}
```

La aplicación ejecuta automáticamente una venta de ejemplo, registra los productos, actualiza el inventario, confirma la operación y genera el comprobante y la exportación simulada.

## Validación

La aplicación fue compilada con compatibilidad para Java 17 y ejecutada mediante OpenJDK 21.

| Comprobación                        | Resultado |
| ----------------------------------- | --------- |
| Compilación de los 32 archivos Java | Correcto  |
| Creación y registro de productos    | Correcto  |
| Notificación de stock mínimo        | Correcto  |
| Confirmación de la venta            | Correcto  |
| Generación del comprobante          | Correcto  |
| Exportación simulada                | Correcto  |

### Resultado del escenario VENTA001

| Producto                  | Cantidad | Precio unitario |  Subtotal |
| ------------------------- | -------: | --------------: | --------: |
| Barreta de acero          |        2 |       S/ 123,99 | S/ 247,98 |
| Pintura blanca de 1 galón |        4 |        S/ 38,00 | S/ 152,00 |
| Martillo de acero         |        3 |        S/ 25,00 |  S/ 75,00 |

| Concepto   |   Importe |
| ---------- | --------: |
| Subtotal   | S/ 474,98 |
| IGV (18 %) |  S/ 85,50 |
| Total      | S/ 560,48 |

El comprobante y la exportación simulada muestran el mismo importe total y el estado `CONFIRMADA`.

## Limitaciones

- La aplicación ejecuta un escenario académico precargado, sin formularios de registro interactivo.
- La información se administra en memoria y no se conserva al finalizar la ejecución.
- No incorpora autenticación ni autorización; los roles forman parte del modelo de datos.
- Los importes monetarios utilizan el tipo `double`.
- La facturación externa es simulada y no establece conexiones con servicios tributarios.
- Los comprobantes generados no tienen validez tributaria.

## Documentación

- [Glosario técnico](GLOSARIO.md).
- [Patrones de diseño](https://github.com/chiletedevpath/aprendizaje/tree/main/08-patrones).

## Procedencia

Proyecto académico desarrollado durante el quinto ciclo de Ingeniería de Sistemas e Informática de la Universidad Tecnológica del Perú (UTP), en el curso Patrones de Diseño.

Los datos utilizados son ficticios.
