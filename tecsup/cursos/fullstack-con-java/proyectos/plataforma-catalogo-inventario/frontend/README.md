# Frontend — Plataforma de Catálogo e Inventario

Aplicación web desarrollada con React para administrar productos, controlar existencias y gestionar pedidos mediante la integración con dos microservicios REST. Incorpora una interfaz adaptable, formularios controlados y validaciones de datos.

## Funcionalidades

### Gestión de productos

- Registro, consulta, edición y eliminación de productos.
- Búsqueda por nombre o descripción.
- Visualización del resumen de productos y existencias.
- Validación de nombre, descripción, precio y stock.
- Confirmación de eliminaciones y cancelación de ediciones.

### Gestión de pedidos

- Registro de pedidos asociados a productos activos con stock disponible.
- Búsqueda por cliente, producto o estado.
- Seguimiento mediante transiciones de estado controladas.
- Confirmación, preparación, entrega y cancelación de pedidos.
- Actualización del inventario después de las operaciones de reserva y reposición de existencias.

### Interfaz de usuario

- Diseño adaptable a diferentes tamaños de pantalla.
- Estados de carga, error, éxito y resultados vacíos.
- Mensajes de validación y confirmación de operaciones.
- Reintento de carga ante problemas de conexión con las API.

## Tecnologías y recursos

- React 19.2.6.
- JavaScript.
- HTML5 y CSS3.
- Vite 8.0.13.
- npm.
- ESLint.
- API REST.

## Requisitos

- Node.js 22.13 o una versión posterior compatible de la rama 22.
- npm.
- Microservicios de productos y pedidos en ejecución.
- Puerto 5173 disponible.

Para el inicio conjunto del frontend y los microservicios se requiere Windows y JDK 17.

## Configuración

Durante el desarrollo, Vite redirige las solicitudes hacia los microservicios correspondientes:

| Ruta             | Servicio                |
| ---------------- | ----------------------- |
| `/api/productos` | `http://localhost:8080` |
| `/api/pedidos`   | `http://localhost:8081` |

La configuración predeterminada no requiere variables de entorno adicionales.

Para personalizar la URL base de las API, crear el archivo `.env.local` a partir de `.env.example`:

```env
VITE_API_BASE_URL=/api
```

## Instalación y ejecución

Desde el directorio `frontend/`, instalar las dependencias:

```powershell
npm ci
```

### Ejecución independiente

```powershell
npm run dev
```

Los microservicios deben iniciarse previamente para utilizar todas las funcionalidades de la aplicación.

### Ejecución integrada

```powershell
npm run dev:full
```

Este comando inicia el frontend y ambos microservicios en Windows. La configuración predeterminada utiliza H2 como motor de persistencia, por lo que no requiere instalar PostgreSQL.

La aplicación está disponible en [http://localhost:5173](http://localhost:5173).

Para detener los procesos, utilizar `Ctrl+C`.

## Scripts disponibles

| Comando            | Descripción                                 |
| ------------------ | ------------------------------------------- |
| `npm run dev`      | Iniciar el servidor de desarrollo.          |
| `npm run dev:full` | Iniciar el frontend y ambos microservicios. |
| `npm run build`    | Generar la compilación para distribución.   |
| `npm run lint`     | Comprobar el código mediante ESLint.        |
| `npm run preview`  | Previsualizar la aplicación compilada.      |

## Integración

La comunicación con las API REST se organiza mediante dos módulos de servicio:

| Archivo | Responsabilidad |
| --- | --- |
| `src/services/productService.js` | Operaciones de consulta, registro, actualización y eliminación de productos. |
| `src/services/orderService.js` | Operaciones de consulta, registro, actualización de estado y eliminación de pedidos. |

La interfaz utiliza estos servicios para gestionar el catálogo y los pedidos, respetando las validaciones y reglas de negocio del backend.

Los contratos REST se encuentran en la documentación de cada microservicio.

## Validación

La aplicación fue validada mediante pruebas de integración con ambos microservicios, comprobando las operaciones de productos y pedidos, las validaciones de formularios, la búsqueda de registros y la actualización de existencias.

| Comprobación                        | Resultado |
| ----------------------------------- | --------- |
| Análisis estático con ESLint        | Correcto  |
| Compilación con Vite                | Correcto  |
| Integración con `ms-productos`      | Correcta  |
| Integración con `ms-pedidos`        | Correcta  |
| Reserva y reposición de existencias | Correctas |

Para reproducir las comprobaciones de código y compilación:

```powershell
npm run lint
npm run build
```

## Documentación

- [Backend](../backend/README.md).
- [API de productos](../backend/ms-productos/README.md).
- [API de pedidos](../backend/ms-pedidos/README.md).
- [Documentación principal](../README.md).
