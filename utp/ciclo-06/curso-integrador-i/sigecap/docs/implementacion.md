# Implementación del sistema

## Control de acceso

El inicio de sesión utiliza el nombre de usuario y la contraseña. El correo electrónico se registra como dato de contacto y se utiliza para la recuperación de la cuenta.

Cuando no existen usuarios registrados, la aplicación habilita la creación del primer administrador.

### Administración de cuentas

- Los usuarios acceden a los módulos según los permisos asociados a su rol.
- Los cambios de contraseña, rol, permisos o estado de cuenta invalidan las sesiones anteriores cuando se comprueba su vigencia.
- El sistema exige conservar al menos un administrador activo.
- El cambio de contraseña requiere comprobar la contraseña actual y confirmar la nueva.
- Después de cambiar la contraseña, el usuario debe iniciar sesión nuevamente.

### Recuperación de contraseña

El usuario puede solicitar un código de recuperación mediante la opción **¿Olvidó su contraseña?** de la ventana de acceso.

| Parámetro                          | Valor        |
| ---------------------------------- | ------------ |
| Vigencia del código                | 10 minutos   |
| Intentos permitidos                | 5            |
| Intervalo mínimo entre solicitudes | 1 minuto     |
| Solicitudes máximas por hora       | 5 por cuenta |
| Reutilización del código           | No permitida |

El envío se realiza mediante la API de Brevo. La configuración requiere las variables `SIGECAP_BREVO_API_KEY` y `SIGECAP_CORREO_REMITENTE`.

En Windows también se admite la configuración local mediante los siguientes archivos:

```text
%LOCALAPPDATA%/SIGECAP/
├── brevo-key.dpapi
└── remitente.txt
```

La clave se protege mediante DPAPI y únicamente puede ser descifrada por el usuario de Windows que la almacenó.

Esta configuración corresponde a equipos de confianza. Una distribución a terceros requiere trasladar el envío de correos a un servicio de servidor.

## Reglas de negocio

### Personal

El módulo administra los datos de los trabajadores y permite consultar su historial de capacitaciones.

El estado laboral, el estado de participación en una capacitación y el estado de sesión se gestionan de forma independiente.

### Cursos

Un curso puede eliminarse cuando no tiene capacitaciones asociadas.

Si cuenta con capacitaciones registradas, incluso canceladas o cerradas, debe conservarse para mantener la integridad del historial. En este caso, puede desactivarse mediante la opción de edición.

### Capacitaciones

La programación establece el curso, la fecha, el horario y la modalidad de la capacitación.

Las modificaciones de estos datos generan avisos para los participantes pendientes. La cancelación también genera una notificación.

### Participantes

La asignación individual o grupal permite seleccionar trabajadores activos mediante búsquedas por DNI o nombre.

La selección se conserva al modificar los criterios de búsqueda. Las inscripciones y sus notificaciones se registran dentro de una misma transacción.

Si una inscripción falla, se revierte la asignación grupal.

### Asistencia y resultados

- El registro de resultados requiere asistencia.
- La calificación es opcional y admite valores entre 0 y 20.
- La emisión del certificado requiere un resultado favorable.

### Certificados

El certificado registra la información correspondiente a la capacitación, su vigencia, la institución emisora y la ruta de su evidencia documental.

La institución emisora es opcional. Los registros que no contienen este dato muestran «Sin registrar».

El sistema no almacena directamente el archivo de evidencia en MySQL, sino su ruta local.

## Seguimiento de vigencias

Los módulos Inicio, Historial, Seguimiento y Reportes calculan la vigencia utilizando la fecha de MySQL y el plazo de anticipación configurado.

Un certificado se considera vencido después de su fecha de vencimiento. Los certificados sin fecha de vencimiento presentan el estado `NO_APLICA`.

El seguimiento permite combinar filtros por:

- Trabajador o DNI.
- Curso.
- Institución emisora.
- Estado de vigencia.
- Rango de fechas de vencimiento.

Las búsquedas de texto no distinguen mayúsculas ni tildes. Los rangos de fechas incluyen ambos extremos.

Los certificados sin vencimiento se muestran cuando no se aplica un rango de fechas.

## Alertas y recordatorios

El administrador puede modificar los plazos de anticipación desde **Alertas → Configurar plazos**.

| Configuración                 | Valor inicial | Rango permitido |
| ----------------------------- | ------------: | --------------: |
| Anticipación de vencimientos  |       30 días |      0–365 días |
| Recordatorios de capacitación |        3 días |      0–365 días |

El valor cero considera únicamente el día actual.

| Evento                     | Momento de generación                        |
| -------------------------- | -------------------------------------------- |
| Asignación de participante | Durante el registro de la inscripción.       |
| Reprogramación             | Durante la actualización de la capacitación. |
| Cancelación                | Durante el cambio de estado.                 |
| Recordatorio               | Al consultar las alertas.                    |
| Vencimiento                | Al consultar las alertas.                    |

El trabajador puede consultar y marcar sus propias notificaciones como leídas. Las consultas posteriores conservan el estado de lectura y evitan duplicar un mismo evento.

Las notificaciones se muestran dentro de la aplicación.

## Reportes

El módulo de reportes permite consultar información consolidada mediante filtros y exportar los resultados a PDF.

Los archivos exportados se almacenan localmente. En la ejecución mediante Docker, los reportes se guardan en la carpeta `reportes/` del proyecto.

## Ejecución local

La preparación del esquema, las cuentas de conexión y las migraciones se describe en la [documentación de base de datos](../database/README.md).

### PowerShell

Con las variables de entorno configuradas, ejecutar desde la raíz del proyecto:

```powershell
.\aplicacion\ejecutar.ps1
```

El script compila la aplicación con compatibilidad para Java 17 e inicia la ventana de acceso.

Si el JDK o MySQL Connector/J se encuentran en ubicaciones distintas de las predeterminadas, pueden indicarse mediante parámetros:

```powershell
.\aplicacion\ejecutar.ps1 `
    -JavaHome 'C:\ruta\al\jdk' `
    -ConnectorJar 'C:\ruta\mysql-connector-j-26.7.0.jar'
```

### IntelliJ IDEA

Configurar el JDK, incorporar MySQL Connector/J al classpath y establecer las variables de entorno en la configuración de ejecución.

La clase principal de la aplicación es:

```text
pe.utp.sigecapjv.vista.FrmPrincipal
```

## Ejecución con Docker

La configuración utiliza dos servicios:

| Servicio | Responsabilidad                           |
| -------- | ----------------------------------------- |
| `db`     | MySQL 8.4 con almacenamiento persistente. |
| `app`    | Aplicación Java Swing.                    |

En Windows 11, la ejecución gráfica requiere Docker Desktop con WSL 2 y WSLg.

Copiar `.env.example` como `.env` y configurar las credenciales correspondientes.

```powershell
Copy-Item .env.example .env
```

Construir e iniciar los servicios:

```powershell
docker compose up -d --build
```

Consultar su estado:

```powershell
docker compose ps
```

Volver a iniciar la aplicación después de cerrar su ventana:

```powershell
docker compose up -d app
```

Detener los servicios sin eliminar los datos:

```powershell
docker compose down
```

### MySQL en Docker y aplicación local

También es posible ejecutar únicamente la base de datos:

```powershell
docker compose up -d db
```

La aplicación local debe utilizar los siguientes parámetros de conexión:

| Parámetro     | Valor predeterminado        |
| ------------- | --------------------------- |
| Servidor      | `localhost`                 |
| Puerto        | `3307`                      |
| Base de datos | `sigecap_jv`                |
| Usuario       | `sigecap_app`               |
| Contraseña    | Valor configurado en `.env` |

Docker Compose carga el archivo `.env` automáticamente. Java y el script `ejecutar.ps1` requieren que las variables se configuren en su propio entorno de ejecución.

Los scripts de inicialización de MySQL se ejecutan cuando se crea el volumen por primera vez. Las instalaciones existentes deben actualizarse mediante las migraciones correspondientes.

## Reproducción de pruebas

### Pruebas locales

```powershell
.\aplicacion\ejecutar.ps1 -Probar
```

Las pruebas verifican los modelos, controladores en memoria, permisos, componentes Swing y generación de reportes sin requerir MySQL.

Los resultados obtenidos se encuentran en la [sección de validación del README](../README.md#validación).

### Pruebas de integración con MySQL

```powershell
.\aplicacion\probar-mysql.ps1
```

El procedimiento utiliza Docker para crear una instancia temporal de MySQL con credenciales independientes de la instalación principal.

El script contempla:

- Migración desde estructuras anteriores y repetición de las migraciones.
- Ejecución de la suite en dos procesos Java independientes.
- Comprobación de persistencia y reglas de negocio.
- Restauración de un respaldo en otro contenedor.
- Comparación de estructura y datos mediante SHA-256.
- Eliminación del contenedor temporal al finalizar.

### Pruebas de navegación

```powershell
.\aplicacion\probar-mysql.ps1 -Ventanas
```

Esta modalidad incorpora la comprobación gráfica de los perfiles Administrador, Responsable, Supervisor y Trabajador.

Requiere un escritorio activo. Las capturas generadas se almacenan en:

```text
aplicacion/out/revision-perfiles/
```

## Protección de archivos locales

Las credenciales, configuraciones personales, archivos compilados, reportes exportados y documentos privados se mantienen fuera del control de versiones mediante `.gitignore`.

## Documentación

- [SIGECAP Securty Total](../README.md).
- [Configuración de la base de datos](../database/README.md).
- [Mockups de referencia](../mockups/README.md).
