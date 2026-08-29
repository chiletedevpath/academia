# SUNAT Consulta

Backend académico desarrollado con Spring Boot para consultar información de RUC mediante un proveedor externo y registrar historial local de consultas.

## Contexto académico

| Dato | Detalle |
|---|---|
| Institución | Tecsup |
| Curso | Fullstack con Java |
| Enfoque | Backend |
| Tipo | Proyecto académico |
| Lenguaje | Java 17 |
| Base local | H2 en memoria |

## Objetivo

Practicar integración con APIs externas, validación de parámetros, persistencia con JPA y manejo de errores en un backend Java.

## Funcionalidades

- Consulta de datos por RUC.
- Validación de RUC de 11 dígitos.
- Integración HTTP mediante OpenFeign.
- Registro de empresas consultadas.
- Historial de consultas por RUC.
- Registro de consultas exitosas y fallidas.
- Manejo de errores del proveedor externo.
- Base de datos H2 en memoria para práctica local.

## Arquitectura

El proyecto separa responsabilidades en controlador REST, servicio de consulta, cliente OpenFeign, repositorios JPA, entidades y manejo de excepciones. La API externa actúa como proveedor de información y H2 conserva el historial durante la ejecución local.

## Endpoints principales

| Método | Ruta | Uso |
|---|---|---|
| GET | `/api/sunat/ruc/{ruc}` | Consultar información de una empresa por RUC. |
| GET | `/api/sunat/ruc/{ruc}/consultas` | Consultar historial de búsquedas de un RUC. |

## Configuración local

```env
DECOLECTA_TOKEN=token_local
JPA_SHOW_SQL=false
H2_CONSOLE_ENABLED=true
```

La consola H2 se habilita únicamente para aprendizaje local. Debe establecerse `H2_CONSOLE_ENABLED=false` antes de ejecutar el backend en un entorno accesible desde Internet.

## Ejecución y validación

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd test
```

Validación actual: los tests se ejecutan correctamente usando H2 en memoria.

## Estado actual

| Punto | Estado |
|---|---|
| Consulta y validación de RUC | Implementadas |
| Integración mediante OpenFeign | Implementada |
| Historial en H2 | Implementado para ejecución local |
| Tests automatizados | Ejecutados correctamente con H2 |
| Disponibilidad del proveedor externo | Dependencia externa no garantizada |

## Fuera de alcance

- Uso productivo o representación oficial de SUNAT.
- Persistencia duradera en una base de datos de producción.
- Garantizar disponibilidad, exactitud o límites del proveedor externo.
- Exponer credenciales dentro del repositorio.

## Mejoras futuras

- Agregar ejemplos de respuesta JSON.
- Documentar casos de error del proveedor.
- Agregar pruebas de controlador y servicio con mocks.
- Evaluar caché o control de reintentos para llamadas externas.

## Relación con Chilete DevPath

Este proyecto forma parte de `academia` como evidencia del curso Fullstack con Java. Demuestra integración backend y no se presenta como servicio oficial ni como producto comercial.

La progresión didáctica relacionada se encuentra en [Backend](https://github.com/chiletedevpath/aprendizaje/tree/main/09-backend), especialmente integración con servicios externos y persistencia.
