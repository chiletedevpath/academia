<!-- Plantilla: CDP-R03 | Versión: 1.2.0 -->

# Rumbope

Aplicación de movilidad para Android con un panel web de consulta. El conductor actualiza el estado de un viaje y el personal administrativo consulta el registro desde Rumbope Admin.

## Funcionalidades

- Android: inicio y cierre de sesión del conductor, consulta de su viaje preasignado e inicio del viaje en el modo demo.
- Rumbope Admin: inicio de sesión administrativo, resumen con gráficos y valores en texto, y listados paginados de viajes, usuarios, conductores y avisos. El panel es de solo lectura.

## Arquitectura del sistema

Android y el panel web se conectan a la misma instancia de Supabase. Supabase Auth identifica al usuario; PostgreSQL conserva los datos. Android actualiza `viajes` mediante PostgREST. El panel consulta funciones SQL por RPC: `dashboard_access` verifica el acceso, `dashboard_overview` obtiene el resumen y `dashboard_list` devuelve el listado solicitado. El navegador no se conecta a Android: ambos clientes trabajan sobre el mismo registro en la base.

## Estructura del proyecto

| Componente | Contenido |
| --- | --- |
| [`android/`](android/) | App Kotlin y Jetpack Compose, Gradle Wrapper y suite de pruebas instrumentadas. |
| [`dashboard/`](dashboard/) | Panel HTML, CSS y JavaScript, servidor local y comprobaciones de navegador y SQL. |
| [`dashboard/supabase/`](dashboard/supabase/) | Funciones de consulta del panel y registro de administradores. |
| [`pruebas/`](pruebas/) | Esquema demostrativo, preparación de un viaje y prueba SQL. |

## Tecnologías y requisitos

| Componente | Versiones declaradas o requisitos |
| --- | --- |
| Android | Kotlin 2.2.10, Compose BOM 2026.02.01, Supabase Kotlin 3.0.0. SDK 37 para compilar; SDK mínimo 24. |
| Compilación Android | Gradle Wrapper 9.5.0, Android Gradle Plugin 9.3.2 y JDK 25 para el daemon de Gradle. |
| Panel web | Node.js para el servidor local y navegador con acceso al CDN que sirve Supabase JS 2.57.4. No requiere compilación del frontend. |
| Demostración local | PowerShell, Android SDK con `adb`, emulador, Supabase CLI, Docker y `psql`. |

## Modelo de datos y acceso

El [esquema de demostración](pruebas/esquema-demo.sql) define usuarios, clientes, conductores, viajes, verificaciones de rol y avisos. Un viaje vincula al cliente con el conductor y contiene su estado y datos de ruta. En el esquema de prueba, las políticas de seguridad por fila (RLS) acotan la lectura y la actualización de viajes a las filas permitidas para el conductor.

El [SQL del panel](dashboard/supabase/001_dashboard_readonly.sql) registra las cuentas administrativas en `rumbope_private.dashboard_admins`. Una sesión válida no basta para acceder al panel: las funciones de consulta comprueban el acceso administrativo en la base. La clave pública de cliente identifica la aplicación; no sustituye la sesión ni los controles de acceso. No se deben usar claves privilegiadas en Android ni en el navegador.

## Instalación y ejecución local

Las instrucciones usan PowerShell. `RUMBOPE_DEMO` es una propiedad de Gradle desactivada por defecto. Para la demo, activa la propiedad e indica la API local en `RUMBOPE_SUPABASE_URL` y su clave pública en `RUMBOPE_SUPABASE_KEY`.

1. En un directorio de pruebas separado, inicializa Supabase con `npx supabase init` si aún no está configurado, y luego ejecuta `npx supabase start`. Usa una **base local vacía y desechable**. Si ya tienes otra instancia activa, asigna puertos libres al entorno de prueba antes de iniciarlo. Consulta la URL de PostgreSQL, la URL de la API y la clave pública con `npx supabase status` en ese directorio. Desde la raíz de Rumbope, aplica los archivos en este orden:

   ```powershell
   psql '<URL_POSTGRES_LOCAL>' -v ON_ERROR_STOP=1 -f pruebas/esquema-demo.sql
   psql '<URL_POSTGRES_LOCAL>' -v ON_ERROR_STOP=1 -f dashboard/supabase/001_dashboard_readonly.sql
   ```

2. Crea dos cuentas ficticias en Supabase Auth. Prepara el viaje con sus UUID y conserva el `viaje_id` devuelto:

   ```powershell
   psql '<URL_POSTGRES_LOCAL>' -v ON_ERROR_STOP=1 -v conductor_id='<UUID_CONDUCTOR>' -v admin_id='<UUID_ADMIN>' -f pruebas/preparar-viaje.sql
   ```

3. Con el emulador iniciado y `ANDROID_HOME` configurado, ejecuta `adb reverse tcp:54321 tcp:54321`. Desde `android/`, compila con la URL y la **clave pública local**:

   ```powershell
   .\gradlew.bat :app:assembleDebug '-PRUMBOPE_DEMO=true' '-PRUMBOPE_SUPABASE_URL=http://127.0.0.1:54321' '-PRUMBOPE_SUPABASE_KEY=<CLAVE_PUBLICA_LOCAL>'
   ```

   Si la API usa otro puerto, reemplaza `54321` tanto en los dos extremos de `adb reverse` como en la URL de Gradle. Instala el APK de `app/build/outputs/apk/debug/` en el emulador. Para la prueba instrumentada `ViajeDashboardTest`, usa un viaje nuevo en `ACEPTADO` y pasa los argumentos `viajeId`, `conductorEmail`, `conductorPassword`, `adminEmail` y `adminPassword` con datos ficticios.

4. Desde `dashboard/`, ejecuta:

   ```powershell
   .\scripts\start-local.ps1 -SupabaseDirectory '<DIRECTORIO_SUPABASE_LOCAL>'
   ```

   El script obtiene la URL y la clave pública de la instancia indicada. Abre `http://127.0.0.1:5501`, inicia sesión como administrador y localiza el viaje en **Viajes**. En Android, inicia sesión como conductor y pulsa **Ya llegué**. Vuelve a consultar el mismo viaje en el panel. Si el puerto web está ocupado, usa `-Port 5503` y abre el panel en ese puerto.

## Validación

El 12 de diciembre de 2026, la demostración local usó un viaje ficticio entre la Plaza de Armas de Lima y el Parque de la Exposición. La prueba instrumentada inició sesión como conductor en un emulador Android 37 y cambió el viaje de `ACEPTADO` a `EN_CAMINO`. Supabase guardó el cambio y Rumbope Admin mostró el mismo estado al abrir **Viajes** con la cuenta administrativa en Chromium.

El 16 de diciembre de 2026, en una instancia local aislada de Supabase:

| Comprobación | Resultado |
| --- | --- |
| Android, modo demo | Cinco pruebas instrumentadas aprobadas y ninguna fallida: sesión y perfil ausente, registro demo denegado, procesamiento de imágenes, cierre de Realtime y transición del viaje. |
| PostgreSQL | Pasaron las dos pruebas SQL: [consultas y permisos del panel](dashboard/scripts/check-sql.sql) y [viaje preasignado](pruebas/viaje-dashboard-demo.sql). Se comprobaron el acceso autorizado, las denegaciones y la transición permitida. Ambas pruebas revierten sus datos al terminar. |
| Android y panel en navegador | Con autenticación real de Supabase y cuentas ficticias, el panel denegó el acceso al conductor y autorizó a la cuenta administrativa. El mismo viaje pasó de `ACEPTADO` a `EN_CAMINO` al iniciarlo desde Android; el cambio se confirmó en PostgreSQL y en Chromium. Se consultaron por teclado los valores de ambos gráficos. |
| Android, modo normal | Compiló con `RUMBOPE_DEMO=false`. No se verificó su funcionamiento contra un backend completo. |

## Limitaciones

El modo `RUMBOPE_DEMO` usa cuentas preparadas de antemano y sólo permite iniciar un viaje preasignado (`ACEPTADO` → `EN_CAMINO`). No incluye alta ni edición persistente del perfil, publicación de disponibilidad, aceptación de solicitudes, cancelación ni liquidación de importes. El esquema de prueba no define reglas para esos otros recorridos.

El selector nativo de imágenes abrió, pero no se completó la selección visual ni se comprobó desde la interfaz que el formulario conservara sus datos. La prueba instrumentada sí verificó la reducción de tamaño y el rechazo de contenido inválido. No se realizó una evaluación con lector de pantalla ni se comprobó el refresco automático de un listado abierto. El esquema es para uso académico local, no para operar con pasajeros, conductores o viajes reales.

## Documentación

- [Glosario técnico](GLOSARIO.md).
- [Prueba instrumentada de integración](android/app/src/androidTest/java/com/example/rumbopeandroidapp/ViajeDashboardTest.kt).

## Procedencia

Proyecto del curso Lenguajes de Programación, ciclo 6 de Ingeniería de Sistemas e Informática de la UTP, incluido en Academia de Chilete DevPath.

Los datos utilizados en las pruebas son ficticios.
