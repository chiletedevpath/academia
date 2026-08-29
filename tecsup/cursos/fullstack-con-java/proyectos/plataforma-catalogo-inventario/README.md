# Plataforma de Catálogo e Inventario

Proyecto académico fullstack desarrollado en el curso **Fullstack con Java** de Tecsup. Integra una interfaz React con una API Spring Boot para administrar productos, precios y existencias mediante operaciones CRUD.

## Contexto académico

| Dato | Detalle |
|---|---|
| Institución | Tecsup |
| Curso | Fullstack con Java |
| Tipo | Proyecto académico integrado |
| Enfoque | React, APIs REST, microservicios y persistencia |

## Objetivo

Integrar un frontend React con dos microservicios Spring Boot y aplicar reglas de negocio entre catálogo, pedidos y existencias en un entorno reproducible de aprendizaje.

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

## Arquitectura

- React consume rutas relativas bajo `/api`.
- Vite dirige productos a `ms-productos` y pedidos a `ms-pedidos` durante el desarrollo.
- `ms-pedidos` consulta a `ms-productos` para obtener nombre, precio, estado y stock oficiales.
- H2 permite la ejecución local y PostgreSQL queda disponible como configuración opcional.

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

Estado verificado durante la integración:

- `npm run lint` y `npm run build`: correctos.
- `ms-productos`: 4 pruebas aprobadas.
- `ms-pedidos`: 8 pruebas aprobadas.
- Flujo crear, confirmar y cancelar pedido: validado con reserva y reposición de stock.

## Estado actual

El proyecto se considera funcional dentro de su alcance académico: productos y pedidos están conectados desde la interfaz y ambos microservicios conservan reglas y pruebas propias.

## Fuera de alcance

- Autenticación, autorización y administración de usuarios.
- Procesamiento de pagos o uso comercial real.
- Despliegue productivo con observabilidad y tolerancia distribuida a fallos.
- Garantías transaccionales entre servicios equivalentes a una plataforma empresarial.

Por no incluir autenticación ni autorización, los endpoints que crean, modifican o eliminan productos y pedidos deben usarse únicamente en el entorno académico local; no corresponde publicar estos microservicios como una API abierta.

## Mejoras futuras

- Incorporar pruebas automatizadas de componentes y del flujo completo en navegador.
- Añadir autenticación y autorización si el proyecto evoluciona fuera del alcance académico.

## Relación con Chilete DevPath

Este proyecto se conserva en `academia` como evidencia integrada del curso Fullstack con Java. No representa una plataforma comercial ni un sistema empresarial en producción.

La progresión didáctica relacionada se encuentra en [Backend](https://github.com/chiletedevpath/aprendizaje/tree/main/09-backend), con énfasis en API REST, persistencia, pruebas e integración entre servicios.
