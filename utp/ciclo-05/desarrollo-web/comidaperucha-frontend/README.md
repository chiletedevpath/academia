# ComidaPerucha - Frontend académico

Proyecto frontend desarrollado para el curso **Desarrollo Web**. La aplicación simula una experiencia web para consultar carta, promociones, locales, contacto y solicitudes de pedido.

> Aviso: este sitio tiene fines académicos. No es un canal oficial de Comida Perucha, no procesa pagos y no registra compras reales.

## Contexto académico

| Dato        | Detalle                     |
| ----------- | --------------------------- |
| Institución | UTP                         |
| Ciclo       | 05                          |
| Curso       | Desarrollo Web              |
| Tipo        | Proyecto académico frontend |
| Integración | API académica ComidaPerucha |

## Objetivo

Aplicar HTML, CSS y JavaScript en una experiencia web multipágina, consumir una API REST y preparar una publicación demostrativa segura y adaptable.

## Tecnologías

- HTML5 semántico
- CSS3 modular
- JavaScript puro
- React 18.3.1 por CDN para secciones interactivas
- PWA básica con `site.webmanifest` y `sw.js`
- Netlify para despliegue
- API pública en Render consumida mediante proxy de Netlify

## Estructura principal

```text
.
|-- assets/              # Imágenes, banners e iconos
|-- components/          # Navbar, hero y footer reutilizables
|-- css/                 # Estilos por página y componentes
|-- js/                  # Lógica de API, carta, pedido, contacto, locales y PWA
|-- scripts/             # Build de producción
|-- carta.html           # Carta dinámica
|-- pedido.html          # Solicitud simulada de pedido
|-- promociones.html     # Promociones dinámicas
|-- locales.html         # Locales
|-- contacto.html        # Formulario de contacto simulado
|-- netlify.toml         # Hosting, proxy, headers y build
|-- site.webmanifest     # Manifest PWA
`-- sw.js                # Service worker
```

## Instalación local

1. Clonar el repositorio.
2. Instalar dependencias de build:

```bash
npm install
```

3. Abrir `index.html` en el navegador, o levantar un servidor estático local:

```bash
npx serve .
```

## Build de producción

El código fuente queda legible en la raíz del proyecto. Para producción se genera una carpeta `dist/` con HTML, CSS y JavaScript minificados:

```bash
npm run build
```

Netlify ejecuta ese comando automáticamente y publica `dist/`.

## API pública

El frontend consume la API mediante una ruta relativa:

```js
baseUrl: "/api";
```

En producción, Netlify redirige esa ruta hacia Render:

```toml
[[redirects]]
  from = "/api/*"
  to = "https://utp-comidaperucha-bd-backend.onrender.com/api/:splat"
  status = 200
  force = true
```

Esto evita problemas de CORS en el navegador y mantiene el dominio público como punto único de consumo.

Endpoints usados según la página:

- `/api/productos`
- `/api/categorias`
- `/api/promociones`
- `/api/locales`

No se consulta toda la API en todas las páginas; cada sección solicita solo lo que necesita.

## Funcionamiento

### Carta

`js/productos.js` carga productos y categorías desde la API pública. Incluye:

- búsqueda por nombre, descripción o categoría
- filtros por categoría
- paginación
- skeleton loader
- reintento si la API demora
- cache local temporal
- solicitud compartida con `localStorage`

### Pedido

`pedido.html` y `js/pedido.js` permiten armar una solicitud simulada con varios productos.

Incluye:

- resumen con cantidades
- cálculo de total e IGV incluido
- modalidad recojo o delivery
- validación frontend de celular, correo y campos requeridos
- confirmación simulada

No envía ni almacena pedidos en backend.

### Promociones

`js/promociones.js` consume promociones desde la API pública. Si la conexión demora, muestra estados visuales de carga, caché temporal o datos de respaldo académico.

### Locales

`js/locales.js` combina datos demostrativos con información actualizada desde la API. La renderización se realiza con creación segura de nodos DOM y `textContent`, evitando insertar datos externos mediante `innerHTML`.

### Contacto

`js/contacto.js` valida el formulario en frontend. No envía mensajes reales ni almacena información en backend.

## Cache y PWA

El service worker cachea archivos estáticos principales para mejorar carga y experiencia offline básica. Las rutas `/api/*` se manejan con estrategia `networkFirst` para priorizar datos actualizados.

La caché de datos de API en `localStorage` tiene vencimiento de 30 minutos.

## Seguridad aplicada

- Proxy Netlify para evitar CORS directo en navegador.
- Headers de seguridad en `netlify.toml`.
- `Content-Security-Policy`.
- `X-Content-Type-Options: nosniff`.
- `Referrer-Policy: strict-origin-when-cross-origin`.
- React y ReactDOM con versión exacta.
- Renderizado seguro de datos externos en locales.
- No se exponen claves privadas.

## Despliegue

El sitio está desplegado en Netlify:

```text
https://comidaperucha.chiletedevpath.com
```

Cada cambio en la rama `main` se publica automáticamente.

## Validación académica

El proyecto incluye un proceso de build con `npm run build`, configuración de despliegue para Netlify, consumo de API mediante proxy y estados de respaldo para las secciones dinámicas. La disponibilidad del despliegue y de la API externa debe comprobarse por separado cuando se presente la demostración.

## Estado actual

| Punto                           | Estado                       |
| ------------------------------- | ---------------------------- |
| Navegación multipágina          | Implementada                 |
| Carta, promociones y locales    | Integrados con API académica |
| Pedido y contacto               | Simulados en frontend        |
| Build de producción             | Configurado                  |
| PWA y caché básica              | Implementadas                |
| Pagos y persistencia de pedidos | Fuera de alcance             |

## Limitaciones académicas

- No hay procesamiento real de pagos.
- No hay registro real de pedidos o mensajes.
- La validación de formularios es frontend.
- La marca, locales, contactos y operación son ficticios; no representan una empresa real.

## Mejoras futuras

- Incorporar pruebas automatizadas del build y de los flujos principales.
- Documentar evidencias visuales de escritorio y móvil.
- Añadir una verificación reproducible de disponibilidad para la demo pública.

## Relación con Chilete DevPath

Este proyecto se conserva en `academia` como evidencia de Desarrollo Web. Su despliegue es demostrativo y no representa un producto comercial de Chilete DevPath.

La progresión didáctica relacionada se encuentra en [Desarrollo web](https://github.com/chiletedevpath/aprendizaje/tree/main/07-desarrollo-web).
