# Mockups de SIGECAP Securty Total

Prototipos de interfaz gráfica desarrollados en Java Swing para representar la distribución de los módulos, los formularios y las pantallas correspondientes a los perfiles de usuario.

Los mockups funcionan independientemente de la aplicación funcional, utilizan datos de demostración y no requieren conexión a MySQL.

## Pantallas disponibles

| Argumento           | Clase                    | Finalidad                                |
| ------------------- | ------------------------ | ---------------------------------------- |
| `Login`             | `LoginFrame`             | Inicio de sesión.                        |
| `Administrador`     | `DashboardFrame`         | Panel de administración.                 |
| `Responsable`       | `DashboardPerfilFrame`   | Panel del responsable de capacitaciones. |
| `Supervisor`        | `DashboardPerfilFrame`   | Panel de supervisión de operaciones.     |
| `Trabajador`        | `DashboardPerfilFrame`   | Panel del trabajador.                    |
| `Personal`          | `PersonalFrame`          | Gestión de trabajadores.                 |
| `Capacitaciones`    | `CapacitacionesFrame`    | Programación de capacitaciones.          |
| `Seguimiento`       | `SeguimientoFrame`       | Consulta de vigencias y vencimientos.    |
| `Reportes`          | `ReportesFrame`          | Consulta de indicadores y reportes.      |
| `Usuarios`          | `UsuariosFrame`          | Administración de cuentas.               |
| `MisCapacitaciones` | `MisCapacitacionesFrame` | Consulta individual de capacitaciones.   |
| `Alertas`           | `AlertasFrame`           | Visualización de notificaciones.         |

## Estructura

```text
mockups/
├── src/com/sigecap/
│   ├── AlertasFrame.java
│   ├── CapacitacionesFrame.java
│   ├── DashboardFrame.java
│   ├── DashboardPerfilFrame.java
│   ├── LoginFrame.java
│   ├── Main.java
│   ├── MisCapacitacionesFrame.java
│   ├── PersonalFrame.java
│   ├── ReportesFrame.java
│   ├── SeguimientoFrame.java
│   └── UsuariosFrame.java
├── ejecutar.ps1
└── README.md
```

La clase `Main` selecciona la pantalla mediante un argumento e inicia la interfaz gráfica en el hilo de despacho de eventos de Swing (EDT).

La carpeta `out/` se genera durante la compilación y no forma parte del código fuente.

## Requisitos

- JDK 17 o posterior.
- Entorno gráfico compatible con Java Swing.
- PowerShell para utilizar el script de ejecución en Windows.

No requiere bibliotecas externas, Maven ni conexión a una base de datos.

## Ejecución

### PowerShell

Desde la raíz del proyecto SIGECAP:

```powershell
.\mockups\ejecutar.ps1 -Pantalla Login
```

Para ejecutar otro prototipo:

```powershell
.\mockups\ejecutar.ps1 -Pantalla Personal
```

Si el JDK no está configurado en `JAVA_HOME` o en el `PATH`, indicar su ubicación:

```powershell
.\mockups\ejecutar.ps1 `
    -JavaHome 'C:\ruta\al\jdk' `
    -Pantalla Capacitaciones
```

Cuando no se especifica una pantalla, se muestra el prototipo de inicio de sesión.

### IntelliJ IDEA

Abrir la carpeta `mockups`, configurar un JDK 17 o posterior y establecer `src` como carpeta de código fuente.

Crear una configuración de ejecución de tipo Application con los siguientes parámetros:

| Parámetro         | Valor                                          |
| ----------------- | ---------------------------------------------- |
| Main class        | `com.sigecap.Main`                             |
| Program arguments | Nombre de la pantalla, por ejemplo `Personal`. |
| JDK               | 17 o posterior.                                |

Las clases que terminan en `Frame` se ejecutan mediante `Main`.

## Validación

El 15/12/2026 se realizó la compilación con OpenJDK 21.0.12.1 y compatibilidad para Java 17, utilizando las opciones `--release 17`, `-encoding UTF-8` y `-Xlint:all`.

| Comprobación                     | Resultado |
| -------------------------------- | --------: |
| Archivos Java compilados         |        11 |
| Archivos `.class` generados      |        21 |
| Errores de compilación           |         0 |
| Advertencias del compilador      |        20 |
| Pantallas abiertas correctamente |     12/12 |

### Resultados de apertura

| Pantallas | Dimensiones obtenidas | Resultado |
| --- | --- | --- |
| Login | 900 × 540 px | Correcto |
| Administrador, Responsable, Supervisor, Trabajador y Personal | 1200 × 720 px | Correcto |
| Capacitaciones, Seguimiento, Reportes, Usuarios, MisCapacitaciones y Alertas | 1220 × 720 px | Correcto |

La comprobación se realizó mediante una clase de prueba temporal y un entorno gráfico virtual Xvfb. Cada pantalla se abrió mediante `Main`, se verificaron su visibilidad y dimensiones, y posteriormente se cerró.

Las advertencias corresponden a la serialización de las clases Swing y al posible escape de referencias durante su inicialización.

La prueba acredita la apertura de las 12 ventanas, no una validación visual completa ni la ejecución de operaciones del negocio.

## Alcance

Los prototipos representan las interfaces del sistema. No implementan autenticación real, persistencia, control efectivo de permisos ni operaciones de negocio.

Las pantallas de Personal y Capacitaciones conservan los diseños originales. Las demás se organizaron a partir de las vistas conservadas del proyecto para permitir su ejecución independiente.

La implementación funcional se encuentra en el directorio `aplicacion/`.

## Documentación

- [SIGECAP Securty Total](../README.md).
- [Implementación del sistema](../docs/implementacion.md).
