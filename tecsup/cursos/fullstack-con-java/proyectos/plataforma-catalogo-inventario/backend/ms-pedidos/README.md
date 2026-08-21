# Pedidos del catálogo API

Microservicio encargado de registrar pedidos asociados a los productos del catálogo y controlar su avance.

Antes de guardar un pedido, consulta `ms-productos` para comprobar que el producto exista, esté activo y tenga stock suficiente. El nombre y el precio se obtienen del catálogo; no se aceptan desde el cliente.

## Contrato REST

```http
POST   /api/pedidos
GET    /api/pedidos
GET    /api/pedidos/{id}
PATCH  /api/pedidos/{id}/estado
DELETE /api/pedidos/{id}
```

Ejemplo de creación:

```json
{
  "cliente": "Ana Torres",
  "correoCliente": "ana@example.com",
  "productoId": 1,
  "cantidad": 2
}
```

Estados permitidos: `PENDIENTE`, `CONFIRMADO`, `EN_PREPARACION`, `ENTREGADO` y `CANCELADO`.

Transiciones permitidas:

```text
PENDIENTE -> CONFIRMADO | CANCELADO
CONFIRMADO -> EN_PREPARACION | CANCELADO
EN_PREPARACION -> ENTREGADO | CANCELADO
```

Confirmar reserva stock en `ms-productos`. Cancelar un pedido confirmado o en preparación repone las unidades. Los pedidos entregados y cancelados son estados finales. Solo pueden eliminarse pedidos pendientes o cancelados.

El servicio consulta `GET /api/productos/{id}`, copia el nombre y precio vigentes, calcula el total, asigna `PENDIENTE` y genera la fecha automáticamente.

La creación responde `409 Conflict` cuando el producto está inactivo o no tiene stock suficiente, y `503 Service Unavailable` cuando el catálogo no está accesible.

## Variables

Son opcionales. Sin ellas, el servicio utiliza una base H2 local persistente.

```env
DB_URL=jdbc:postgresql://localhost:5432/catalogo_pedidos
DB_USERNAME=postgres
DB_PASSWORD=clave_local
PORT=8081
CORS_ALLOWED_ORIGIN=http://localhost:5173
PRODUCTOS_API_URL=http://localhost:8080
```

## Comandos

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd test
```
