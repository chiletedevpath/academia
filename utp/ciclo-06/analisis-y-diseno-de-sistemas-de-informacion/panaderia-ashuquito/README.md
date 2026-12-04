# Sistema Panadería Ashuquito

Aplicación web para gestionar ventas, pedidos, producción y abastecimiento con un inventario compartido de productos e insumos.

## Contexto académico

| Campo | Detalle |
|---|---|
| Institución | UTP |
| Curso | Análisis y Diseño de Sistemas de Información |
| Ciclo | 06 |
| Autor | Adrián Iván Pisco Soto |

## Objetivo

Registrar las operaciones de la panadería en un solo sistema y consultar cómo afectan las existencias.

## Alcance funcional

- Gestión de productos, insumos, clientes y proveedores.
- Ventas con varios productos y descuento de existencias.
- Pedidos con fecha de entrega y seguimiento de estados.
- Registro de producción, consumo de insumos y abastecimiento.
- Consulta de movimientos y alertas de existencias bajas.

## Conceptos aplicados

Java 17, Spring Boot, Thymeleaf y Spring Data JPA. La aplicación separa controladores, servicios, repositorios y entidades. MySQL almacena los datos de ejecución y H2 se usa en las pruebas. [Ver arquitectura](docs/ARQUITECTURA.md)

## Componentes principales

| Carpeta | Contenido |
| --- | --- |
| `src/main/` | Aplicación, vistas y recursos web. |
| `src/test/` | Pruebas de integración. |
| `database/` | Esquema inicial MySQL. |
| `docs/` | Arquitectura, operación local y pruebas. |

## Ejecución local

Requiere JDK 17 o superior, Maven 3.9 y MySQL 8. La guía explica cómo cargar el esquema, configurar la conexión y arrancar la aplicación. [Ver guía de operación local](docs/operacion-local.md)

## Validación académica

La copia académica superó las tres pruebas de integración con H2 en memoria. El recorrido con MySQL queda pendiente. [Ver escenarios de prueba](docs/PRUEBAS.md)

## Estado

En desarrollo. La aplicación incluye datos de demostración para recorrer los flujos principales.

## Fuera de alcance

La entrega está pensada para uso local. Quedan fuera la autenticación, la facturación electrónica, la contabilidad y la reserva automática de stock al registrar pedidos.

## Mejoras futuras

Validar el recorrido completo con MySQL y documentar con capturas los flujos de venta, producción y abastecimiento.

## Relación con Chilete DevPath

El caso de la panadería permite seguir cómo una venta descuenta productos y cómo la producción consume insumos del mismo inventario.
