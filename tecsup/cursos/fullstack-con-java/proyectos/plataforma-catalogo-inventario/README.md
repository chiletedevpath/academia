<!-- Plantilla: CDP-R03 | Versión: 1.1.0 -->

# Plataforma de Catálogo e Inventario

Aplicación web para administrar productos, controlar existencias y gestionar pedidos. Integra una interfaz React con dos microservicios Spring Boot que coordinan las operaciones del catálogo y el ciclo de vida de los pedidos.

Forma parte de la colección de proyectos Tecsup de Chilete DevPath.

## Funcionalidades

- Registro, consulta, edición, búsqueda y eliminación de productos.
- Control de precios, disponibilidad y existencias.
- Registro y búsqueda de pedidos por cliente, producto o estado.
- Seguimiento de pedidos mediante transiciones de estado controladas.
- Reserva de existencias al confirmar pedidos y reposición al cancelar pedidos confirmados o en preparación.
- Validación de datos y presentación de mensajes de operación y error.

## Arquitectura del sistema

| Componente | Responsabilidad | Puerto local |
| --- | --- | --: |
| [Frontend](frontend/) | Interfaz de gestión de productos y pedidos. | 5173 |
| [ms-productos](backend/ms-productos/) | Catálogo, precios y control de existencias. | 8080 |
| [ms-pedidos](backend/ms-pedidos/) | Registro, valoración y seguimiento de pedidos. | 8081 |

El frontend consume las API REST mediante el proxy de Vite. El servicio de pedidos consulta al catálogo y solicita los ajustes de stock correspondientes. Cada microservicio utiliza su propia base de datos.

## Tecnologías y recursos

- Java 17 y Spring Boot 4.0.6.
- React 19.2.6, JavaScript y Vite 8.0.13.
- Spring Web MVC, Data JPA, Validation y RestClient.
- H2 y PostgreSQL.
- Maven Wrapper, npm y ESLint.

## Requisitos

- Windows para el inicio conjunto mediante `dev:full`.
- JDK 17.
- Node.js 22.13 o una versión posterior compatible de la rama 22; npm.
- Conexión a Internet para descargar dependencias durante la instalación inicial, si no están disponibles localmente.
- Puertos 5173, 8080 y 8081 disponibles.

No se requiere instalar Maven ni PostgreSQL para la ejecución local con H2.

## Instalación y ejecución

Desde la raíz del proyecto, en PowerShell:

```powershell
cd frontend
npm ci
npm run dev:full
```

Abrir [http://localhost:5173](http://localhost:5173). El comando inicia los dos microservicios y la interfaz. Para detener los procesos, utilizar `Ctrl+C`.

Registrar un producto activo con stock disponible, crear un pedido y utilizar las acciones de seguimiento para confirmar, preparar, entregar o cancelar según su estado.

## Validación

| Comprobación                                    | Resultado                                 |
| ----------------------------------------------- | ----------------------------------------- |
| Frontend: análisis con ESLint y compilación     | Correctos                                 |
| Microservicio de productos                      | 4 pruebas aprobadas con H2                |
| Microservicio de pedidos                        | 8 pruebas aprobadas con H2                |
| Creación, confirmación y cancelación de pedidos | Reserva y reposición de stock comprobadas |

Los comandos para reproducir las pruebas se encuentran en la documentación de cada componente.

Estos resultados no acreditan un recorrido completo en navegador ni una ejecución sobre PostgreSQL.

## Limitaciones

- No incorpora autenticación, autorización, administración de usuarios ni procesamiento de pagos.
- Las operaciones entre microservicios no cuentan con garantías transaccionales distribuidas ni mecanismos de compensación ante fallos parciales.
- Está destinado al entorno académico local; no debe exponerse como API pública sin incorporar controles de seguridad.
- No cuenta con una suite automatizada de pruebas de extremo a extremo en navegador.

## Documentación

- [Frontend: configuración y comandos](frontend/README.md).
- [Backend: arquitectura, persistencia y configuración](backend/README.md).
- [API de productos](backend/ms-productos/README.md).
- [API de pedidos](backend/ms-pedidos/README.md).

## Procedencia

Proyecto académico desarrollado durante el curso Fullstack con Java de Tecsup e incorporado a la colección de proyectos de Chilete DevPath.
