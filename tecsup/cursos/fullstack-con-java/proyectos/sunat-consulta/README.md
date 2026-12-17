<!-- Plantilla: CDP-R03 | Versión: 1.1.0 -->

# SUNAT Consulta

Servicio REST desarrollado con Spring Boot para consultar información de contribuyentes mediante su Registro Único de Contribuyentes (RUC). Integra la API de Decolecta y utiliza una base de datos local para almacenar la información obtenida y el historial de consultas.

Forma parte de la colección de proyectos Tecsup de Chilete DevPath.

## Funcionalidades

- Consulta de información de contribuyentes por RUC.
- Validación del formato de RUC de once dígitos.
- Consulta de razón social, estado, condición del domicilio y dirección.
- Identificación de agentes de retención y buenos contribuyentes.
- Registro y actualización de contribuyentes consultados.
- Reutilización temporal de información almacenada.
- Consulta del historial de búsquedas por RUC.
- Manejo centralizado de errores de validación e integración externa.

## Arquitectura del sistema

El proyecto utiliza una arquitectura por capas que separa la recepción de solicitudes, las reglas de negocio, la integración externa y la persistencia de datos.

| Paquete      | Responsabilidad                                               |
| ------------ | ------------------------------------------------------------- |
| `controller` | Exposición de endpoints REST y validación de parámetros.      |
| `service`    | Procesamiento de consultas y reglas de negocio.               |
| `client`     | Comunicación con la API de Decolecta mediante OpenFeign.      |
| `config`     | Autenticación y tratamiento de errores del proveedor externo. |
| `repository` | Acceso a datos mediante Spring Data JPA.                      |
| `entity`     | Entidades de persistencia.                                    |
| `dto`        | Estructuras de transferencia de datos.                        |
| `mapper`     | Conversión de entidades a objetos de respuesta.               |
| `enums`      | Estados, condiciones y resultados de consultas.               |
| `exception`  | Manejo centralizado de excepciones.                           |

### Modelo de datos

| Entidad | Tabla | Responsabilidad |
| --- | --- | --- |
| `Company` | `company` | Almacenar la información de los contribuyentes consultados. |
| `Consulta` | `consulta` | Registrar el RUC consultado, resultado, fecha y datos asociados a errores. |

Un contribuyente puede estar relacionado con múltiples consultas. El RUC es único dentro de la tabla `company`.

### Procesamiento de consultas

El servicio comprueba si existe información almacenada para el RUC solicitado. Cuando la última consulta se realizó hace menos de diez minutos, reutiliza los datos locales y registra una nueva consulta sin realizar otra solicitud al proveedor.

Si no existe información previa o se supera dicho intervalo, consulta la API de Decolecta y registra o actualiza los datos del contribuyente.

El intervalo se mide desde la última consulta registrada, incluso si se atendió con datos locales. Por eso, diez minutos no es la antigüedad máxima de los datos obtenidos del proveedor.

## Tecnologías y recursos

- Java 17.
- Spring Boot 4.0.2.
- Spring Cloud 2025.1.0.
- Spring Web MVC.
- Spring Cloud OpenFeign.
- Spring Data JPA e Hibernate.
- Jakarta Bean Validation.
- H2.
- Jackson.
- Maven Wrapper.
- JUnit.

## Requisitos

- JDK 17.
- Token de acceso válido de Decolecta para realizar consultas externas.
- Conexión a Internet para acceder al proveedor.
- Puerto 8080 disponible.

No requiere instalar un servidor de base de datos ni Maven, ya que utiliza H2 y Maven Wrapper.

## Configuración

El servicio utiliza variables de entorno para configurar el acceso al proveedor y las opciones de ejecución local.

| Variable             | Descripción                           | Valor predeterminado     |
| -------------------- | ------------------------------------- | ------------------------ |
| `DECOLECTA_TOKEN`    | Token de autenticación del proveedor. | Sin valor predeterminado |
| `JPA_SHOW_SQL`       | Visualización de sentencias SQL.      | `false`                  |
| `H2_CONSOLE_ENABLED` | Habilitación de la consola H2.        | `true`                   |

Configurar las variables desde PowerShell:

```powershell
$env:DECOLECTA_TOKEN = "tu_token"
$env:JPA_SHOW_SQL = "false"
$env:H2_CONSOLE_ENABLED = "true"
```

Las solicitudes al proveedor utilizan autenticación Bearer. El token debe mantenerse fuera del código fuente y del repositorio.

### Base de datos

La aplicación utiliza H2 en memoria con la siguiente configuración local:

| Parámetro  | Valor                              |
| ---------- | ---------------------------------- |
| URL JDBC   | `jdbc:h2:mem:sunatdb`              |
| Usuario    | `sa`                               |
| Contraseña | Sin contraseña                     |
| Consola    | `http://localhost:8080/h2-console` |

La información almacenada se pierde al detener la aplicación.

## Ejecución

Desde la raíz del proyecto, con las variables de entorno configuradas:

```powershell
.\mvnw.cmd spring-boot:run
```

El servicio está disponible en `http://localhost:8080`.

## Contrato REST

| Método | Endpoint                         | Descripción                                        |
| ------ | -------------------------------- | -------------------------------------------------- |
| GET    | `/api/sunat/ruc/{ruc}`           | Consultar información de un contribuyente por RUC. |
| GET    | `/api/sunat/ruc/{ruc}/consultas` | Obtener el historial de consultas de un RUC.       |

### Consulta de contribuyentes

La respuesta contiene el RUC, razón social, estado del contribuyente, condición del domicilio, dirección, ubicación geográfica, indicadores tributarios e historial de consultas.

Ejemplo de solicitud desde PowerShell:

```powershell
$ruc = "RUC_DE_11_DIGITOS"
Invoke-RestMethod "http://localhost:8080/api/sunat/ruc/$ruc"
```

Reemplazar el valor de `$ruc` por el número que se desea consultar.

### Historial de consultas

Devuelve las consultas almacenadas para el RUC solicitado, ordenadas desde la más reciente hasta la más antigua.

```powershell
Invoke-RestMethod "http://localhost:8080/api/sunat/ruc/$ruc/consultas"
```

### Respuestas HTTP

| Código HTTP                 | Descripción                                               |
| --------------------------- | --------------------------------------------------------- |
| `200 OK`                    | Consulta realizada correctamente.                         |
| `400 Bad Request`           | El RUC no cumple el formato requerido.                    |
| `401 Unauthorized`          | Token del proveedor inválido o expirado.                  |
| `500 Internal Server Error` | Error interno no controlado por una excepción específica. |

Los errores HTTP del proveedor externo conservan su código de estado. Las respuestas gestionadas por el manejador de excepciones incluyen los campos `status` y `message`.

## Validación

La prueba automatizada de carga del contexto de Spring Boot fue ejecutada satisfactoriamente utilizando H2 en memoria.

| Comprobación                                 | Resultado |
| -------------------------------------------- | --------- |
| `SunatConsultaApplicationTests.contextLoads` | Aprobada  |

Para reproducir la prueba, usar un valor ficticio en `DECOLECTA_TOKEN`. La prueba solo inicia el contexto de Spring; no verifica el contrato de Decolecta ni realiza consultas externas:

```powershell
$env:DECOLECTA_TOKEN = "token_prueba"
.\mvnw.cmd test
```

## Limitaciones

- La información tributaria depende de la disponibilidad y condiciones de uso de Decolecta.
- Los datos almacenados en H2 se pierden al finalizar la ejecución.
- El registro de consultas fallidas puede revertirse cuando una excepción provoca el rollback de la transacción.
- No incorpora autenticación ni autorización para los consumidores de la API.
- La consola H2 está destinada exclusivamente al desarrollo local.
- No constituye un servicio oficial de SUNAT ni está destinado a entornos productivos.

## Procedencia

Proyecto académico desarrollado durante el curso Fullstack con Java de Tecsup e incorporado a la colección de proyectos de Chilete DevPath.
