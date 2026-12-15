<!-- Plantilla: CDP-R03 | Versión: 1.2.0 -->

# Gestión Clínica con Estructuras de Datos

Aplicación de consola desarrollada en Java que representa procesos de gestión clínica mediante algoritmos, estructuras de datos y programación orientada a objetos. Permite ejecutar escenarios demostrativos relacionados con pacientes, citas médicas, salas de espera, tratamientos y pagos.

Forma parte de la colección de proyectos UTP de Chilete DevPath.

## Funcionalidades

- Registro, consulta, búsqueda, actualización y eliminación de pacientes mediante escenarios precargados.
- Registro de citas y contabilización de citas por médico y día.
- Simulación de salas de espera mediante colas FIFO.
- Consulta del historial reciente de citas mediante pilas LIFO.
- Organización, búsqueda y eliminación de médicos mediante un árbol binario de búsqueda.
- Ordenamiento de pacientes, citas y pagos.
- Representación de tratamientos, recetas e historiales clínicos.
- Procesamiento de pagos y representación de boletas y facturas.
- Generación de reportes y exportación de información a archivos CSV.

## Arquitectura del sistema

La aplicación utiliza una organización modular por responsabilidades. La clase `Main` coordina el menú y los escenarios demostrativos, mientras que los servicios administran las operaciones sobre las entidades del dominio clínico.

Las estructuras de datos y los algoritmos cuentan con implementaciones independientes. Las interfaces establecen contratos para las operaciones de registro, procesamiento de pagos, generación de reportes y tipos abstractos de datos.

La información se administra en memoria y puede exportarse mediante clases destinadas al manejo de archivos CSV.

## Estructura del proyecto

El código fuente se encuentra organizado bajo el paquete `pe.com.utp`.

| Paquete        | Responsabilidad                                                  |
| -------------- | ---------------------------------------------------------------- |
| `app`          | Punto de entrada y coordinación de los escenarios.               |
| `algoritmos`   | Búsqueda, ordenamiento y recursividad.                           |
| `estructuras`  | Listas enlazadas, colas, pilas, matrices y árboles.              |
| `interfaces`   | Contratos de operaciones y tipos abstractos de datos.            |
| `modelo`       | Entidades del dominio clínico y enumeraciones.                   |
| `persistencia` | Exportación de pacientes, citas y pagos.                         |
| `servicios`    | Operaciones de registro, consulta y generación de reportes.      |
| `util`         | Funciones auxiliares de consola, fechas, códigos y validaciones. |

### Estructuras de datos

| Estructura | Implementación | Aplicación |
| --- | --- | --- |
| Arreglo unidimensional | `PacienteService`, `CitaService`, `PagoService` | Almacenamiento de pacientes, citas y pagos. |
| Matriz | `MatrizHorarios` | Conteo de citas por médico y día laboral. |
| Lista enlazada simple | `ListaPacientes`, `ListaCitas` | Organización y recorrido de pacientes y citas. |
| Cola FIFO | `ColaPacientes` | Simulación del orden de atención. |
| Pila LIFO | `PilaHistorialCitas` | Consulta y retiro de citas recientes. |
| Árbol binario de búsqueda | `ArbolDoctoresBusqueda` | Organización de médicos por código. |

El árbol binario de búsqueda permite insertar, buscar y eliminar médicos, además de efectuar recorridos en preorden, inorden y postorden.

### Algoritmos implementados

| Algoritmo | Implementación | Aplicación | Complejidad temporal |
| --- | --- | --- | --- |
| Búsqueda lineal | `BusquedaPaciente`, `BusquedaDoctor` | Localización por DNI o código. | O(n), peor caso |
| Bubble Sort | `BubbleSortPacientes` | Ordenamiento por apellido. | O(n²) |
| QuickSort | `QuickSort` | Ordenamiento de citas por código mediante `Comparator`. | O(n log n) promedio; O(n²) peor caso |
| MergeSort | `MergeSortPagos` | Ordenamiento de pagos por monto. | O(n log n) |
| Recursividad | `ReporteRecursivo` | Recorrido y conteo de pacientes y citas. | O(n) |

Las complejidades indicadas corresponden al análisis teórico de los algoritmos implementados, no a mediciones de rendimiento.

## Tecnologías y recursos

| Tecnología o recurso | Versión o referencia | Responsabilidad |
| --- | --- | --- |
| Java | Compatibilidad de compilación con Java 17 | Lenguaje de programación. |
| Java Standard Library | Java SE | Consola, fechas, archivos y comparadores. |
| OpenJDK | 21, entorno verificado | Compilación y ejecución. |
| CSV | UTF-8 | Exportación de información. |

El proyecto aplica encapsulamiento, herencia, abstracción, polimorfismo, interfaces, genéricos y tipos abstractos de datos.

Las estructuras y los algoritmos principales están implementados directamente en Java, sin bibliotecas externas.

## Modelo de datos

El dominio está representado mediante clases y relaciones entre objetos.

| Entidad             | Responsabilidad                                                  |
| ------------------- | ---------------------------------------------------------------- |
| `Persona`           | Clase abstracta que reúne los atributos comunes de las personas. |
| `Paciente`          | Información personal y edad.                                     |
| `Doctor`            | Especialidad, código profesional y turno de atención.            |
| `Administrador`     | Representación del personal administrativo.                      |
| `Cita`              | Relación entre paciente y médico, fecha, hora, motivo y estado.  |
| `HistorialCita`     | Registro descriptivo de observaciones clínicas.                  |
| `Tratamiento`       | Descripción y duración de un tratamiento asociado al paciente.   |
| `Receta`            | Medicamento e indicaciones asociadas al tratamiento.             |
| `Pago`              | Información económica asociada a una cita.                       |
| `Boleta`, `Factura` | Especializaciones de la clase `Pago`.                            |

Los servicios almacenan hasta 100 pacientes, 20 citas y 50 pagos mediante arreglos de capacidad fija.

La matriz de horarios representa tres médicos y cinco días laborales.

### Exportación de datos

La aplicación genera los siguientes archivos:

| Archivo             | Contenido                                  |
| ------------------- | ------------------------------------------ |
| `out/pacientes.csv` | Información de pacientes.                  |
| `out/citas.csv`     | Citas y referencias a pacientes y médicos. |
| `out/pagos.csv`     | Pagos asociados a citas.                   |

Los archivos se generan en UTF-8 y se sobrescriben al ejecutar nuevamente la exportación. No existe un mecanismo de importación de estos datos.

## Requisitos

- JDK 17 o posterior.
- Terminal con acceso a los comandos `java` y `javac`.

No requiere gestores de dependencias, bases de datos ni conexión a Internet.

## Compilación y ejecución

Desde la raíz del proyecto, ejecutar en PowerShell:

```powershell
$fuentes = Get-ChildItem -Path src -Recurse -File -Filter *.java |
    Select-Object -ExpandProperty FullName

javac --release 17 -encoding UTF-8 -d out $fuentes

if ($LASTEXITCODE -eq 0) {
    java -cp out pe.com.utp.app.Main
}
```

La aplicación inicia con cinco pacientes, tres médicos, cinco citas y cinco pagos de ejemplo.

### Menú principal

| Opción | Operación                                                   |
| ------ | ----------------------------------------------------------- |
| 1      | Resumen de la clínica.                                      |
| 2      | Gestión de pacientes.                                       |
| 3      | Gestión de citas y horarios.                                |
| 4      | Sala de espera de pacientes.                                |
| 5      | Historial reciente y seguimiento clínico.                   |
| 6      | Búsquedas y ordenamientos.                                  |
| 7      | Árbol binario de médicos.                                   |
| 8      | Tratamientos, recetas y pagos.                              |
| 9      | Exportación CSV y reportes.                                 |
| 10     | Demostración completa de algoritmos y estructuras de datos. |
| 0      | Finalizar la sesión.                                        |

Las opciones ejecutan escenarios definidos en el código. No requieren introducir información clínica adicional.

## Validación

La aplicación fue compilada con compatibilidad para Java 17 y ejecutada mediante OpenJDK 21.

Las pruebas funcionales por consola comprobaron los siguientes escenarios:

| Comprobación                                              | Resultado |
| --------------------------------------------------------- | --------- |
| Compilación del código fuente                             | Correcto  |
| Ejecución de las diez opciones del menú                   | Correcto  |
| Búsqueda de pacientes y médicos                           | Correcto  |
| Conteo de citas mediante la matriz de horarios            | Correcto  |
| Atención mediante cola FIFO                               | Correcto  |
| Retiro de citas mediante pila LIFO                        | Correcto  |
| Recorrido y eliminación demostrativa en el árbol binario  | Correcto  |
| Ordenamiento mediante Bubble Sort, QuickSort y MergeSort  | Correcto  |
| Conteo recursivo de pacientes y citas                     | Correcto  |
| Exportación de pacientes, citas y pagos                   | Correcto  |
| Manejo de opciones no válidas y finalización de la sesión | Correcto  |

La exportación generó tres archivos CSV con cinco registros de datos cada uno.

## Limitaciones

- La aplicación ejecuta escenarios académicos precargados y no dispone de formularios de registro libre.
- Los servicios principales utilizan arreglos de capacidad fija.
- La matriz de horarios contabiliza citas, pero no constituye un sistema completo de disponibilidad médica.
- La información se administra en memoria y no se recupera desde los archivos CSV.
- No incorpora una interfaz gráfica, base de datos, autenticación ni autorización de usuarios.
- Las boletas y facturas representan entidades del modelo y no constituyen comprobantes tributarios oficiales.

## Documentación

- [Glosario técnico](GLOSARIO.md).
- [Estructuras de datos](https://github.com/chiletedevpath/aprendizaje/tree/main/04-estructuras-datos).
- [Algoritmos](https://github.com/chiletedevpath/aprendizaje/tree/main/05-algoritmos).

## Procedencia

Proyecto académico desarrollado por Adrián Pisco Soto durante el quinto ciclo de Ingeniería de Sistemas e Informática de la Universidad Tecnológica del Perú (UTP), en el curso Algoritmos y Estructuras de Datos.

Los datos utilizados son ficticios.
