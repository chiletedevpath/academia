<!-- Plantilla: CDP-G01 | Versión: 1.0.0 -->

# Glosario — Gestión Clínica con Estructuras de Datos

Referencia de los términos técnicos utilizados en el proyecto, sus definiciones y su aplicación en la implementación.

## Programación orientada a objetos

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Abstracción | Representación de las características esenciales de una entidad. | La clase abstracta `Persona` reúne características comunes de pacientes, médicos y administradores. | [1] |
| Encapsulamiento | Control del acceso al estado interno de un objeto mediante operaciones definidas. | Atributos privados y métodos de acceso de las clases del modelo. | [1] |
| Genéricos | Mecanismo que permite parametrizar tipos y métodos, favoreciendo la reutilización y la seguridad de tipos. | Interfaz `Registrable<T>` y métodos genéricos de `QuickSort`. | [1] |
| Herencia | Mecanismo que permite especializar una clase a partir de otra. | `Paciente`, `Doctor` y `Administrador` heredan de `Persona`; `Boleta` y `Factura` heredan de `Pago`. | [1] |
| Interfaz | Contrato que define operaciones que pueden implementar diferentes clases. | Interfaces `Registrable`, `Pagable`, `Reportable` y los tipos abstractos de datos. | [1] |
| Polimorfismo | Capacidad de ejecutar comportamientos diferentes mediante un tipo común. | Sobrescritura del método `mostrarDatos()` en las clases derivadas. | [1] |

## Estructuras de datos

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Árbol binario de búsqueda (ABB) | Árbol binario que mantiene una relación de orden entre las claves de sus nodos. | `ArbolDoctoresBusqueda` permite insertar, buscar, eliminar y recorrer médicos por código. | [2] |
| Arreglo | Estructura de longitud fija cuyos elementos son accesibles mediante índices. | Almacenamiento de registros en `PacienteService`, `CitaService` y `PagoService`. | [1] |
| Cola (FIFO) | Estructura que retira los elementos en el mismo orden en que ingresaron. | `ColaPacientes` representa el orden de atención en la sala de espera. | [2] |
| Lista enlazada simple | Secuencia de nodos con referencias hacia el siguiente elemento. | `ListaPacientes` y `ListaCitas` permiten almacenar, buscar y recorrer registros. | [2] |
| Matriz | Estructura bidimensional organizada en filas y columnas. | `MatrizHorarios` utiliza un arreglo `int[][]` para contabilizar citas por médico y día laboral. | [1] |
| Pila (LIFO) | Estructura que retira primero el último elemento incorporado. | `PilaHistorialCitas` administra las citas recientes mediante operaciones de apilamiento y desapilamiento. | [2] |
| Tipo abstracto de datos (TAD) | Especificación de datos y operaciones independiente de su implementación. | Interfaces que definen las operaciones de listas, colas, pilas y árboles. | [2] |

## Algoritmos y complejidad computacional

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| Bubble Sort | Ordenamiento mediante comparaciones e intercambios de elementos adyacentes. | `BubbleSortPacientes` ordena pacientes por apellido. | [2], [3] |
| Búsqueda lineal | Búsqueda que examina secuencialmente los elementos de una colección. | `BusquedaPaciente` y `BusquedaDoctor` localizan registros por DNI o código. | [2] |
| Comparador | Mecanismo que establece un criterio de ordenamiento entre objetos. | `QuickSort` utiliza la interfaz `Comparator<T>` para ordenar citas por código. | [4] |
| Complejidad espacial | Crecimiento de la memoria requerida respecto del tamaño de entrada. | Análisis de los arreglos auxiliares de MergeSort y las llamadas recursivas. | [2], [3] |
| Complejidad temporal | Crecimiento del costo computacional respecto del tamaño de entrada. | Análisis de búsquedas, ordenamientos y recorridos. | [2], [3] |
| Divide y vencerás | Estrategia que resuelve un problema mediante subproblemas menores. | Implementaciones de QuickSort y MergeSort. | [2] |
| Estabilidad | Propiedad de conservar el orden relativo de elementos con claves equivalentes. | Implementaciones de `BubbleSortPacientes` y `MergeSortPagos`. | [2], [3] |
| MergeSort | Ordenamiento basado en la división y fusión de segmentos ordenados. | `MergeSortPagos` organiza los pagos de menor a mayor monto. | [2], [3] |
| Notación Big O | Cota superior asintótica del crecimiento de una función. | Representación de la complejidad de los algoritmos y estructuras de datos. | [2], [3] |
| QuickSort | Ordenamiento basado en la partición de elementos respecto de un pivote. | `QuickSort` ordena citas utilizando el último elemento del segmento como pivote. | [2], [3] |
| Recursividad | Técnica que resuelve problemas mediante llamadas a la misma función o método sobre instancias menores. | `ReporteRecursivo`, `QuickSort`, `MergeSortPagos` y `ArbolDoctoresBusqueda`. | [2] |

### Complejidad de las implementaciones

| Algoritmo u operación | Complejidad temporal | Espacio auxiliar |
| --- | --- | --- |
| Búsqueda lineal | O(n), peor caso | O(1) |
| Bubble Sort | Θ(n²) | O(1) |
| QuickSort | O(n log n), promedio; O(n²), peor caso | O(log n), promedio; O(n), peor caso |
| MergeSort | O(n log n) | O(n) |
| Inserción y retiro en cola | O(1) | O(1) |
| Inserción y retiro en pila | O(1) | O(1) |
| Búsqueda en lista enlazada | O(n), peor caso | O(1) |
| Inserción, búsqueda y eliminación en ABB | O(h) | O(h) |
| Recorrido completo de un ABB | O(n) | O(h) |
| Conteo recursivo de elementos | O(n) | O(n) |

Donde `n` representa la cantidad de elementos y `h` la altura del árbol.

Las complejidades corresponden al análisis teórico de las implementaciones, considerando constante el costo de las operaciones elementales [2], [3].

La implementación de Bubble Sort no incorpora terminación anticipada. El rendimiento promedio de QuickSort presupone una distribución aleatoria de claves distintas. El árbol binario de búsqueda no dispone de balanceo automático, por lo que su altura puede crecer linealmente.

## Almacenamiento y exportación de datos

| Término | Definición | Aplicación en el proyecto | Fuente |
| --- | --- | --- | --- |
| CSV (Comma-Separated Values) | Formato textual que representa registros tabulares mediante campos separados por comas. | `ArchivoPaciente`, `ArchivoCita` y `ArchivoPago` permiten exportar los registros de cada entidad. | [5] |

## Referencias

1. Oracle. (s. f.). _The Java Tutorials: Learning the Java Language_. https://docs.oracle.com/javase/tutorial/java/
2. National Institute of Standards and Technology (NIST). (s. f.). _Dictionary of Algorithms and Data Structures_. https://xlinux.nist.gov/dads/
3. Sedgewick, R., y Wayne, K. (s. f.). _Algorithms and Data Structures Cheatsheet_. Princeton University. https://algs4.cs.princeton.edu/cheatsheet/
4. Oracle. (s. f.). _Interface Comparator<T>_. Java SE 17 API Specification. https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Comparator.html
5. Shafranovich, Y. (2005). _Common Format and MIME Type for Comma-Separated Values (CSV) Files_ (RFC 4180). RFC Editor. https://www.rfc-editor.org/rfc/rfc4180.html

## Documentación

- [Gestión Clínica con Estructuras de Datos](README.md).
