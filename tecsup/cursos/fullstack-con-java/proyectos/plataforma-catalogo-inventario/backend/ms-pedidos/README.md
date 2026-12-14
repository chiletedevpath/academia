# Pedidos del catálogo API

Microservicio desarrollado con Spring Boot para registrar, valorar y gestionar pedidos asociados a los productos del catálogo. Se comunica con `ms-productos` para validar la disponibilidad de productos y controlar las operaciones de stock.

## Funcionalidades

- Registro y consulta de pedidos.
- Validación de productos, disponibilidad y existencias.
- Cálculo del importe total del pedido.
- Seguimiento mediante transiciones de estado.
- Reserva y reposición de existencias.
- Eliminación controlada de pedidos.

## Contrato REST

| Método | Endpoint                   | Descripción                               |
| ------ | -------------------------- | ----------------------------------------- |
| POST   | `/api/pedidos`             | Registrar un pedido.                      |
| GET    | `/api/pedidos`             | Listar pedidos.                           |
| GET    | `/api/pedidos/{id}`        | Consultar un pedido por identificador.    |
| PATCH  | `/api/pedidos/{id}/estado` | Actualizar el estado de un pedido.        |
| DELETE | `/api/pedidos/{id}`        | Eliminar un pedido pendiente o cancelado. |

### Registro de pedidos

Ejemplo de solicitud `POST /api/pedidos`:

```json
{
  "cliente": "Ana Torres",
  "correoCliente": "ana@example.com",
  "productoId": 1,
  "cantidad": 2
}
```

El servicio obtiene el nombre y el precio vigente del producto desde `ms-productos`, calcula el importe total, asigna el estado `PENDIENTE` y genera automáticamente la fecha de registro.

### Actualización de estado

Ejemplo de solicitud `PATCH /api/pedidos/{id}/estado`:

```json
{
  "estado": "CONFIRMADO"
}
```

El nuevo estado debe corresponder a una transición permitida dentro del ciclo de vida del pedido.

## Reglas de negocio

- El producto debe existir, estar activo y disponer de stock suficiente.
- El nombre y el precio del producto se obtienen del catálogo, no de los datos enviados por el cliente.
- La confirmación de un pedido reserva las existencias correspondientes.
- La cancelación de un pedido confirmado o en preparación repone las unidades reservadas.
- Los pedidos entregados y cancelados no admiten nuevas transiciones de estado.
- Solo pueden eliminarse pedidos pendientes o cancelados.

### Ciclo de vida del pedido

| Estado actual    | Transiciones permitidas       |
| ---------------- | ----------------------------- |
| `PENDIENTE`      | `CONFIRMADO`, `CANCELADO`     |
| `CONFIRMADO`     | `EN_PREPARACION`, `CANCELADO` |
| `EN_PREPARACION` | `ENTREGADO`, `CANCELADO`      |
| `ENTREGADO`      | Estado final                  |
| `CANCELADO`      | Estado final                  |

### Respuestas HTTP

| Código HTTP | Descripción |
| --- | --- |
| `200 OK` | Consulta o actualización de estado realizada correctamente. |
| `201 Created` | Pedido registrado correctamente. |
| `204 No Content` | Pedido eliminado correctamente. |
| `400 Bad Request` | Datos de solicitud o estado inválidos. |
| `404 Not Found` | Pedido no encontrado. |
| `409 Conflict` | Producto no disponible, stock insuficiente, transición o eliminación no permitida. |
| `500 Internal Server Error` | Error interno del servicio. |
| `503 Service Unavailable` | Servicio de productos no disponible. |

Las respuestas de error incluyen el campo `mensaje`. Los errores de validación de campos incorporan información adicional en el campo `errores`.

## Tecnologías y recursos

- Java 17.
- Spring Boot 4.0.6.
- Spring Web MVC.
- Spring Data JPA.
- Jakarta Bean Validation.
- RestClient.
- H2 y PostgreSQL.
- Maven Wrapper.

## Configuración

El microservicio utiliza H2 como base de datos predeterminada, con almacenamiento persistente durante el desarrollo.

Las siguientes variables permiten configurar la persistencia, el puerto y la comunicación con el servicio de productos:

| Variable              | Valor de ejemplo                                    |
| --------------------- | --------------------------------------------------- |
| `DB_URL`              | `jdbc:postgresql://localhost:5432/catalogo_pedidos` |
| `DB_USERNAME`         | `postgres`                                          |
| `DB_PASSWORD`         | `clave_local`                                       |
| `PORT`                | `8081`                                              |
| `CORS_ALLOWED_ORIGIN` | `http://localhost:5173`                             |
| `PRODUCTOS_API_URL`   | `http://localhost:8080`                             |

La configuración de PostgreSQL es opcional.

## Ejecución

Desde el directorio `ms-pedidos/`:

```powershell
.\mvnw.cmd spring-boot:run
```

El microservicio está disponible en `http://localhost:8081` con la configuración predeterminada.

Para realizar las operaciones que dependen del catálogo, el microservicio de productos debe encontrarse en ejecución.

## Validación

Las ocho pruebas automatizadas del microservicio fueron ejecutadas satisfactoriamente, comprobando la carga del contexto de Spring, las reglas de negocio y las transiciones de estado de los pedidos.

La integración con el servicio de productos fue validada mediante la creación, confirmación y cancelación de pedidos, comprobando la reserva y reposición de existencias.

Para ejecutar las pruebas:

```powershell
.\mvnw.cmd test
```

## Documentación

- [API de productos](../ms-productos/README.md).
- [Backend](../README.md).
- [Documentación principal](../../README.md).
