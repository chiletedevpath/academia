# SIGECAP Securty Total — Mockups de referencia

Diseños Swing separados del proyecto funcional `sigecap-jv`. Utilizan datos de ejemplo y todavía no tienen persistencia ni reglas de negocio.

Los diseños de Personal y Capacitaciones se recuperaron del contenido original leído durante la revisión. Las demás pantallas se separaron de las vistas conservadas al consolidar el proyecto; sus ventanas y menús se reconstruyeron para ejecutarlas independientemente.

```powershell
.\ejecutar.ps1 -JavaHome 'C:\Users\Adria\.jdks\ms-17.0.18' -Pantalla Personal
```

Pantallas: `Login`, `Administrador`, `Responsable`, `Supervisor`, `Trabajador`, `Personal`, `Capacitaciones`, `Seguimiento`, `Reportes`, `Usuarios`, `MisCapacitaciones` y `Alertas`.

Requiere Java 17 o superior. `src/com/sigecapjv` contiene las vistas y un único punto de entrada. `out` es una salida regenerable.

## Ejecutar desde IntelliJ IDEA

Abre esta carpeta, `sigecap-jv-mockups`, con File > Open. En el selector de ejecución elige `Mockup - Login`, `Mockup - Personal` u otra de las doce opciones y pulsa Run. Si el proyecto estaba abierto antes de agregar estas configuraciones, ciérralo y vuelve a abrirlo.

Todas las pantallas se ejecutan a través de `com.sigecapjv.Main`, pasando el nombre de pantalla como argumento. Las clases `*Frame` no tienen un método `main` propio: selecciona la configuración de la pantalla en lugar de `Current File`.

Si IntelliJ informa que falta el SDK, selecciona un JDK instalado de versión 17 o superior en File > Project Structure > Project > SDK. No se requieren librerías externas ni descargas de Maven.
