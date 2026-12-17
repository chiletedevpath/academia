<!-- Plantilla: CDP-G01 | Versión: 1.0.0 -->

# Glosario — Rumbope

Términos utilizados en la aplicación Android, el panel administrativo y su integración con Supabase.

## Aplicación móvil

| Término | Definición | Aplicación en Rumbope | Fuente |
| --- | --- | --- | --- |
| Jetpack Compose | Herramientas declarativas para construir interfaces nativas de Android con Kotlin. | Implementa las pantallas de la app, incluido el panel del conductor. | [1] |

## Identidad y acceso

| Término | Definición | Aplicación en Rumbope | Fuente |
| --- | --- | --- | --- |
| Autenticación | Proceso de comprobar la identidad con la que un usuario accede a un sistema. | Supabase Auth identifica al conductor en Android y al administrador en el panel. | [2] |
| Autorización | Decisión sobre los recursos y las operaciones que puede utilizar una identidad. | Las funciones del panel comprueban si la cuenta está habilitada como administradora. | [2], [3] |
| Seguridad por fila (RLS) | Políticas de PostgreSQL que determinan sobre qué filas puede actuar un rol mediante una operación. | El esquema de prueba aplica políticas sobre `viajes` para limitar las operaciones del conductor. | [3] |

## Integración de datos

| Término | Definición | Aplicación en Rumbope | Fuente |
| --- | --- | --- | --- |
| Llamada a procedimiento remoto (RPC) | Invocación de una operación que se ejecuta en otro componente y puede devolver un resultado. | El panel invoca `dashboard_access`, `dashboard_overview` y `dashboard_list` mediante el cliente de Supabase. | [4] |

## Referencias

1. Android Developers. (s. f.). [Jetpack Compose](https://developer.android.com/compose).
2. Supabase. (s. f.). [Auth](https://supabase.com/docs/guides/auth).
3. Supabase. (s. f.). [Row Level Security](https://supabase.com/docs/guides/database/postgres/row-level-security).
4. Supabase. (s. f.). [Database functions](https://supabase.com/docs/guides/database/functions).

## Documentación

- [Rumbope](README.md).
