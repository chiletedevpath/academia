# Operación local de JequeTech

Ejecuta los comandos en PowerShell desde la carpeta que contiene `pom.xml` y `compose.yaml`. Necesitas JDK 17 y Docker Desktop con Docker Compose. El proyecto incluye Maven Wrapper.

## Primer arranque

Crea la configuración local sin sobrescribir un archivo existente.

```powershell
if (-not (Test-Path -LiteralPath .env)) {
    Copy-Item -LiteralPath .env.example -Destination .env
}
```

En `.env`, define contraseñas distintas para `MYSQL_ROOT_PASSWORD` y `MYSQL_PASSWORD`. Si la base está vacía, completa también `JEQUETECH_ADMIN_NAME`, `JEQUETECH_ADMIN_EMAIL` y `JEQUETECH_ADMIN_PASSWORD`. La contraseña del administrador debe tener entre 12 y 128 caracteres.

Inicia MySQL y espera a que esté disponible antes de arrancar la aplicación.

```powershell
docker compose up -d --wait
.\scripts\start-mysql.ps1
```

En un volumen nuevo, MySQL ejecuta el [esquema inicial](../database/schema.sql). Si la tabla de usuarios está vacía, la aplicación crea el primer administrador. Accede a [JequeTech](http://127.0.0.1:8080/login) con esa cuenta para registrar al personal administrativo y a los técnicos.

## Detención y reinicio

Pulsa Ctrl+C en la terminal de la aplicación. Para detener MySQL y conservar el volumen, ejecuta `docker compose stop`. Vuelve a usar los dos comandos de arranque para reanudar el trabajo.

Si ya hay usuarios, cambiar las variables del administrador inicial no modifica sus cuentas. El esquema de inicialización tampoco se vuelve a aplicar sobre un volumen existente.

## Conexión desde MySQL Workbench

Usa el servidor `127.0.0.1`, el puerto `3307`, la base y el usuario `jequetech`, y la contraseña configurada en `MYSQL_PASSWORD`. Si personalizaste `MYSQL_PORT`, utiliza ese puerto. El script de arranque da prioridad a las variables ya definidas en la sesión de PowerShell.

Para comprobar la conexión y consultar las cuentas sin mostrar sus contraseñas, ejecuta esta consulta en Workbench.

```sql
SELECT id, nombre, correo, rol, activo
FROM jequetech.usuario
ORDER BY id;
```

## Documentación

- [Verificación técnica](VERIFICACION.md)
- [JequeTech](../README.md)
