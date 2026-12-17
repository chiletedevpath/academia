<!-- Plantilla: CDP-R03 | Versión: 1.2.0 -->

# ComidaPerucha Frontend

Sitio web académico orientado a la consulta de productos gastronómicos, promociones y locales, con simulación de pedidos para recojo o delivery. Integra servicios REST de ComidaPerucha Backend y mecanismos de almacenamiento local y navegación sin conexión.

Forma parte de la colección de proyectos UTP de Chilete DevPath.

## Funcionalidades

- Consulta de productos con búsqueda, filtros por categoría y paginación.
- Visualización de promociones y locales.
- Selección de productos y promociones.
- Gestión de cantidades y cálculo del importe total y del IGV incluido.
- Simulación de pedidos para recojo o delivery.
- Validación de formularios de pedido y contacto.
- Persistencia local de los productos seleccionados.
- Recuperación de datos almacenados ante problemas de conexión.
- Navegación sin conexión mediante Service Worker.

## Arquitectura del sistema

El frontend utiliza una arquitectura multipágina basada en HTML, CSS y JavaScript. Las páginas comparten componentes de navegación y contenido, mientras que React administra determinadas interfaces interactivas.

La comunicación con ComidaPerucha Backend se realiza mediante solicitudes HTTP. Netlify proporciona el alojamiento estático y el proxy hacia la API configurada en Render.

```mermaid
flowchart LR
    WEB[Frontend]
    STORE[Almacenamiento local]
    SW[Service Worker]
    PROXY[Proxy Netlify]
    API[API REST - Spring Boot]
    DB[(PostgreSQL)]

    WEB --> STORE
    WEB --> SW
    WEB --> PROXY
    PROXY --> API
    API --> DB
```

## Estructura del proyecto

```text
comidaperucha-frontend/
├── assets/
│   └── images/
├── components/
├── css/
├── js/
├── scripts/
│   └── build.mjs
├── index.html
├── carta.html
├── promociones.html
├── locales.html
├── pedido.html
├── nosotros.html
├── contacto.html
├── offline.html
├── site.webmanifest
├── sw.js
├── netlify.toml
├── package.json
├── package-lock.json
├── .gitignore
└── README.md
```

| Componente         | Responsabilidad                                                    |
| ------------------ | ------------------------------------------------------------------ |
| `assets/`          | Recursos gráficos del sitio.                                       |
| `components/`      | Componentes HTML compartidos.                                      |
| `css/`             | Estilos, diseño adaptable y animaciones.                           |
| `js/`              | Lógica de interfaz, validaciones, almacenamiento y consumo de API. |
| `scripts/`         | Construcción y minificación de recursos.                           |
| `site.webmanifest` | Configuración de la aplicación web.                                |
| `sw.js`            | Gestión de caché y navegación sin conexión.                        |
| `netlify.toml`     | Configuración de publicación, proxy y encabezados HTTP.            |

## Tecnologías y recursos

| Tecnología | Versión o referencia | Responsabilidad |
| --- | --- | --- |
| HTML | HTML5 | Estructura de las páginas. |
| CSS | CSS3 | Presentación y diseño adaptable. |
| JavaScript | ECMAScript moderno | Comportamiento e integración. |
| React | 18.3.1 | Componentes interactivos. |
| ReactDOM | 18.3.1 | Renderizado de componentes. |
| Node.js | 22.16.0, entorno verificado | Ejecución del proceso de construcción. |
| npm | 10.9.2, entorno verificado | Gestión de dependencias. |
| CleanCSS | 5.3.3 | Minificación de CSS. |
| html-minifier-terser | 7.2.0 | Minificación de HTML. |
| Terser | 5.51.4 | Minificación de JavaScript. |
| Web Storage API | API del navegador | Almacenamiento local y de sesión. |
| Service Worker y Cache API | API del navegador | Gestión de recursos sin conexión. |

React y ReactDOM se cargan mediante CDN. Las dependencias de npm se utilizan para el proceso de construcción.

## Requisitos

- Node.js y npm.
- Navegador web moderno.
- Servidor HTTP local.
- Conexión a Internet para la descarga inicial de dependencias y recursos externos.
- API REST disponible para consultar datos actualizados del backend.

## Instalación y ejecución

Desde la raíz del proyecto:

```bash
npm ci
npx serve .
```

Abrir la dirección HTTP indicada por el servidor.

No utilizar el protocolo `file://`, debido a que los componentes compartidos se cargan mediante solicitudes HTTP.

### Construcción

```bash
npm run build
```

El proceso genera la carpeta `dist/` con los recursos HTML, CSS y JavaScript minificados.

Para comprobar la versión generada:

```bash
npx serve dist
```

## API e integraciones

La dirección base se configura en `js/api-config.js`:

```javascript
window.COMIDAPERUCHA_API_CONFIG = {
  baseUrl: "/api"
};
```

| Método | Endpoint              | Finalidad                         |
| ------ | --------------------- | --------------------------------- |
| GET    | `/api/productos`      | Consulta del catálogo.            |
| GET    | `/api/productos/{id}` | Consulta individual de productos. |
| GET    | `/api/categorias`     | Consulta de categorías.           |
| GET    | `/api/promociones`    | Consulta de promociones.          |

Los locales se definen en `js/locales.js` y no se consultan desde la API.

Durante la ejecución local, las rutas `/api/*` requieren un proxy compatible o una dirección alternativa hacia el backend. El servidor estático por sí solo no configura esta integración.

## Almacenamiento y funcionamiento sin conexión

La selección de productos y promociones se conserva mediante `localStorage`.

El cliente de la API incorpora tiempos de espera, reintentos, datos de respaldo y una caché local con vigencia de 30 minutos.

El Service Worker utiliza una estrategia de prioridad de red para la navegación y de prioridad de caché para los recursos estáticos. Las consultas a la API y su caché local se gestionan mediante `api-client.js`.

## Seguridad

- Validación de formularios en el navegador.
- Renderizado de información dinámica mediante React y operaciones del DOM.
- Configuración de Content Security Policy (CSP).
- Encabezados HTTP de protección contra interpretación incorrecta de contenido y uso de marcos externos.
- Comunicación con el backend mediante HTTPS en la configuración de publicación.

Las validaciones del cliente no sustituyen los controles de seguridad del servidor.

## Despliegue

El archivo `netlify.toml` establece la configuración de publicación:

| Parámetro                 | Configuración   |
| ------------------------- | --------------- |
| Comando de construcción   | `npm run build` |
| Directorio de publicación | `dist/`         |
| Plataforma frontend       | Netlify         |
| Plataforma backend        | Render          |
| Proxy                     | `/api/*`        |

El proxy permite dirigir las solicitudes al backend sin incorporar su configuración de base de datos en el navegador.

## Validación

| Comprobación                                      | Resultado |
| ------------------------------------------------- | --------- |
| Construcción mediante npm                         | Correcto  |
| Navegación por las ocho páginas en Microsoft Edge | Correcto  |
| Visualización a 1366 y 390 píxeles                | Correcto  |
| Búsqueda y filtrado de productos                  | Correcto  |
| Simulación de pedido de dos unidades por S/ 37,80 | Correcto  |
| Validación de formularios incompletos             | Correcto  |
| Recuperación de datos ante HTTP 503               | Correcto  |
| Consulta de la carta almacenada sin conexión      | Correcto  |
| Actualización de datos al recuperar la conexión   | Correcto  |

Las pruebas de integración se realizaron mediante una API local controlada.

## Limitaciones

- Los pedidos y formularios de contacto son simulaciones que no transmiten información al servidor.
- No se procesan pagos ni transacciones comerciales reales.
- Los locales, contactos y escenarios son ficticios.
- Las imágenes tienen carácter ilustrativo.
- El funcionamiento sin conexión depende de los recursos previamente almacenados.
- La integración con el backend remoto requiere validación funcional.

## Documentación

- [Ruta de aprendizaje de desarrollo web](https://github.com/chiletedevpath/aprendizaje/tree/main/07-desarrollo-web).

## Procedencia

Proyecto académico desarrollado durante el quinto ciclo de Ingeniería de Sistemas e Informática de la Universidad Tecnológica del Perú (UTP), en el curso Desarrollo Web.

Los datos utilizados son ficticios.
