# Sistema de información de la Panadería Ashuquito

Aplicación web para registrar las ventas, los pedidos, la producción y el abastecimiento de la Panadería Ashuquito. Estas operaciones comparten el inventario de productos e insumos, lo que permite consultar las existencias y seguir sus movimientos desde un mismo sistema.

El proyecto forma parte del curso de Análisis y Diseño de Sistemas de Información de la Universidad Tecnológica del Perú. Autor: Adrián Iván Pisco Soto.

## Funcionalidades

- Registro y edición de productos, insumos, clientes y proveedores.
- Ventas con varios productos, cálculo del total y descuento de existencias.
- Pedidos con fecha de entrega y seguimiento de estados.
- Registro de producción y de los insumos consumidos.
- Abastecimiento de insumos por proveedor.
- Consulta de inventario, ventas y movimientos.

El panel de inicio reúne los accesos principales, los contadores de registros y las alertas de existencias bajas.

## Requisitos

- JDK 17 o superior.
- Maven 3.9 o el Maven integrado en IntelliJ IDEA.
- MySQL 8.

La aplicación utiliza Spring Boot 4.1.2, Thymeleaf y Spring Data JPA. El proyecto compila para Java 17; el empaquetado y las pruebas se ejecutaron con JDK 25.0.1.

## Instalación

1. Clonar el repositorio o descargarlo desde **Code → Download ZIP** y descomprimirlo.
2. Abrir la carpeta del proyecto en IntelliJ IDEA y cargar las dependencias de `pom.xml`.
3. Iniciar MySQL y ejecutar [database/ashuquito_db.sql](../database/ashuquito_db.sql).
4. Configurar la conexión en las variables de entorno de la aplicación:

| Variable | Descripción | Valor predeterminado |
|---|---|---|
| `DB_URL` | Dirección JDBC de MySQL | Servidor local, puerto 3306, base `ashuquito_db` |
| `DB_USER` | Usuario de la base de datos | `ashuquito_app` |
| `DB_PASSWORD` | Contraseña del usuario | Sin valor predeterminado |

En IntelliJ, las variables se ingresan en **Run → Edit Configurations → Environment variables**. La cuenta MySQL debe tener acceso a la base y permisos para las actualizaciones de esquema realizadas por Hibernate. Las credenciales se mantienen fuera del código. Los archivos `.env` no se cargan automáticamente.

5. Ejecutar `PanaderiaAshuquitoApplication` y abrir [http://localhost:8080](http://localhost:8080).

También se puede iniciar desde la terminal:

```bash
mvn spring-boot:run
```

Cuando la base no contiene productos, la aplicación carga cuatro productos con existencias de ejemplo. Estos datos se utilizan para demostración y no representan el inventario real de la panadería.

## Compilación y pruebas

```bash
mvn clean package
```

El comando ejecuta las pruebas y genera `target/ashuquito-sistema-0.0.1-SNAPSHOT.jar`. Para iniciarlo, con las variables de conexión configuradas:

```bash
java -jar target/ashuquito-sistema-0.0.1-SNAPSHOT.jar
```

Las pruebas también pueden ejecutarse por separado con `mvn test`. Utilizan H2 en memoria y no requieren una conexión a MySQL.

## Organización del proyecto

```text
src/main/java/pe/edu/utp/ashuquito/
  controller/   Controladores web
  dto/          Formularios
  service/      Reglas de negocio
  repository/   Acceso a datos
  model/        Entidades JPA
  config/       Datos iniciales
src/main/resources/
  templates/    Vistas Thymeleaf
  static/       Estilos y JavaScript
src/test/       Pruebas de integración
database/       Esquema MySQL
docs/           Arquitectura y pruebas
```

La [documentación técnica](ARQUITECTURA.md) describe los módulos, las reglas del inventario y la persistencia. Los escenarios y resultados están en [Pruebas](PRUEBAS.md).

## Alcance

Esta versión funciona en un entorno local y no incorpora autenticación ni permisos por usuario. Los perfiles de propietaria y panadero representan las responsabilidades definidas en el análisis del sistema.

Los pedidos no reservan existencias ni generan ventas automáticamente. Tampoco se incluyen facturación electrónica, contabilidad, recetas de producción, reportes exportables o respaldos automáticos.
