# JequeTech

Sistema web para seguir la reparación de un equipo desde que ingresa al taller hasta que se entrega.

## Contexto académico

| Campo | Detalle |
|---|---|
| Institución | UTP |
| Curso | Marcos de Desarrollo Web |
| Ciclo | 06 |
| Autor | Adrian Pisco |

## Objetivo

Trazar cada orden de servicio desde la recepción del equipo hasta su entrega.

## Alcance funcional

- El personal administrativo recibe equipos, asigna técnicos y registra entregas.
- El técnico diagnostica, registra el trabajo y finaliza la reparación.
- El administrador gestiona los usuarios y sus roles.

## Conceptos aplicados

Los controladores Spring MVC reciben los formularios de Thymeleaf. Spring Security controla qué acciones puede realizar cada rol y JPA guarda en MySQL 8.4 el historial de asignaciones, diagnósticos y entregas.

## Componentes principales

- `src/` contiene la aplicación Spring Boot y sus pruebas.
- `database/` contiene el esquema MySQL y comprobaciones de integridad.
- `scripts/` contiene los comandos de arranque y verificación.

## Ejecución local

Requiere Java 17, Docker y PowerShell. Sigue la [guía de operación local](docs/operacion-local.md) para configurar el administrador, levantar MySQL e iniciar la aplicación.

## Validación académica

La copia de Academia pasó 59 pruebas Maven con MySQL temporal. La guía conserva el recorrido de navegador documentado en el repositorio de origen y explica cómo repetirlo. [Ver guía de verificación](docs/VERIFICACION.md)

## Estado

En desarrollo.

## Fuera de alcance

El despliegue operativo queda fuera de la entrega académica.

## Mejoras futuras

Repetir el recorrido de navegador por rol en la copia de Academia.

## Relación con Chilete DevPath

La entrega muestra cómo un sistema web universitario integra persistencia, validación de formularios y permisos en un flujo de trabajo con varios roles.
