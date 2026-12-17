<!-- Plantilla: CDP-R03 | Versión: 1.2.0 -->

# JequeTech

Sistema web de gestión y seguimiento de órdenes de servicio técnico, desde la recepción de un equipo hasta su reparación y entrega al cliente.

## Funcionalidades

- Gestión de clientes y equipos.
- Administración de usuarios, técnicos y roles de acceso.
- Registro, búsqueda y seguimiento de órdenes de servicio.
- Asignación y reasignación de técnicos.
- Registro de diagnósticos y trabajos realizados.
- Control de estados de atención y entrega de equipos.
- Consulta del historial de órdenes y equipos.
- Registro de modificaciones, responsables y aclaraciones.

## Arquitectura del sistema

El sistema utiliza el patrón MVC de Spring, complementado con una capa de servicios y repositorios para separar la presentación, las reglas de negocio y la persistencia.

- **Vista:** plantillas Thymeleaf, Bootstrap y JavaScript.
- **Controlador:** recepción de solicitudes HTTP, validación de formularios y navegación.
- **Servicio:** gestión de las reglas de negocio, permisos y operaciones transaccionales.
- **Modelo:** representación de las entidades y estados del sistema.
- **Repositorio:** acceso y persistencia de datos mediante JPA e Hibernate.

```mermaid
flowchart TD
    U[Usuario] --> V[Thymeleaf y Bootstrap]
    V --> C[Controladores Spring MVC]
    C --> S[Servicios]
    S --> R[Repositorios JPA]
    R --> BD[(MySQL)]
    SEG[Spring Security] --> C
```

## Estructura del proyecto

| Componente                               | Descripción                                     |
| ---------------------------------------- | ----------------------------------------------- |
| `src/main/java/pe/jequetech/config/`     | Configuración de seguridad e inicialización.    |
| `src/main/java/pe/jequetech/controller/` | Controladores MVC y formularios.                |
| `src/main/java/pe/jequetech/model/`      | Modelos del dominio y enumeraciones.            |
| `src/main/java/pe/jequetech/service/`    | Servicios y reglas de negocio.                  |
| `src/main/java/pe/jequetech/repository/` | Contratos de persistencia e implementación JPA. |
| `src/main/resources/`                    | Configuración, plantillas y recursos estáticos. |
| `src/test/`                              | Pruebas automatizadas.                          |
| `database/`                              | Esquema MySQL y pruebas de integridad.          |
| `scripts/`                               | Arranque y verificación del sistema.            |
| `docs/`                                  | Documentación complementaria.                   |

## Tecnologías

| Tecnología        | Versión      | Responsabilidad                             |
| ----------------- | ------------ | ------------------------------------------- |
| Java              | 17           | Lenguaje de programación.                   |
| Spring Boot       | 4.0.8        | Configuración y ejecución de la aplicación. |
| Spring MVC        | —            | Gestión de solicitudes y vistas.            |
| Spring Security   | 7.0.7        | Autenticación y autorización.               |
| Thymeleaf         | 3.1.5        | Renderizado de plantillas HTML.             |
| Hibernate ORM     | 7.2.24.Final | Persistencia mediante JPA.                  |
| MySQL             | 8.4          | Gestión de datos relacionales.              |
| MySQL Connector/J | 9.7.0        | Conexión con la base de datos.              |
| Bootstrap         | 5.3.8        | Componentes visuales y diseño adaptable.    |
| Maven             | 3.9.12       | Gestión de dependencias y compilación.      |
| Docker Compose    | —            | Ejecución local de MySQL.                   |

Las versiones corresponden a la configuración del proyecto y a las dependencias incluidas en el artefacto generado.

## Modelo de datos

La base de datos contiene ocho tablas:

| Tabla               | Finalidad                                     |
| ------------------- | --------------------------------------------- |
| `cliente`           | Información de los clientes.                  |
| `tecnico`           | Información y disponibilidad de los técnicos. |
| `usuario`           | Cuentas, credenciales y roles.                |
| `equipo`            | Equipos registrados y sus propietarios.       |
| `orden_servicio`    | Recepción, asignación y estado de atención.   |
| `diagnostico`       | Evaluación técnica del equipo.                |
| `trabajo_realizado` | Trabajos registrados durante la reparación.   |
| `evento_orden`      | Historial de acciones y modificaciones.       |

El [esquema de base de datos](database/schema.sql) establece claves primarias y foráneas, restricciones de unicidad y controles de integridad. La persistencia de las órdenes incorpora transacciones y control de versiones para proteger sus actualizaciones.

## Flujo de atención

```mermaid
flowchart LR
    A[Registrada] --> B[Asignada]
    B --> C[En diagnóstico]
    C --> D[En atención]
    D --> E[Finalizada]
    E --> F[Entregada]
```

Cada orden conserva un historial de acciones y responsables durante su ciclo de atención.

## Roles y seguridad

| Rol            | Responsabilidades                                                      |
| -------------- | ---------------------------------------------------------------------- |
| Administrador  | Gestión de usuarios y técnicos.                                        |
| Administrativo | Gestión de clientes, equipos, recepción, asignación y entrega.         |
| Técnico        | Consulta y atención de las órdenes asignadas, diagnósticos y trabajos. |

La aplicación implementa autenticación mediante Spring Security, autorización por roles, protección CSRF y comprobación de los permisos sobre las órdenes de servicio.

Las contraseñas se almacenan mediante PBKDF2 con SHA-256 y sal aleatoria. La aplicación revalida el estado de las cuentas y sus roles durante las solicitudes autenticadas.

## Requisitos

- Java JDK 17.
- Docker Desktop con Docker Compose.
- PowerShell.
- Navegador web.
- Node.js y Playwright para las pruebas de navegador.

El proyecto incluye Maven Wrapper, por lo que no requiere una instalación global de Maven.

## Configuración del entorno

La configuración local se establece mediante el archivo `.env`, tomando como referencia [`.env.example`](.env.example).

| Variable                   | Finalidad                                    |
| -------------------------- | -------------------------------------------- |
| `MYSQL_ROOT_PASSWORD`      | Contraseña administrativa de MySQL.          |
| `MYSQL_PASSWORD`           | Contraseña de conexión de la aplicación.     |
| `MYSQL_PORT`               | Puerto local de MySQL; predeterminado: 3307. |
| `JEQUETECH_ADMIN_NAME`     | Nombre del administrador inicial.            |
| `JEQUETECH_ADMIN_EMAIL`    | Correo del administrador inicial.            |
| `JEQUETECH_ADMIN_PASSWORD` | Contraseña del administrador inicial.        |

Las credenciales no deben incorporarse al repositorio.

## Instalación y ejecución

Desde la raíz del proyecto, crea el archivo de configuración local:

```powershell
if (-not (Test-Path .env)) {
    Copy-Item .env.example .env
}
```

Completa las variables requeridas e inicia MySQL y la aplicación:

```powershell
docker compose up -d --wait
.\scripts\start-mysql.ps1
```

Accede a la aplicación desde:

http://127.0.0.1:8080/login

Consulta la [guía de operación local](docs/operacion-local.md) para conocer los requisitos del administrador inicial, la conexión con MySQL y los procedimientos de detención.

## Validación

El 16 de diciembre de 2026, Maven Wrapper compiló el proyecto y ejecutó las pruebas con Oracle JDK 25.0.1 y MySQL 8.4.11 en una instancia temporal. Java 17 sigue siendo la versión objetivo del proyecto.

| Grupo de pruebas              | Aprobadas |
| ----------------------------- | --------: |
| Administración y validaciones |        12 |
| Aplicación                    |        30 |
| CRUD y validaciones           |         9 |
| Persistencia MySQL            |         8 |
| **Total**                     |    **59** |

Las 59 pruebas finalizaron sin fallos, errores ni omisiones. La suite comprobó la integridad referencial, las transacciones y el control de concurrencia. También se verificó el rechazo de credenciales iniciales inválidas, la creación del primer administrador y la conservación de su cuenta y de los demás datos tras reiniciar MySQL y la aplicación.

Por separado, el script de base de datos aprobó **32 comprobaciones SQL** y verificó las **8 tablas** y su persistencia tras reiniciar MySQL 8.4.11.

Playwright aprobó **11 grupos de comprobaciones en Microsoft Edge** y guardó **28 capturas**. El recorrido cubrió autenticación, autorización por rol y el flujo de órdenes desde el registro hasta la entrega, incluido el historial. La interfaz se comprobó a 390, 768, 1366 y 1920 píxeles.

Los comandos y la ubicación de los resultados se describen en la [guía de verificación](docs/VERIFICACION.md).

## Limitaciones

La validación corresponde al entorno académico local. No se comprobó un despliegue productivo ni el funcionamiento en navegadores distintos de Microsoft Edge.

## Documentación

- [Glosario técnico](GLOSARIO.md).
- [Operación local](docs/operacion-local.md).
- [Verificación técnica](docs/VERIFICACION.md).

## Procedencia

Proyecto del curso Marcos de Desarrollo Web, ciclo 6 de Ingeniería de Sistemas e Informática de la Universidad Tecnológica del Perú (UTP), desarrollado por Adrián Iván Pisco Soto e incorporado a la colección Academia de Chilete DevPath.
