<!-- Plantilla: CDP-R03 | Versión: 1.1.0 -->

# Gestión de Inventario Java

Aplicación de consola desarrollada en Java para administrar el inventario de una tienda de accesorios de cómputo. Permite gestionar productos, controlar existencias, registrar ventas y consultar resúmenes por categoría mediante arreglos, matrices y programación orientada a objetos.

Forma parte de la colección de proyectos UTP de Chilete DevPath.

## Funcionalidades

- Listado, registro, búsqueda, modificación y eliminación de productos.
- Administración de precios, categorías y existencias.
- Registro de ventas y actualización del stock disponible.
- Cálculo del importe total de cada venta.
- Generación de reportes de inventario.
- Resumen de productos y unidades disponibles por categoría.
- Validación de datos y manejo de excepciones.

## Estructura del proyecto

El código fuente se encuentra organizado bajo el paquete `pe.edu.utp.inventario`.

| Componente | Responsabilidad |
| --- | --- |
| `app/Main.java` | Menú principal y coordinación de las operaciones. |
| `modelo/Producto.java` | Atributos del producto, validaciones y operaciones de venta. |
| `servicio/Inventario.java` | Administración de productos, búsquedas y generación de reportes. |
| `util/Consola.java` | Lectura y validación de entradas por consola. |
| `excepciones/DatoInvalidoException.java` | Tratamiento de errores de validación y reglas de negocio. |

El inventario utiliza un arreglo de objetos con capacidad para 20 productos. Los resúmenes por categoría se generan mediante una matriz que contabiliza los productos registrados y las unidades disponibles.

## Tecnologías y recursos

- Java.
- Programación orientada a objetos.
- Encapsulamiento de atributos.
- Arreglos unidimensionales y bidimensionales.
- Estructuras de control y métodos.
- Manejo de excepciones personalizadas.
- Entrada y salida mediante consola.

## Requisitos

- JDK 17 o posterior.
- Terminal con acceso a los comandos `java` y `javac`.

No requiere bibliotecas externas, gestores de dependencias, bases de datos ni conexión a Internet.

## Compilación y ejecución

Desde la raíz del proyecto, ejecutar en PowerShell:

```powershell
$fuentes = Get-ChildItem -Path src -Recurse -File -Filter *.java |
    Select-Object -ExpandProperty FullName

javac -encoding UTF-8 -d out $fuentes

if ($LASTEXITCODE -eq 0) {
    java -cp out pe.edu.utp.inventario.app.Main
}
```

La aplicación inicia con cuatro productos de ejemplo y presenta el menú de operaciones.

## Uso

| Opción | Operación                        |
| ------ | -------------------------------- |
| A      | Mostrar inventario.              |
| B      | Registrar producto.              |
| C      | Buscar producto por código.      |
| D      | Modificar producto.              |
| E      | Eliminar producto.               |
| F      | Registrar venta.                 |
| G      | Consultar resumen por categoría. |
| X      | Finalizar la sesión.             |

Los precios se expresan en soles y admiten punto o coma como separador decimal. La búsqueda por código no distingue entre mayúsculas y minúsculas.

## Validación

La aplicación fue compilada y ejecutada satisfactoriamente. Las pruebas funcionales comprobaron las operaciones del inventario, el registro de ventas y las restricciones de validación.

| Comprobación                                                | Resultado |
| ----------------------------------------------------------- | --------- |
| Compilación y ejecución                                     | Correcto  |
| Registro, búsqueda, modificación y eliminación de productos | Correcto  |
| Cálculo del importe de venta                                | Correcto  |
| Descuento de existencias                                    | Correcto  |
| Rechazo de códigos duplicados                               | Correcto  |
| Rechazo de precios y cantidades inválidas                   | Correcto  |
| Rechazo de ventas con stock insuficiente                    | Correcto  |
| Generación de resúmenes por categoría                       | Correcto  |
| Restablecimiento de datos al iniciar una nueva sesión       | Correcto  |

## Limitaciones

- El inventario admite un máximo de 20 productos.
- La información se almacena en memoria y no se conserva al finalizar la ejecución.
- No incorpora una interfaz gráfica.
- No genera comprobantes ni conserva un historial de ventas.

## Procedencia

Proyecto académico desarrollado durante el tercer ciclo de Ingeniería de Sistemas e Informática de la Universidad Tecnológica del Perú (UTP), en el curso Taller de Programación.

Los datos utilizados son ficticios.
