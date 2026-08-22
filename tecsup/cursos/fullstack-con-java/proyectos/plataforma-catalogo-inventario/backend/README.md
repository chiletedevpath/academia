# Plataforma de Catálogo e Inventario

Backend académico de la **Plataforma de Catálogo e Inventario**, desarrollado con dos microservicios Spring Boot durante el curso Fullstack con Java de Tecsup. Un servicio administra productos y existencias; el otro controla pedidos y consulta el catálogo para aplicar sus reglas.

## Servicios

| Aplicación | Módulo técnico | Responsabilidad | Puerto |
|---|---|---|---|
| Catálogo de productos API | `ms-productos` | Productos, precios y existencias | `8080` |
| Pedidos del catálogo API | `ms-pedidos` | Pedidos y seguimiento de estado | `8081` |

Los nombres técnicos de las carpetas se conservan por convención de microservicios. Los nombres públicos de Spring y la documentación emplean la misma terminología que la interfaz web.

## Tecnologías

- Java 17.
- Spring Boot 4.
- Spring Web MVC, Validation y Data JPA.
- PostgreSQL en ejecución local.
- H2 persistente en desarrollo y en memoria durante las pruebas.

## Configuración local

Para desarrollo local, cada servicio crea automáticamente una base H2 persistente y no necesita configuración adicional. Para usar PostgreSQL, define las variables antes de iniciarlo:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/catalogo_productos"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "tu_clave"
$env:PORT = "8080"
$env:CORS_ALLOWED_ORIGIN = "http://localhost:5173"
```

Para pedidos, cambia la base a `catalogo_pedidos` y el puerto a `8081`.

## Ejecución

En dos terminales independientes:

```powershell
cd ms-productos
.\mvnw.cmd spring-boot:run
```

```powershell
cd ms-pedidos
.\mvnw.cmd spring-boot:run
```

## Validación

```powershell
cd ms-productos
.\mvnw.cmd test

cd ..\ms-pedidos
.\mvnw.cmd test
```

La ejecución local y las pruebas funcionan con H2 sin variables de PostgreSQL. Cuando `DB_URL` está definida, el servicio utiliza la conexión PostgreSQL indicada.

## Integración con la web

El módulo `../frontend` consume `/api/productos` mediante el proxy de Vite hacia `http://localhost:8080`. Los campos compartidos son `id`, `nombre`, `descripcion`, `precio`, `stock` y `estado`.

## Estado real

- `ms-productos`: integrado con el frontend y funcional de extremo a extremo.
- `ms-pedidos`: API funcional consumida por la pantalla de pedidos; consulta directamente a `ms-productos` para validar existencia, estado, stock y precio.
- PostgreSQL: compatible mediante variables de entorno, pero la ejecución académica reproducible usa H2 por defecto.

El backend integra ambos servicios durante la creación y el seguimiento de pedidos. Confirmar reserva existencias y cancelar un pedido confirmado o en preparación las repone.
