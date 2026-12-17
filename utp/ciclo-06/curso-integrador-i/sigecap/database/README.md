# Base de datos

SIGECAP Securty Total utiliza MySQL 8.4 como sistema gestor de base de datos, con el motor de almacenamiento InnoDB y el conjunto de caracteres `utf8mb4`.

## Organización

| Archivo | Finalidad |
| --- | --- |
| `001-esquema.sql` | Creación del esquema relacional completo. |
| `003-plazos-alertas.sql` | Incorporación de la configuración de alertas. |
| `004-entidad-certificado.sql` | Incorporación de la institución emisora del certificado. |
| `005-permiso-eliminar-curso.sql` | Asignación del permiso de eliminación de cursos. |
| `006-recuperacion-contrasena.sql` | Incorporación del almacenamiento de códigos de recuperación. |
| `docker/002-permisos-app.sh` | Creación de la cuenta de aplicación y asignación de privilegios en Docker. |
| `verificar-respaldo.ps1` | Comprobación automatizada de respaldo y restauración. |

## Modelo relacional

La base de datos `sigecap_jv` está compuesta por 14 tablas y una vista.

| Tabla                     | Responsabilidad                                   |
| ------------------------- | ------------------------------------------------- |
| `rol`                     | Perfiles de acceso.                               |
| `permiso`                 | Permisos asociados a los módulos.                 |
| `rol_permiso`             | Relación entre roles y permisos.                  |
| `usuario`                 | Cuentas de acceso al sistema.                     |
| `trabajador`              | Información del personal.                         |
| `curso`                   | Catálogo de cursos.                               |
| `capacitacion`            | Programación de capacitaciones.                   |
| `participacion`           | Asignación de trabajadores a capacitaciones.      |
| `asistencia`              | Registro de asistencia por participante.          |
| `resultado`               | Resultados y calificaciones.                      |
| `certificado`             | Certificados, instituciones emisoras y vigencias. |
| `notificacion`            | Alertas y recordatorios del trabajador.           |
| `configuracion_alertas`   | Plazos de anticipación.                           |
| `recuperacion_contrasena` | Códigos de recuperación, vigencias e intentos.    |

La vista `vw_control_vigencias` relaciona los certificados con los trabajadores, las participaciones, las capacitaciones y los cursos.

### Integridad referencial

- El DNI identifica de forma única a cada trabajador.
- El nombre de usuario y el correo electrónico son únicos.
- Cada trabajador puede estar asociado como máximo a una cuenta de usuario.
- La combinación de trabajador y capacitación impide asignaciones duplicadas.
- Cada participación admite como máximo un registro de asistencia, resultado y certificado.
- La clave foránea compuesta de `certificado` garantiza su correspondencia con el trabajador inscrito.
- La combinación de trabajador y clave de evento evita notificaciones duplicadas.
- Un curso con capacitaciones asociadas no puede eliminarse.

Las restricciones del esquema complementan las validaciones realizadas por los controladores Java.

## Instalación inicial

### MySQL local

Desde MySQL Workbench, utilizando una cuenta administrativa, ejecutar:

[001-esquema.sql](001-esquema.sql)

El script crea la base `sigecap_jv`, sus tablas, restricciones, índices y vista de consulta.

Debe ejecutarse sobre una instalación nueva. Las instalaciones existentes se actualizan mediante las migraciones correspondientes.

### Docker

Desde la raíz del proyecto, con el archivo `.env` configurado:

```powershell
docker compose up -d db
```

Docker inicializa el esquema y los permisos de conexión cuando crea el volumen por primera vez.

| Parámetro           | Valor predeterminado |
| ------------------- | -------------------- |
| Motor               | MySQL 8.4            |
| Base de datos       | `sigecap_jv`         |
| Puerto interno      | 3306                 |
| Puerto publicado    | 3307                 |
| Dirección publicada | `127.0.0.1`          |
| Volumen             | `sigecap-datos`      |
| Zona horaria        | `America/Lima`       |

La configuración de ejecución se describe en [implementacion.md](../docs/implementacion.md).

## Migraciones

Antes de actualizar una instalación existente, generar un respaldo de la base de datos.

| Migración | Modificación |
| --- | --- |
| `003-plazos-alertas.sql` | Crea la tabla `configuracion_alertas` y establece los valores iniciales sin sobrescribir los plazos existentes. |
| `004-entidad-certificado.sql` | Añade la columna opcional `entidadEmisora`, de hasta 160 caracteres. |
| `005-permiso-eliminar-curso.sql` | Concede el privilegio `DELETE` sobre `curso`. |
| `006-recuperacion-contrasena.sql` | Crea la tabla de recuperación sin modificar las cuentas ni las contraseñas existentes. |

Las migraciones se ejecutan con una cuenta administrativa y sobre la misma instancia utilizada por la aplicación.

Después de aplicar las migraciones correspondientes, actualizar los permisos de la cuenta de aplicación:

```sql
GRANT SELECT, UPDATE
ON sigecap_jv.configuracion_alertas
TO 'sigecap_app'@'%';

GRANT SELECT, INSERT, UPDATE
ON sigecap_jv.recuperacion_contrasena
TO 'sigecap_app'@'%';
```

Ajustar el nombre de usuario y el host según la instalación.

Los volúmenes nuevos de Docker incluyen el esquema actualizado y sus privilegios desde la inicialización.

## Permisos de conexión

La cuenta administrativa se utiliza exclusivamente para crear el esquema, ejecutar migraciones y administrar respaldos.

La aplicación utiliza una cuenta independiente con los siguientes privilegios:

| Objetos | Privilegios |
| --- | --- |
| `trabajador`, `curso`, `capacitacion`, `participacion`, `asistencia`, `resultado`, `certificado`, `notificacion`, `usuario`, `rol`, `permiso`, `rol_permiso`, `recuperacion_contrasena` | SELECT, INSERT, UPDATE |
| `curso` | DELETE |
| `rol_permiso` | DELETE |
| `configuracion_alertas` | SELECT, UPDATE |
| `vw_control_vigencias` | SELECT |

La configuración automatizada se encuentra en [002-permisos-app.sh](docker/002-permisos-app.sh).

El privilegio `DELETE` sobre `curso` permite la eliminación controlada desde la aplicación. La clave foránea con `ON DELETE RESTRICT` impide eliminar cursos con capacitaciones asociadas.

Las operaciones de los usuarios se autorizan desde los controladores Java. Estos controles no sustituyen las restricciones del servidor MySQL.

## Correspondencia con Java

| Tipo MySQL        | Representación Java |
| ----------------- | ------------------- |
| `INT`             | `int`, `Integer`    |
| `VARCHAR`, `CHAR` | `String`            |
| `DATE`            | `LocalDate`         |
| `TIME`            | `LocalTime`         |
| `DATETIME`        | `LocalDateTime`     |
| `DECIMAL`         | `BigDecimal`        |
| `BOOLEAN`         | `boolean`           |

Los objetos DAO utilizan consultas parametrizadas y gestionan el cierre de conexiones, sentencias y resultados.

Los controladores JDBC coordinan las operaciones transaccionales y conservan las validaciones del dominio. Los identificadores son generados por MySQL.

La programación de capacitaciones y la asignación de participantes utilizan bloqueos de registros para mantener la consistencia de las operaciones.

El registro de resultados actualiza el estado de participación dentro de la misma transacción.

### Vigencia de certificados

La vigencia se calcula al consultar la información, evitando almacenar estados desactualizados.

La vista `vw_control_vigencias` proporciona los días restantes y los estados `VIGENTE`, `VENCIDO` y `NO_APLICA`.

La clasificación `PROXIMO_A_VENCER` se determina mediante el plazo configurado en el sistema.

### Recuperación de contraseña

La tabla `recuperacion_contrasena` conserva el hash del código, la referencia al hash anterior de la contraseña, el correo asociado, la vigencia y los contadores de intentos y envíos.

La clave de acceso a Brevo se configura fuera de MySQL.

## Respaldo y restauración

### Respaldo local

Desde PowerShell, con las herramientas cliente de MySQL disponibles:

```powershell
New-Item -ItemType Directory -Force .\privado\respaldos | Out-Null

$respaldo = Join-Path (Resolve-Path .\privado\respaldos) `
    ('sigecap-' + (Get-Date -Format yyyyMMdd-HHmmss) + '.sql')

mysqldump --host=127.0.0.1 --port=3306 --user=root --password `
    --single-transaction --no-tablespaces --set-gtid-purged=OFF `
    --result-file="$respaldo" sigecap_jv

if ($LASTEXITCODE -ne 0) {
    throw 'El respaldo no terminó correctamente.'
}
```

Ajustar el puerto y la cuenta administrativa según la instalación. La contraseña se solicita mediante la terminal.

Los archivos de evidencia de certificados deben respaldarse por separado, debido a que la base de datos almacena sus rutas y no su contenido.

### Restauración

La restauración debe comprobarse sobre una instancia independiente de MySQL con una base vacía denominada `sigecap_jv`.

No utilizar la instalación de trabajo para comprobar respaldos de prueba.

## Verificación de la persistencia

### Consultas de comprobación

Cantidad de tablas y vistas:

```sql
SELECT TABLE_TYPE, COUNT(*) AS cantidad
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'sigecap_jv'
GROUP BY TABLE_TYPE;
```

Restricciones del esquema:

```sql
SELECT TABLE_NAME, CONSTRAINT_NAME, CONSTRAINT_TYPE
FROM information_schema.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = 'sigecap_jv'
ORDER BY TABLE_NAME, CONSTRAINT_TYPE;
```

Configuración de alertas:

```sql
SELECT id, diasVencimiento, diasRecordatorio
FROM sigecap_jv.configuracion_alertas;
```

Vigencia de certificados:

```sql
SELECT *
FROM sigecap_jv.vw_control_vigencias;
```

### Pruebas de integración

Con Docker activo y MySQL Connector/J disponible, ejecutar desde la raíz del proyecto:

```powershell
.\aplicacion\probar-mysql.ps1
```

El procedimiento crea una instancia temporal de MySQL 8.4 y utiliza credenciales independientes de la instalación principal.

La suite incluye operaciones CRUD, restricciones de integridad, transacciones, asignaciones concurrentes, permisos, invalidación de sesiones y persistencia entre procesos Java.

También comprueba las migraciones de institución emisora y recuperación de contraseña.

El script `verificar-respaldo.ps1` forma parte de este procedimiento. Restaura el respaldo en otro contenedor temporal y compara la estructura y los datos mediante SHA-256.

Los resultados de validación se registran en la [sección de validación del README principal](../README.md#validación).

## Documentación

- [SIGECAP Securty Total](../README.md).
- [Implementación del sistema](../docs/implementacion.md).
- [Esquema relacional](001-esquema.sql).
