<!-- Plantilla: CDP-G01 | Versión: 1.0.0 -->

# Glosario — Gestión de Ventas con Patrones de Diseño

Referencia de los términos técnicos utilizados en el proyecto, sus definiciones y su aplicación en la implementación.

## Patrones creacionales

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Builder | Patrón que permite construir objetos mediante etapas sucesivas, separando su construcción de su representación final. | `ComprobanteVentaBuilder` construye el encabezado, detalle, totales y mensaje final del comprobante. | [1] |
| Factory Method | Patrón que define una operación de creación y delega su implementación a las subclases. | `ProductoFactory` define `crearProducto()`, implementado por `ConstruccionFactory`, `ElectricoFactory`, `HerramientaFactory` y `PinturaFactory`. | [1] |
| Singleton | Patrón que restringe la creación de instancias de una clase y proporciona un punto de acceso compartido. | `ConfiguracionSistema` centraliza el nombre, versión, moneda y tasa de IGV del sistema. | [1] |

## Patrones estructurales

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Adapter | Patrón que permite la colaboración entre componentes cuyas interfaces son incompatibles. | `FacturacionExternaAdapter` transforma los datos de `Venta` en los parámetros requeridos por `ServicioFacturacionExterna`. | [1] |
| Facade | Patrón que proporciona una interfaz simplificada para utilizar las operaciones de un subsistema. | `VentaFacade` centraliza el registro de productos, ejecución de comandos, generación de comprobantes y exportación de ventas. | [1] |

## Patrones de comportamiento

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Command | Patrón que representa una solicitud u operación mediante un objeto independiente. | `ConfirmarVentaCommand` y `AnularVentaCommand` encapsulan las operaciones definidas mediante `ComandoVenta`. | [1] |
| Observer | Patrón que establece un mecanismo de suscripción para notificar eventos a los objetos interesados. | `Venta` notifica a los observadores después de descontar existencias; `AlertaStockObserver` comprueba si corresponde emitir una alerta. | [1] |
| State | Patrón que permite modificar el comportamiento de un objeto según su estado interno. | `EstadoVentaCreada`, `EstadoVentaConfirmada` y `EstadoVentaAnulada` determinan las operaciones permitidas sobre una venta. | [1] |

## Principios GRASP

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Bajo acoplamiento (Low Coupling) | Principio que busca reducir las dependencias entre componentes para facilitar su modificación y mantenimiento. | Uso de las interfaces `ExportadorVenta`, `ComandoVenta`, `StockObserver` y `EstadoVenta`. | [2] |
| Controlador (Controller) | Principio que asigna la coordinación de las operaciones del sistema a un objeto responsable del caso de uso. | `VentaController` recibe las operaciones de venta y delega su ejecución a `VentaFacade`. | [2] |
| Experto en información (Information Expert) | Principio que asigna una responsabilidad al objeto que dispone de la información necesaria para cumplirla. | `Producto` administra existencias, `DetalleVenta` calcula su subtotal y `Venta` calcula los importes generales. | [2] |
| GRASP (General Responsibility Assignment Software Patterns) | Conjunto de principios y patrones que orientan la asignación de responsabilidades entre objetos. | Distribución de responsabilidades entre entidades, controladores e interfaces del sistema. | [2] |

## Dominio comercial

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Comprobante de pago | Documento que acredita una operación comercial conforme a las disposiciones tributarias correspondientes. | `ComprobanteVenta` representa un comprobante exclusivamente demostrativo, sin validez tributaria. | [5] |
| Detalle de venta | Registro individual que identifica un producto, su cantidad y el importe correspondiente dentro de una venta. | `DetalleVenta` conserva el producto, la cantidad y el precio unitario utilizado durante la operación. | [2] |
| IGV (Impuesto General a las Ventas) | Impuesto peruano aplicable a determinadas operaciones de venta de bienes y prestación de servicios, entre otras operaciones gravadas. | `ConfiguracionSistema` establece una tasa del 18 % para el cálculo demostrativo realizado por `Venta`. | [4] |
| Stock | Cantidad de unidades disponibles de un producto. | `Producto` valida, descuenta y repone existencias durante las operaciones de venta. | [3] |
| Stock mínimo | Umbral de existencias utilizado para identificar una disponibilidad reducida y advertir la necesidad de reposición. | `Producto.estaBajoStock()` comprueba si las existencias son iguales o inferiores al límite configurado. | [3] |

## Referencias

1. Refactoring.Guru. (s. f.). _Design Patterns in Java_. https://refactoring.guru/design-patterns/java
2. Larman, C. (2004). _Applying UML and Patterns: An Introduction to Object-Oriented Analysis and Design and Iterative Development_ (3.ª ed., capítulos 17 y 18). Pearson. https://www.oreilly.com/library/view/applying-uml-and/0131489062/
3. IBM. (s. f.). _Item thresholds_. IBM Documentation. https://www.ibm.com/docs/en/sip?topic=service-item-thresholds
4. SUNAT. (s. f.). _Impuesto General a las Ventas_. https://emprender.sunat.gob.pe/principales-impuestos/impuesto-general-las-ventas-igv/impuesto-general-las-ventas
5. SUNAT. (s. f.). _Concepto de comprobante de pago_. https://orientacion.sunat.gob.pe/01-concepto-de-comprobante-de-pago-0

## Documentación

- [Gestión de Ventas con Patrones de Diseño](README.md).
