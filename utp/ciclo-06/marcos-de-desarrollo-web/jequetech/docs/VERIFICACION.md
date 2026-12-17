# Verificación técnica de JequeTech

Ejecuta los comandos en PowerShell desde la raíz de JequeTech, con un JDK configurado y Docker Desktop activo. Los scripts usan contenedores temporales de MySQL; no necesitas iniciar la base de uso habitual. Consulta el [entorno de la última validación](../README.md#validación).

## Pruebas de aplicación y persistencia

```powershell
.\scripts\check-persistence.ps1
```

El script aplica el esquema, ejecuta `clean verify` mediante Maven Wrapper con el perfil `mysql` y comprueba el primer arranque. También compara los datos antes y después de reiniciar MySQL y la aplicación.

## Recorrido en navegador

Para incluir el recorrido web en la misma ejecución, utiliza esta variante en lugar del comando anterior. Requiere Node.js, npm, Playwright y Microsoft Edge. Instala Playwright en la carpeta local de pruebas si aún no está disponible.

```powershell
npm install --prefix ./exports/browser-deps --no-save --no-package-lock playwright
$env:PLAYWRIGHT_MODULE = (Resolve-Path ./exports/browser-deps/node_modules/playwright).Path
.\scripts\check-persistence.ps1 -Browser
```

El recorrido comprueba la navegación por rol, los formularios, la atención de órdenes, las respuestas 403 y 404 y la presentación en cuatro anchos de pantalla.

## Integridad del esquema

Para comprobar por separado las restricciones definidas en MySQL, ejecuta el siguiente comando.

```powershell
.\scripts\check-database.ps1
```

Este script aplica [schema.sql](../database/schema.sql) y ejecuta [integridad.sql](../database/tests/integridad.sql) en un contenedor temporal.

## Consulta de resultados

Después de ejecutar `check-persistence.ps1`, consulta el resumen de la última ejecución.

```powershell
Get-Content -Raw .\exports\verificacion-mysql\resultado.json | ConvertFrom-Json
```

- `result` indica el estado de la ejecución. Si falla, consulta `maven.log` y los registros de arranque en la misma carpeta.
- En una ejecución satisfactoria, `tests`, `failures`, `errors` y `skipped` corresponden a Maven. Los informes por clase se generan en `target/surefire-reports/`.
- Si `browser` es `true`, consulta `navegador/resultado-navegador.json` y las capturas dentro del directorio de esa ejecución. Si es `false`, la ejecución no incluyó el recorrido web.

Sin configuración adicional, las ejecuciones comparten `exports/verificacion-mysql/`. Para separar los registros y las capturas, asigna un nombre distinto a cada ejecución mediante `JEQUETECH_EVIDENCE_RUN` antes de iniciar el script. El nombre admite letras ASCII, números, guiones y guiones bajos.

```powershell
$env:JEQUETECH_EVIDENCE_RUN = 'verificacion-' + (Get-Date -Format 'yyyyMMdd-HHmmss')
try {
    .\scripts\check-persistence.ps1 -Browser
    Get-Content -Raw "./exports/verificacion-mysql/$env:JEQUETECH_EVIDENCE_RUN/resultado.json" |
        ConvertFrom-Json
} finally {
    Remove-Item Env:JEQUETECH_EVIDENCE_RUN
}
```

Los informes Surefire permanecen en `target/surefire-reports/` y se regeneran con `clean verify`. Si necesitas conservarlos, cópialos antes de la siguiente ejecución.
