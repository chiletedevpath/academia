<!-- Plantilla: CDP-R03 | Versión: 1.2.0 -->

# SIGECAP Securty Total

Aplicación de escritorio desarrollada en Java para gestionar las capacitaciones del personal de seguridad. Permite programar cursos, asignar participantes, registrar asistencias y resultados, administrar certificados y controlar sus vigencias mediante alertas y reportes.

Forma parte de la colección de proyectos UTP de Chilete DevPath.

## Funcionalidades

- Registro y actualización de trabajadores.
- Administración de usuarios, roles y permisos.
- Autenticación, cambio y recuperación de contraseñas.
- Gestión de cursos y programación de capacitaciones.
- Asignación individual y grupal de participantes.
- Registro de asistencia y resultados de evaluaciones.
- Gestión de certificados e instituciones emisoras.
- Consulta del historial de capacitaciones por trabajador.
- Seguimiento de vigencias y vencimientos.
- Configuración de alertas y recordatorios.
- Consulta de indicadores y exportación de reportes a PDF.

## Arquitectura del sistema

La aplicación utiliza el patrón Modelo-Vista-Controlador (MVC), complementado con el patrón Data Access Object (DAO).

Las interfaces Swing administran la interacción con el usuario, los controladores coordinan las operaciones y los objetos DAO gestionan la persistencia mediante JDBC y MySQL.

```mermaid
flowchart TD
    U[Usuario] --> V[Vistas Swing]
    V --> C[Controladores]
    C --> M[Modelos del dominio]
    C --> D[Objetos DAO]
    D --> J[JDBC]
    J --> B[(MySQL)]
    C --> R[Recuperación de contraseña]
    R --> E[API de Brevo]
```

Los controladores en memoria permiten ejecutar pruebas independientes de la base de datos. La aplicación funcional utiliza los controladores y objetos DAO conectados a MySQL.

## Estructura del proyecto

```text
sigecap/
├── aplicacion/
│   ├── src/pe/utp/sigecapjv/
│   │   ├── conexion/
│   │   ├── controlador/
│   │   ├── dao/
│   │   ├── modelo/
│   │   ├── util/
│   │   └── vista/
│   ├── test/
│   ├── Dockerfile
│   ├── ejecutar.ps1
│   └── probar-mysql.ps1
├── database/
├── docs/
├── mockups/
├── .env.example
├── .gitattributes
├── .gitignore
├── docker-compose.yml
└── README.md
```

| Componente    | Responsabilidad                                                   |
| ------------- | ----------------------------------------------------------------- |
| `conexion`    | Configuración y conexión con MySQL.                               |
| `controlador` | Coordinación de operaciones y reglas de negocio.                  |
| `dao`         | Consulta y persistencia de datos.                                 |
| `modelo`      | Entidades y reglas del dominio.                                   |
| `util`        | Protección de contraseñas, validaciones y generación de reportes. |
| `vista`       | Ventanas, formularios y paneles Swing.                            |
| `test`        | Pruebas automatizadas del sistema.                                |
| `database`    | Esquema relacional, migraciones y respaldos.                      |
| `docs`        | Documentación técnica y operativa.                                |
| `mockups`     | Prototipos gráficos independientes de la aplicación funcional.    |

## Tecnologías y recursos

| Tecnología o recurso | Versión o referencia | Responsabilidad |
| --- | --- | --- |
| Java | 17 | Desarrollo de la aplicación. |
| Swing | Java SE | Interfaz gráfica de escritorio. |
| JDBC | Java SE | Comunicación con la base de datos. |
| MySQL | 8.4 | Persistencia relacional. |
| MySQL Connector/J | 26.7.0 | Controlador JDBC. |
| PowerShell | Windows | Automatización de compilación, ejecución y pruebas. |
| Docker Compose | Compose V2 | Ejecución mediante contenedores. |
| Eclipse Temurin | 21 | Entorno Java de los contenedores. |
| Brevo | API REST | Envío de códigos de recuperación de contraseña. |
| PDF | 1.4 | Exportación de reportes. |

El proyecto utiliza `javac` para compilar el código fuente y no requiere Maven como herramienta de construcción.

## Modelo de datos

La base de datos `sigecap_jv` contiene 14 tablas y una vista SQL.

| Grupo | Tablas |
| --- | --- |
| Seguridad | `usuario`, `rol`, `permiso`, `rol_permiso`, `recuperacion_contrasena` |
| Personal | `trabajador` |
| Capacitaciones | `curso`, `capacitacion`, `participacion` |
| Evaluación y certificación | `asistencia`, `resultado`, `certificado` |
| Alertas | `notificacion`, `configuracion_alertas` |

La vista `vw_control_vigencias` centraliza las consultas relacionadas con certificados y vencimientos.

El modelo utiliza claves primarias, claves foráneas y restricciones de unicidad. Las operaciones que requieren modificaciones relacionadas utilizan transacciones JDBC.

El esquema relacional se encuentra en [database/001-esquema.sql](database/001-esquema.sql).

## Perfiles de usuario

| Perfil        | Responsabilidad                                                     |
| ------------- | ------------------------------------------------------------------- |
| Administrador | Administración de usuarios, roles, permisos y configuración.        |
| Responsable   | Gestión de personal y capacitaciones.                               |
| Supervisor    | Consulta y seguimiento de capacitaciones y certificados.            |
| Trabajador    | Consulta de sus capacitaciones, resultados, certificados y alertas. |

El acceso efectivo a cada módulo depende de los permisos asignados al usuario mediante su rol.

## Requisitos

- JDK 17 o posterior.
- MySQL 8.4.
- MySQL Connector/J.
- PowerShell para los scripts de ejecución en Windows.
- Entorno gráfico compatible con Java Swing.
- Docker Desktop, WSL 2 y WSLg para la ejecución gráfica mediante contenedores en Windows 11.
- Cuenta de Brevo para habilitar la recuperación de contraseñas por correo.

## Configuración del entorno

La conexión con MySQL y el servicio de recuperación de contraseñas se configuran mediante variables de entorno.

| Variable                   | Finalidad                       | Obligatoria                  |
| -------------------------- | ------------------------------- | ---------------------------- |
| `SIGECAP_DB_URL`           | Dirección de conexión JDBC.     | No                           |
| `SIGECAP_DB_USER`          | Usuario de conexión a MySQL.    | Sí                           |
| `SIGECAP_DB_PASSWORD`      | Contraseña de conexión.         | Sí                           |
| `SIGECAP_JDBC_JAR`         | Ubicación de MySQL Connector/J. | Según la instalación         |
| `SIGECAP_BREVO_API_KEY`    | Clave de acceso a Brevo.        | Para recuperación por correo |
| `SIGECAP_CORREO_REMITENTE` | Correo remitente autorizado.    | Para recuperación por correo |

La dirección JDBC predeterminada corresponde a `jdbc:mysql://localhost:3306/sigecap_jv`.

Para la ejecución con Docker, copiar `.env.example` como `.env` y configurar las credenciales correspondientes. MySQL utiliza un volumen persistente y publica el puerto 3307 en la interfaz local de forma predeterminada.

## Instalación y ejecución

### Aplicación local

1. Iniciar MySQL.
2. Preparar la base de datos siguiendo la [guía de configuración](database/README.md).
3. Configurar las variables de entorno.
4. Abrir PowerShell desde la raíz del proyecto.
5. Ejecutar:

```powershell
.\aplicacion\ejecutar.ps1
```

La clase principal es `pe.utp.sigecapjv.vista.FrmPrincipal`.

Cuando no existen cuentas registradas, la aplicación permite crear el primer administrador.

### Ejecución con Docker

Después de configurar el archivo `.env`, ejecutar:

```powershell
docker compose up -d --build
```

Para detener los servicios conservando los datos:

```powershell
docker compose down
```

### Mockups

Los prototipos Swing funcionan independientemente de la aplicación y utilizan datos de demostración.

Para ejecutar el prototipo de inicio de sesión:

```powershell
.\mockups\ejecutar.ps1 -Pantalla Login
```

Las demás pantallas se encuentran descritas en la [documentación de mockups](mockups/README.md).

## Seguridad

- Protección de contraseñas mediante PBKDF2-HMAC-SHA256, con 600 000 iteraciones y una sal aleatoria por contraseña.
- Contraseñas de entre 12 y 128 caracteres.
- Control de acceso mediante roles y permisos.
- Invalidación de sesiones ante cambios de contraseña, rol, permisos o estado de cuenta.
- Conservación de al menos un administrador activo.
- Recuperación mediante códigos de uso único con vigencia de 10 minutos.
- Limitación de intentos y solicitudes de recuperación.
- Consultas parametrizadas mediante JDBC.
- Configuración externa de credenciales y claves de servicios.

La conexión directa a MySQL requiere cuentas con privilegios restringidos y equipos autorizados.

## Validación

La aplicación, las pruebas y los mockups fueron compilados el 16/12/2026 mediante OpenJDK 21.0.13.1, utilizando las opciones `-source 17` y `-target 17`.

| Comprobación                            | Resultado |
| --------------------------------------- | --------: |
| Archivos Java de aplicación compilados  |        73 |
| Archivos Java de pruebas compilados     |        26 |
| Archivos Java de mockups compilados     |        11 |
| Errores de compilación                  |         0 |
| Advertencias de código con `-Xlint:all` |        90 |
| Advertencias de configuración           |         2 |

### Pruebas automatizadas

| Grupo de pruebas                  | Comprobaciones aprobadas |
| --------------------------------- | -----------------------: |
| Flujo principal de capacitaciones |                      117 |
| Tratamiento de errores MySQL      |                       10 |
| Eliminación de cursos             |                       12 |
| Autenticación y acceso            |                       22 |
| Permisos y vigilancia de sesión   |                       11 |
| Modelo de asistencia              |                       19 |
| Resultados y certificados         |                       26 |
| Interfaz de asistencia            |                        9 |
| Reportes y exportación PDF        |                       25 |
| Total                             |                      251 |

### Resultados de los escenarios evaluados

| Comprobación | Resultado obtenido |
| --- | --- |
| Registro inicial de trabajador, curso y capacitación | Identificador 1 asignado en cada controlador en memoria. |
| Programación de capacitación | Estado `PROGRAMADA`. |
| Asignación de participante | Estado `PENDIENTE`. |
| Asignación duplicada | Rechazada; se conserva una participación. |
| Modificación inválida del horario | Rechazada; se conserva la hora de finalización de las 13:00. |
| Modificación válida del horario | Hora de finalización actualizada a las 14:00. |
| Generación de hashes para una misma contraseña | Dos hashes diferentes. |
| Autenticación con contraseña incorrecta | Rechazada. |
| Cierre de sesión | Sesión inactiva y permisos revocados. |
| Exportación de 60 registros | Archivo PDF de tres páginas. |
| Conservación de los filtros del reporte | Los filtros permanecen intactos ante modificaciones de los objetos originales y de las referencias devueltas. |

Para reproducir las pruebas locales:

```powershell
.\aplicacion\ejecutar.ps1 -Probar
```

La ejecución de `PruebaFlujo` finalizó con código de salida 0. Las pruebas utilizaron controladores en memoria y componentes Swing en modo `headless`.

La regresión con MySQL dispone de un procedimiento independiente:

```powershell
.\aplicacion\probar-mysql.ps1
```

Los resultados registrados corresponden a las pruebas locales. No acreditan la integración completa con MySQL, Docker ni el envío efectivo de correos.

## Limitaciones

- La aplicación está destinada a equipos autorizados.
- Las alertas y los recordatorios de capacitaciones se consultan dentro del sistema.
- Las evidencias de certificados se referencian mediante rutas a archivos locales.
- No existe integración directa con los sistemas de SUCAMEC o APN.
- La recuperación de contraseñas por correo requiere configuración externa de Brevo.
- El despliegue operativo en la organización no forma parte del alcance académico.

## Documentación

- [Implementación y operación del sistema](docs/implementacion.md).
- [Configuración de la base de datos](database/README.md).
- [Mockups de referencia](mockups/README.md).
- [Esquema de base de datos](database/001-esquema.sql).

## Procedencia

Proyecto académico desarrollado por Adrián Iván Pisco Soto durante el sexto ciclo de Ingeniería de Sistemas e Informática de la Universidad Tecnológica del Perú (UTP), en el Curso Integrador I.
