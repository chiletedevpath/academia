# Ejecución local

## Requisitos

- JDK 17 o posterior.
- Maven 3.9 o Maven integrado en IntelliJ IDEA.
- MySQL 8.
- Navegador web moderno.

El proyecto utiliza Spring Boot 4.1.2 y compila con compatibilidad para Java 17. Las pruebas registradas durante su desarrollo se ejecutaron con JDK 25.0.1.

## 1. Preparar la base de datos

Iniciar MySQL y ejecutar el script [ashuquito_db.sql](../database/ashuquito_db.sql) mediante MySQL Workbench o el cliente de MySQL.

El script crea la base `ashuquito_db` y sus tablas cuando todavía no existen. No elimina ni reinicia los registros existentes.

La aplicación utiliza una cuenta dedicada denominada `ashuquito_app`. Si todavía no existe, crearla desde una sesión administrativa de MySQL:

```sql
CREATE USER 'ashuquito_app'@'localhost'
IDENTIFIED BY 'REEMPLAZAR_CON_CONTRASENA_LOCAL';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
ON ashuquito_db.*
TO 'ashuquito_app'@'localhost';
```

Sustituir el marcador por una contraseña propia antes de ejecutar las instrucciones. Si la cuenta ya existe, comprobar sus privilegios sin volver a crearla.

Hibernate utiliza `ddl-auto=update`, por lo que requiere permisos para actualizar el esquema.

## 2. Configurar la conexión

La configuración se encuentra en `src/main/resources/application.properties`.

| Variable      | Finalidad                | Valor predeterminado                              |
| ------------- | ------------------------ | ------------------------------------------------- |
| `DB_URL`      | Dirección JDBC de MySQL. | Servidor local, puerto 3306, base `ashuquito_db`. |
| `DB_USER`     | Usuario de conexión.     | `ashuquito_app`                                   |
| `DB_PASSWORD` | Contraseña de conexión.  | Sin valor predeterminado.                         |

### PowerShell

Desde la raíz del proyecto:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/ashuquito_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima"
$env:DB_USER = "ashuquito_app"

$env:DB_PASSWORD = [System.Net.NetworkCredential]::new(
    "",
    (Read-Host "Contraseña de MySQL" -AsSecureString)
).Password

$env:SERVER_ADDRESS = "127.0.0.1"
```

La variable `SERVER_ADDRESS` restringe el acceso al servidor web al equipo local.

### IntelliJ IDEA

1. Abrir el proyecto y cargar las dependencias de `pom.xml`.
2. Acceder a **Run → Edit Configurations**.
3. Seleccionar `PanaderiaAshuquitoApplication`.
4. Configurar las variables en **Environment variables**.
5. Guardar la configuración.

Las credenciales deben mantenerse fuera del código fuente y del control de versiones. Los archivos `.env` no se cargan automáticamente.

## 3. Iniciar la aplicación

Desde la terminal:

```bash
mvn spring-boot:run
```

También puede ejecutarse la clase `PanaderiaAshuquitoApplication` desde IntelliJ IDEA.

Acceder a:

http://localhost:8080

Cuando el catálogo de productos está vacío, la aplicación registra cuatro productos con existencias de demostración. Estos datos no representan el inventario real de la panadería.

## 4. Compilación y empaquetado

```bash
mvn clean package
```

El comando compila el proyecto, ejecuta las pruebas y genera el archivo:

```text
target/ashuquito-sistema-0.0.1-SNAPSHOT.jar
```

Para ejecutar la aplicación empaquetada, mantener configuradas las variables de entorno y utilizar:

```bash
java -jar target/ashuquito-sistema-0.0.1-SNAPSHOT.jar
```

## 5. Pruebas automatizadas

```bash
mvn test
```

Las pruebas utilizan H2 en memoria mediante el perfil `test`. No requieren una conexión a MySQL.

Los escenarios y resultados se encuentran en [Pruebas del sistema](PRUEBAS.md).

## 6. Finalizar la ejecución

Detener la aplicación mediante `Ctrl + C` en la terminal o mediante el botón **Stop** de IntelliJ IDEA.

Si se utilizaron variables de entorno en PowerShell, retirar la contraseña de la sesión cuando termine la ejecución:

```powershell
Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue
```

## Documentación

- [Sistema Panadería Ashuquito](../README.md).
- [Arquitectura del sistema](ARQUITECTURA.md).
- [Pruebas del sistema](PRUEBAS.md).
