# Backend — Plataforma de Catálogo e Inventario

Backend desarrollado con Spring Boot, compuesto por dos microservicios que administran el catálogo de productos, las existencias y el ciclo de vida de los pedidos mediante servicios REST.

## Arquitectura

| Microservicio | Responsabilidad | Puerto |
| --- | --- | --: |
| [ms-productos](ms-productos/) | Gestión de productos, precios, disponibilidad y existencias. | 8080 |
| [ms-pedidos](ms-pedidos/) | Registro, valoración y seguimiento de pedidos. | 8081 |

Cada microservicio dispone de su propia base de datos y una arquitectura por capas que separa controladores, servicios, repositorios, entidades y DTO.

El servicio de pedidos se comunica con el servicio de productos mediante RestClient para consultar información del catálogo y gestionar las operaciones de stock.

## Tecnologías y recursos

- Java 17.
- Spring Boot 4.0.6.
- Spring Web MVC.
- Spring Data JPA.
- Jakarta Bean Validation.
- RestClient.
- H2 y PostgreSQL.
- Maven Wrapper.
- JUnit y Mockito.

## Requisitos

- JDK 17.
- Puertos 8080 y 8081 disponibles.
- PostgreSQL, únicamente cuando se utilice como motor de persistencia alternativo.

## Configuración

Los microservicios utilizan H2 como base de datos predeterminada, con almacenamiento persistente durante el desarrollo y en memoria durante las pruebas.

Para utilizar PostgreSQL, configurar las siguientes variables de entorno:

| Variable              | Descripción                                         |
| --------------------- | --------------------------------------------------- |
| `DB_URL`              | URL de conexión a la base de datos.                 |
| `DB_USERNAME`         | Usuario de la base de datos.                        |
| `DB_PASSWORD`         | Contraseña de la base de datos.                     |
| `PORT`                | Puerto del microservicio.                           |
| `CORS_ALLOWED_ORIGIN` | Origen permitido para las solicitudes del frontend. |

Las bases de datos `catalogo_productos` y `catalogo_pedidos` deben crearse previamente en PostgreSQL. Hibernate genera o actualiza las tablas al iniciar cada microservicio.

La configuración debe realizarse en la terminal correspondiente a cada servicio.

Ejemplo de configuración en PowerShell para el servicio de productos:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/catalogo_productos"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "tu_clave"
$env:PORT = "8080"
$env:CORS_ALLOWED_ORIGIN = "http://localhost:5173"
```

Para el servicio de pedidos, utilizar la base de datos `catalogo_pedidos` y el puerto `8081`.

## Ejecución

Desde el directorio `backend/`, iniciar cada microservicio en una terminal independiente.

**Servicio de productos:**

```powershell
cd ms-productos
.\mvnw.cmd spring-boot:run
```

**Servicio de pedidos:**

```powershell
cd ms-pedidos
.\mvnw.cmd spring-boot:run
```

## Integración

El frontend consume ambos microservicios mediante el proxy de Vite.

| Ruta             | Servicio                |
| ---------------- | ----------------------- |
| `/api/productos` | `http://localhost:8080` |
| `/api/pedidos`   | `http://localhost:8081` |

El servicio de pedidos consulta el catálogo para validar la existencia, disponibilidad, precio y stock de los productos. La confirmación de un pedido reserva las existencias correspondientes, mientras que la cancelación de un pedido confirmado o en preparación las repone.

## Validación

Las pruebas automatizadas comprueban la carga del contexto de Spring, las operaciones de stock, las reglas de negocio y las transiciones de estado de los pedidos.

| Microservicio | Pruebas aprobadas |
| ------------- | ----------------: |
| ms-productos  |                 4 |
| ms-pedidos    |                 8 |
| **Total**     |            **12** |

Para ejecutar las pruebas desde el directorio `backend/`:

```powershell
cd ms-productos
.\mvnw.cmd test

cd ..\ms-pedidos
.\mvnw.cmd test
```

La integración entre ambos servicios fue validada mediante la creación, confirmación y cancelación de pedidos, comprobando la reserva y reposición de existencias.

## Documentación

- [API de productos](ms-productos/README.md).
- [API de pedidos](ms-pedidos/README.md).
- [Frontend](../frontend/README.md).
- [Documentación principal](../README.md).
