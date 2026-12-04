# SIGECAP Securty Total

Sistema de escritorio para gestionar capacitaciones del área de Operaciones de Securty Total.

## Contexto académico

| Campo | Detalle |
| --- | --- |
| Institución | Universidad Tecnológica del Perú |
| Curso | Curso Integrador I |
| Ciclo | 06 |
| Modalidad en Academia | Proyecto individual |
| Desarrollo del código | Adrián Iván Pisco Soto |

## Objetivo

Centralizar la programación de cursos, el registro de asistencia y el seguimiento de certificados y vencimientos.

## Alcance funcional

- Gestión de trabajadores, cuentas y permisos por perfil.
- Programación de sesiones, asignación de participantes, asistencia y resultados.
- Consulta de historiales, certificados y alertas de vencimiento.

## Evolución de la interfaz

| Etapa | Qué muestra |
| --- | --- |
| Mockups | Prototipos Swing para revisar la navegación y la distribución de las pantallas. |
| Interfaz implementada | Aplicación Swing conectada a MySQL para gestionar personal, capacitaciones y vencimientos. |

## Conceptos aplicados

Java 17 y Swing para la interfaz, MVC para separar presentación y control, y DAO con JDBC para persistir los datos en MySQL.

## Componentes principales

| Carpeta | Contenido |
| --- | --- |
| `mockups/` | Prototipos Swing y script de arranque. |
| `aplicacion/` | Código de la interfaz implementada, scripts de ejecución y pruebas. |
| `database/` | Esquema MySQL, migraciones y guía de configuración. |
| `docs/` | Guía de implementación y operación local. |

## Ejecución local

- [Mockups Swing](mockups/README.md). Requieren Java y funcionan con datos de demostración.
- [Aplicación implementada](docs/implementacion.md). Requiere Java 17 y MySQL. La guía incluye el inicio local, Docker y las pruebas.

## Validación académica

La aplicación, sus pruebas y los mockups compilaron con destino Java 17. La ejecución local confirmó comprobaciones de acceso, permisos, asistencia, resultados y exportación PDF. Quedan pendientes la confirmación del resultado global de la suite y la validación con una instancia MySQL. [Guía de pruebas](docs/implementacion.md#pruebas)

## Estado

En desarrollo. Los mockups y la implementación están incorporados como evidencia de la misma entrega.

## Fuera de alcance

La entrega académica se ejecuta en un entorno local o de demostración. El despliegue operativo en la organización queda fuera de esta copia.

## Mejoras futuras

- Verificar de extremo a extremo el registro de una capacitación y el seguimiento de su vencimiento.
- Documentar con capturas el paso de los mockups a la interfaz implementada.

## Relación con Chilete DevPath

Los mockups permiten recorrer las pantallas que se plantearon al inicio. En la aplicación Swing se puede seguir cómo esas pantallas consultan capacitaciones y vencimientos desde MySQL según el perfil.
