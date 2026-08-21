# Plataforma de Catálogo e Inventario

Proyecto académico fullstack desarrollado en el curso **Fullstack con Java** de Tecsup. Integra una interfaz React con una API Spring Boot para administrar productos, precios y existencias mediante operaciones CRUD.

## Clasificación

Este repositorio se considera un **proyecto académico integrado**, no dos proyectos independientes:

- `frontend/` integra la gestión del catálogo y el seguimiento de pedidos.
- `backend/ms-productos/` implementa la persistencia y las reglas del CRUD utilizado por la interfaz.
- `backend/ms-pedidos/` consulta el catálogo para validar, valorar y controlar los pedidos visibles en la aplicación.

Los flujos de productos y pedidos están conectados de extremo a extremo: la interfaz consume ambos microservicios y las confirmaciones o cancelaciones actualizan el stock del catálogo.

## Estructura

```text
plataforma-catalogo-inventario/
├── frontend/                Interfaz React y Vite
└── backend/
    ├── ms-productos/        API consumida por la interfaz
    └── ms-pedidos/          API de pedidos y seguimiento
```

## Funcionalidades terminadas

- Listado, registro, edición y eliminación de productos.
- Búsqueda por nombre o descripción.
- Validaciones en frontend y backend.
- Resumen de productos y existencias.
- Estados de carga, error, vacío y confirmación.
- Persistencia H2 lista para desarrollo local.
- Compatibilidad opcional con PostgreSQL.
- Manejo centralizado de errores y respuestas HTTP.
- Comunicación entre pedidos y productos para validar existencia, estado, stock y precio.
- Reserva de stock al confirmar y reposición al cancelar un pedido.
- Transiciones controladas del ciclo de vida del pedido.
- Pantalla de pedidos con registro, búsqueda, cambio de estado y eliminación controlada.
- Actualización del inventario visible después de confirmar o cancelar pedidos.
- Inicio conjunto del frontend y ambos microservicios.

## Ejecución rápida

```powershell
cd frontend
npm install
npm run dev:full
```

Después abre `http://localhost:5173`.

El comando inicia el frontend, `ms-productos` y `ms-pedidos`. La primera ejecución puede tardar mientras Maven descarga dependencias.

## Validación

Frontend:

```powershell
cd frontend
npm run lint
npm run build
```

Backend:

```powershell
cd backend\ms-productos
.\mvnw.cmd test

cd ..\ms-pedidos
.\mvnw.cmd test
```

## Mejoras futuras

- Incorporar pruebas automatizadas de componentes y del flujo completo en navegador.
- Añadir autenticación y autorización si el proyecto evoluciona fuera del alcance académico.
