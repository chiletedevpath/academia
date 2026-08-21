# Catálogo de productos API

Microservicio que alimenta el catálogo web con operaciones de productos e inventario.

## Contrato REST

```http
POST   /api/productos
GET    /api/productos
GET    /api/productos/{id}
PUT    /api/productos/{id}
DELETE /api/productos/{id}
PATCH  /api/productos/{id}/stock/reservar
PATCH  /api/productos/{id}/stock/liberar
```

Ejemplo de creación:

```json
{
  "nombre": "Teclado mecánico",
  "descripcion": "Teclado compacto con conexión USB",
  "precio": 159.90,
  "stock": 12,
  "estado": true
}
```

Las altas responden `201 Created`, las eliminaciones `204 No Content` y los errores incluyen un campo `mensaje` que el frontend presenta al usuario.

Los endpoints de stock reciben `{ "cantidad": 2 }`. La reserva utiliza bloqueo pesimista para evitar que dos confirmaciones consuman simultáneamente las mismas unidades.

## Variables

Son opcionales. Sin ellas, el servicio utiliza una base H2 local persistente.

```env
DB_URL=jdbc:postgresql://localhost:5432/catalogo_productos
DB_USERNAME=postgres
DB_PASSWORD=clave_local
PORT=8080
CORS_ALLOWED_ORIGIN=http://localhost:5173
```

## Comandos

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd test
```
