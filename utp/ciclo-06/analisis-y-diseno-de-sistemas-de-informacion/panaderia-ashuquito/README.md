<!-- Plantilla: CDP-R03 | Versión: 1.2.0 -->

# Sistema Panadería Ashuquito

Aplicación web para gestionar las operaciones de venta, pedidos, producción y abastecimiento de una panadería, integrando el control de existencias de productos e insumos y el seguimiento de sus movimientos.

Forma parte de la colección de proyectos UTP de Chilete DevPath.

## Funcionalidades

- Registro y actualización de productos, insumos, clientes y proveedores.
- Registro de ventas con múltiples productos y descuento automático de existencias.
- Gestión de pedidos con fecha de entrega y seguimiento de estados.
- Registro de producción y consumo de insumos.
- Registro de abastecimientos con cantidades y costos unitarios.
- Consulta del inventario de productos e insumos.
- Historial de ventas, pedidos, producción y abastecimientos.
- Seguimiento de entradas y salidas de inventario.
- Visualización de indicadores generales y alertas de existencias bajas.

## Arquitectura del sistema

La aplicación utiliza una arquitectura en capas y el patrón Modelo-Vista-Controlador (MVC). Spring MVC procesa las solicitudes del navegador, Thymeleaf genera las vistas y los servicios coordinan las operaciones del negocio.

La persistencia se realiza mediante Spring Data JPA, Hibernate y MySQL.

```mermaid
flowchart TD
    WEB[Navegador web]
    MVC[Controladores Spring MVC]
    VIEW[Vistas Thymeleaf]
    SERVICE[Servicios]
    REPO[Repositorios JPA]
    DB[(MySQL)]

    WEB --> MVC
    MVC --> SERVICE
    MVC --> REPO
    SERVICE --> REPO
    REPO --> DB
    MVC --> VIEW
    VIEW --> WEB
```

Las operaciones de venta, producción y abastecimiento utilizan transacciones para mantener la consistencia entre los registros y las existencias. Las modificaciones del inventario emplean bloqueo pesimista de escritura.

## Estructura del proyecto

```text
panaderia-ashuquito/
├── database/
│   └── ashuquito_db.sql
├── docs/
│   ├── ARQUITECTURA.md
│   ├── operacion-local.md
│   └── PRUEBAS.md
├── src/
│   ├── main/
│   │   ├── java/pe/edu/utp/ashuquito/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   └── test/
├── .gitignore
├── pom.xml
└── README.md
```

| Componente   | Responsabilidad                                  |
| ------------ | ------------------------------------------------ |
| `config`     | Configuración y carga de datos iniciales.        |
| `controller` | Recepción de solicitudes y selección de vistas.  |
| `dto`        | Transferencia de datos de formularios.           |
| `model`      | Entidades y relaciones del dominio.              |
| `repository` | Acceso y persistencia de datos.                  |
| `service`    | Reglas de negocio y operaciones transaccionales. |
| `static`     | Estilos CSS y comportamiento JavaScript.         |
| `templates`  | Vistas HTML mediante Thymeleaf.                  |
| `database`   | Esquema inicial de MySQL.                        |
| `docs`       | Documentación técnica y operativa.               |

## Tecnologías y recursos

| Tecnología             | Versión o referencia       | Responsabilidad                          |
| ---------------------- | -------------------------- | ---------------------------------------- |
| Java                   | 17                         | Desarrollo de la aplicación.             |
| Spring Boot            | 4.1.2                      | Configuración y ejecución del sistema.   |
| Spring MVC             | Gestionada por Spring Boot | Controladores y solicitudes HTTP.        |
| Spring Data JPA        | Gestionada por Spring Boot | Acceso a datos.                          |
| Hibernate              | Gestionada por Spring Boot | Mapeo objeto-relacional.                 |
| Thymeleaf              | Gestionada por Spring Boot | Generación de vistas HTML.               |
| MySQL                  | 8                          | Persistencia relacional.                 |
| Maven                  | 3.9                        | Gestión de dependencias y construcción.  |
| H2                     | Dependencia de pruebas     | Base de datos en memoria.                |
| JUnit                  | Dependencia de pruebas     | Verificación automatizada.               |
| HTML, CSS y JavaScript | Estándares web             | Interfaz y comportamiento del navegador. |

## Modelo de datos

La base `ashuquito_db` contiene 16 tablas organizadas según las operaciones del negocio.

| Grupo          | Tablas                                       |
| -------------- | -------------------------------------------- |
| Catálogos      | `producto`, `insumo`, `cliente`, `proveedor` |
| Ventas         | `venta`, `detalle_venta`                     |
| Pedidos        | `pedido`, `detalle_pedido`                   |
| Producción     | `produccion`, `consumo_insumo`               |
| Abastecimiento | `abastecimiento`, `detalle_abastecimiento`   |
| Inventario     | `inventario_producto`, `inventario_insumo`   |
| Movimientos    | `movimiento_producto`, `movimiento_insumo`   |

El modelo utiliza claves primarias autoincrementales, claves foráneas y restricciones de unicidad para los registros de inventario.

### Operaciones de inventario

| Operación      | Productos   | Insumos     |
| -------------- | ----------- | ----------- |
| Abastecimiento | Sin cambios | Aumentan    |
| Producción     | Aumentan    | Disminuyen  |
| Venta          | Disminuyen  | Sin cambios |
| Pedido         | Sin cambios | Sin cambios |

Los pedidos no reservan existencias. El descuento de productos se realiza mediante una venta independiente.

### Estados de los pedidos

```mermaid
stateDiagram-v2
    [*] --> PENDIENTE
    PENDIENTE --> EN_PREPARACION
    EN_PREPARACION --> LISTO
    LISTO --> ENTREGADO
    PENDIENTE --> CANCELADO
    EN_PREPARACION --> CANCELADO
    LISTO --> CANCELADO
    ENTREGADO --> [*]
    CANCELADO --> [*]
```

El esquema relacional se encuentra en [database/ashuquito_db.sql](database/ashuquito_db.sql).

## Requisitos

- JDK 17 o posterior.
- Maven 3.9.
- MySQL 8.
- Navegador web moderno.
- Conexión a Internet para la descarga inicial de dependencias.

## Configuración del entorno

La configuración se encuentra en `src/main/resources/application.properties`.

| Variable      | Finalidad                   | Valor predeterminado                           |
| ------------- | --------------------------- | ---------------------------------------------- |
| `DB_URL`      | Dirección de conexión JDBC. | MySQL local, puerto 3306, base `ashuquito_db`. |
| `DB_USER`     | Usuario de conexión.        | `ashuquito_app`                                |
| `DB_PASSWORD` | Contraseña del usuario.     | Sin valor predeterminado.                      |

La contraseña debe configurarse mediante variables de entorno. Los archivos `.env` no se cargan automáticamente.

Hibernate utiliza `ddl-auto=update`, por lo que la cuenta de conexión requiere los permisos correspondientes para actualizar el esquema.

## Instalación y ejecución

1. Iniciar MySQL.
2. Ejecutar el script `database/ashuquito_db.sql`.
3. Configurar las variables de conexión.
4. Abrir una terminal desde la raíz del proyecto.
5. Ejecutar:

```bash
mvn spring-boot:run
```

Acceder a [http://localhost:8080](http://localhost:8080).

Para generar el archivo JAR:

```bash
mvn clean package
```

Para ejecutar la aplicación empaquetada:

```bash
java -jar target/ashuquito-sistema-0.0.1-SNAPSHOT.jar
```

La configuración detallada se encuentra en la [guía de ejecución local](docs/operacion-local.md).

Cuando el catálogo de productos está vacío, el sistema carga cuatro productos con existencias de demostración.

## Módulos del sistema

| Módulo         | Ruta principal     |
| -------------- | ------------------ |
| Inicio         | `/`                |
| Productos      | `/productos`       |
| Insumos        | `/insumos`         |
| Clientes       | `/clientes`        |
| Proveedores    | `/proveedores`     |
| Ventas         | `/ventas`          |
| Pedidos        | `/pedidos`         |
| Producción     | `/produccion`      |
| Abastecimiento | `/abastecimientos` |
| Inventario     | `/inventario`      |
| Movimientos    | `/movimientos`     |

## Seguridad

- Configuración de credenciales mediante variables de entorno.
- Validación de cantidades, precios y disponibilidad de existencias en los servicios.
- Operaciones transaccionales para ventas, producción y abastecimiento.
- Bloqueo de registros de inventario durante sus modificaciones.
- Exclusión de archivos de configuración local y credenciales del control de versiones.

La aplicación está orientada a un entorno local y no incorpora autenticación ni autorización de usuarios.

## Validación

El proyecto incluye pruebas de integración mediante `FlujosIntegradosTest`, utilizando Spring Boot, Spring Data JPA y H2 en memoria.

```bash
mvn test
```

Las pruebas registradas fueron ejecutadas con JDK 25.0.1 y compilación para Java 17.

| Prueba                                              | Resultado |
| --------------------------------------------------- | --------- |
| Flujo de abastecimiento, producción, venta y pedido | Aprobada  |
| Reversión de venta por existencias insuficientes    | Aprobada  |
| Reversión de producción por insumos insuficientes   | Aprobada  |

### Resultado del flujo integrado

| Indicador                        | Resultado |
| -------------------------------- | --------: |
| Insumo recibido                  |     10 kg |
| Insumo consumido                 |    2,5 kg |
| Insumo disponible                |    7,5 kg |
| Unidades producidas              |        20 |
| Unidades vendidas                |         3 |
| Existencias finales del producto |        17 |
| Importe de venta                 |   S/ 4,50 |

El registro posterior de un pedido conserva las 17 unidades disponibles.

La matriz de pruebas funcionales y sus evidencias se encuentran en [Pruebas del sistema](docs/PRUEBAS.md).

## Limitaciones

- La aplicación está diseñada para ejecución local.
- No incorpora autenticación, autorización, facturación electrónica ni contabilidad.
- Los pedidos no reservan automáticamente existencias.
- Los umbrales de alerta de inventario son fijos.
- Las existencias iniciales de demostración no generan movimientos de inventario.
- Las pruebas automatizadas utilizan H2; la validación integral con MySQL requiere comprobaciones adicionales.
- La configuración local de MySQL no utiliza TLS.

## Documentación

- [Arquitectura del sistema](docs/ARQUITECTURA.md).
- [Guía de ejecución local](docs/operacion-local.md).
- [Pruebas del sistema](docs/PRUEBAS.md).
- [Esquema de base de datos](database/ashuquito_db.sql).

## Procedencia

Proyecto académico desarrollado por Adrián Iván Pisco Soto durante el sexto ciclo de Ingeniería de Sistemas e Informática de la Universidad Tecnológica del Perú (UTP), en el curso Análisis y Diseño de Sistemas de Información.

El sistema incorpora datos de demostración que no representan las existencias reales de la panadería.
