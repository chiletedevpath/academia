<!-- Plantilla: CDP-G01 | Versión: 1.0.0 -->

# Glosario — JequeTech

## Identidad y acceso

| Término | Definición | Aplicación en JequeTech | Fuente |
| --- | --- | --- | --- |
| Autenticación | Proceso que comprueba la identidad de quien intenta acceder al sistema. | En `SeguridadConfig`, el proveedor de autenticación delega en `UsuarioService.autenticar` la comprobación del correo y la contraseña. | [1] |
| Autorización | Decisión que determina si una identidad puede acceder a un recurso o ejecutar una operación. | `SeguridadConfig` restringe los módulos por rol. Además, `OrdenServicioService.buscar` comprueba que la orden pertenezca al técnico que la consulta. | [2] |

## Persistencia y concurrencia

| Término | Definición | Aplicación en JequeTech | Fuente |
| --- | --- | --- | --- |
| Bloqueo optimista | Control de concurrencia que compara versiones para detectar cambios realizados entre la lectura y la actualización de un registro. | `OrdenJpa` utiliza `@Version`. Si dos personas editan la misma orden, la versión permite detectar que una de ellas trabajó con datos desactualizados. | [3] |
| Transacción declarativa | Conjunto de operaciones cuyos límites de confirmación y reversión se definen mediante configuración o anotaciones. | `OrdenServicioService` utiliza `@Transactional` para guardar los cambios de una orden junto con sus eventos. La prueba `rollbackIncluyeOrdenYEventos` comprueba su reversión conjunta. | [4] |

## Referencias

1. Spring Security. (s. f.). [_Servlet Authentication Architecture_](https://docs.spring.io/spring-security/reference/7.0/servlet/authentication/architecture.html).
2. Spring Security. (s. f.). [_Authorization Architecture_](https://docs.spring.io/spring-security/reference/servlet/authorization/architecture.html).
3. Jakarta EE. (s. f.). [_Version — Jakarta Persistence 3.2_](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/Version.html).
4. Spring Framework. (s. f.). [_Using @Transactional_](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html).

## Documentación

- [JequeTech](README.md).
