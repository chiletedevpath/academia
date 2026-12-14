# Catálogo de productos API

Microservicio desarrollado con Spring Boot para administrar los productos del catálogo, sus precios, disponibilidad y existencias. Proporciona servicios REST utilizados por la interfaz web y el microservicio de pedidos.

## Funcionalidades

- Registro, consulta, edición y eliminación de productos.
- Administración de precios y existencias.
- Control del estado y disponibilidad de productos.
- Reserva y liberación de existencias.
- Validación de datos y manejo centralizado de errores.
- Control de concurrencia en las operaciones de stock.

## Contrato REST

| Método | Endpoint                             | Descripción                              |
| ------ | ------------------------------------ | ---------------------------------------- |
| POST   | `/api/productos`                     | Registrar un producto.                   |
| GET    | `/api/productos`                     | Listar productos.                        |
| GET    | `/api/productos/{id}`                | Consultar un producto por identificador. |
| PUT    | `/api/productos/{id}`                | Actualizar un producto.                  |
| DELETE | `/api/productos/{id}`                | Eliminar un producto.                    |
| PATCH  | `/api/productos/{id}/stock/reservar` | Reservar unidades del inventario.        |
| PATCH  | `/api/productos/{id}/stock/liberar`  | Reponer unidades al inventario.          |

### Registro de productos

Ejemplo de solicitud `POST /api/productos`:

```json
{
  "nombre": "Teclado mecánico",
  "descripcion": "Teclado compacto con conexión USB",
  "precio": 159.9,
  "stock": 12,
  "estado": true
}
```

### Operaciones de stock

Los endpoints de reserva y liberación reciben la cantidad de unidades que se debe descontar o reponer:

```json
{
  "cantidad": 2
}
```

## Reglas de negocio

- Los datos del producto deben cumplir las restricciones de validación establecidas.
- La reserva de existencias está condicionada a la disponibilidad de stock.
- La reserva utiliza bloqueo pesimista para controlar el acceso concurrente y evitar que dos operaciones consuman simultáneamente las mismas unidades.
- La liberación de existencias repone las unidades previamente reservadas.
- El microservicio mantiene la información del catálogo utilizada durante el registro y seguimiento de pedidos.

### Respuestas HTTP

| Código HTTP                 | Descripción                                                        |
| --------------------------- | ------------------------------------------------------------------ |
| `200 OK`                    | Consulta, actualización o ajuste de stock realizado correctamente. |
| `201 Created`               | Producto registrado correctamente.                                 |
| `204 No Content`            | Producto eliminado correctamente.                                  |
| `400 Bad Request`           | Datos del producto o cantidad de stock inválidos.                  |
| `404 Not Found`             | Producto no encontrado.                                            |
| `409 Conflict`              | Producto inactivo o stock insuficiente durante la reserva.         |
| `500 Internal Server Error` | Error interno del servicio.                                        |

Las respuestas gestionadas por el manejador de excepciones incluyen el campo `mensaje`, utilizado por el frontend para informar al usuario.

## Tecnologías y recursos

- Java 17.
- Spring Boot 4.0.6.
- Spring Web MVC.
- Spring Data JPA.
- Jakarta Bean Validation.
- H2 y PostgreSQL.
- Maven Wrapper.

## Configuración

El microservicio utiliza H2 como base de datos predeterminada, con almacenamiento persistente durante el desarrollo.

Las siguientes variables permiten configurar la persistencia, el puerto y el origen permitido para las solicitudes del frontend:

| Variable              | Valor de ejemplo                                      |
| --------------------- | ----------------------------------------------------- |
| `DB_URL`              | `jdbc:postgresql://localhost:5432/catalogo_productos` |
| `DB_USERNAME`         | `postgres`                                            |
| `DB_PASSWORD`         | `clave_local`                                         |
| `PORT`                | `8080`                                                |
| `CORS_ALLOWED_ORIGIN` | `http://localhost:5173`                               |

La configuración de PostgreSQL es opcional.

## Ejecución

Desde el directorio `ms-productos/`:

```powershell
.\mvnw.cmd spring-boot:run
```

El microservicio está disponible en `http://localhost:8080` con la configuración predeterminada.

## Validación

Las cuatro pruebas automatizadas del microservicio fueron ejecutadas satisfactoriamente, comprobando la carga del contexto de Spring y las operaciones de stock.

La integración con el servicio de pedidos fue validada mediante la confirmación y cancelación de pedidos, comprobando la reserva y reposición de existencias.

Para ejecutar las pruebas:

```powershell
.\mvnw.cmd test
```

## Documentación

- [API de pedidos](../ms-pedidos/README.md).
- [Backend](../README.md).
- [Documentación principal](../../README.md).
