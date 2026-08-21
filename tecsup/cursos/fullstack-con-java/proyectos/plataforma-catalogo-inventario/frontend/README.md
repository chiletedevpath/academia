# Frontend de la Plataforma de Catálogo e Inventario

Aplicación frontend académica para administrar productos y pedidos mediante dos API REST. La interfaz prioriza claridad, validación de datos, respuesta adaptable y estados comprensibles para cada operación.

## Contexto académico

| Dato | Detalle |
|---|---|
| Institución | Tecsup |
| Curso | Fullstack con Java |
| Enfoque | Componente frontend del proyecto fullstack |
| Tipo | Proyecto académico integrado |
| Stack | React, Vite y JavaScript |

## Objetivo

Practicar consumo coordinado de API REST desde React, manejo de estado, formularios controlados, operaciones CRUD y reglas de negocio entre microservicios.

## Funcionalidades

- Listar productos desde una API.
- Registrar productos con formulario.
- Editar productos existentes.
- Eliminar productos con confirmación.
- Buscar productos por nombre o descripción.
- Mostrar un resumen de productos y unidades disponibles.
- Validar nombre, descripción, precio y stock antes del envío.
- Mostrar estados de carga, error, éxito y catálogo vacío.
- Reintentar la carga cuando la API no está disponible.
- Cancelar una edición sin modificar el registro.
- Centralizar llamadas HTTP en `productService.js`.
- Registrar pedidos a partir de productos activos con stock.
- Buscar pedidos por cliente, producto o estado.
- Confirmar, preparar, entregar o cancelar según las transiciones permitidas.
- Reflejar la reserva y reposición de stock después de cada cambio.

## Conexión con la API

En desarrollo no es necesario crear un archivo de entorno: Vite redirige `/api/productos` hacia `http://localhost:8080` y `/api/pedidos` hacia `http://localhost:8081`. Para usar otra puerta de entrada común, crea `.env.local` a partir de `.env.example`:

```env
VITE_API_BASE_URL=/api
```

## Instalación y ejecución

```powershell
npm install
npm run dev
```

Para iniciar el frontend y ambos microservicios con un solo comando:

```powershell
npm run dev:full
```

Las APIs utilizan bases H2 locales de manera predeterminada, por lo que este comando no requiere configurar PostgreSQL. Presiona `Ctrl + C` para detener los procesos.

La aplicación se sirve normalmente en `http://localhost:5173`. Ambos microservicios deben estar activos para utilizar todos los módulos.

## Scripts disponibles

```powershell
npm run build
npm run lint
npm run preview
npm run dev:full
```

## Contrato utilizado

Cada producto trabaja con la siguiente estructura:

```json
{
  "nombre": "Teclado mecánico",
  "descripcion": "Teclado compacto con conexión USB",
  "precio": 159.9,
  "stock": 12,
  "estado": true
}
```

También se consumen `GET /pedidos`, `POST /pedidos`, `PATCH /pedidos/{id}/estado` y `DELETE /pedidos/{id}`, tomando como base `VITE_API_BASE_URL`.

## Estado verificado

- Integración con `backend/ms-productos`: funcional.
- Integración con `backend/ms-pedidos`: funcional.
- Persistencia local H2: funcional.
- `npm run lint`: correcto.
- `npm run build`: correcto.
- Diseño adaptable, módulos de productos y pedidos, búsqueda, validaciones y mensajes de operación: implementados.

## Mejoras futuras

- Incorporar filtro por estado.
- Incorporar pruebas automatizadas de componentes y del flujo completo en navegador.
