const CACHE_PREFIX = "comidaperucha-cache-";
const CACHE_NAME = `${CACHE_PREFIX}v25`;
const API_ORIGIN = "https://utp-comidaperucha-bd-backend.onrender.com";
const REACT_SCRIPTS = [
  "https://unpkg.com/react@18.3.1/umd/react.production.min.js",
  "https://unpkg.com/react-dom@18.3.1/umd/react-dom.production.min.js"
];

const APP_SHELL = [
  "./",
  "./index.html",
  "./carta.html",
  "./pedido.html",
  "./promociones.html",
  "./locales.html",
  "./nosotros.html",
  "./contacto.html",
  "./offline.html",
  "./site.webmanifest",
  "./components/navbar.html",
  "./components/hero.html",
  "./components/footer.html",
  "./css/variables.css",
  "./css/layout.css",
  "./css/navbar.css",
  "./css/footer.css",
  "./css/hero.css",
  "./css/cards.css",
  "./css/animations.css",
  "./css/index.css",
  "./css/carta.css",
  "./css/pedido.css",
  "./css/promociones.css",
  "./css/locales.css",
  "./css/nosotros.css",
  "./css/contacto.css",
  "./css/offline.css",
  "./js/api-config.js",
  "./js/api-client.js",
  "./js/main.js",
  "./js/menu.js",
  "./js/productos.js",
  "./js/pedido.js",
  "./js/promociones.js",
  "./js/locales.js",
  "./js/nosotros.js",
  "./js/contacto.js",
  "./js/solicitud-store.js",
  "./js/animaciones.js",
  "./assets/images/sanguche.webp",
  "./assets/images/bebida.webp",
  "./assets/images/acompanamiento.webp",
  "./assets/images/combo.webp",
  "./assets/images/hamburguesa-criolla.webp",
  "./assets/images/papas-fritas.webp",
  ...REACT_SCRIPTS
];

self.addEventListener("install", (event) => {
  event.waitUntil(
    caches
      .open(CACHE_NAME)
      .then((cache) => Promise.all(APP_SHELL.map((url) => cache.add(url).catch(() => null))))
      .then(() => self.skipWaiting())
  );
});

self.addEventListener("activate", (event) => {
  event.waitUntil(
    caches
      .keys()
      .then((keys) =>
        Promise.all(keys
          .filter((key) => key.startsWith(CACHE_PREFIX) && key !== CACHE_NAME)
          .map((key) => caches.delete(key)))
      )
      .then(() => self.clients.claim())
  );
});

self.addEventListener("fetch", (event) => {
  if (event.request.method !== "GET") {
    return;
  }

  const url = new URL(event.request.url);

  if ((url.origin === API_ORIGIN || url.origin === self.location.origin) && url.pathname.startsWith("/api/")) {
    // El cliente API gestiona la caché y el origen de los datos.
    return;
  }

  if (event.request.mode === "navigate") {
    event.respondWith(navigationFirst(event.request));
    return;
  }

  if (url.origin === self.location.origin || REACT_SCRIPTS.includes(url.href)) {
    event.respondWith(cacheFirst(event.request));
  }
});

function putInCache(request, response) {
  if (!response || response.status !== 200) {
    return response;
  }

  const responseCopy = response.clone();
  caches.open(CACHE_NAME).then((cache) => cache.put(request, responseCopy));
  return response;
}

function cacheFirst(request) {
  return caches.open(CACHE_NAME)
    .then((cache) => cache.match(request))
    .then((cachedResponse) => cachedResponse || fetch(request).then((response) => putInCache(request, response)))
    .catch(() => Response.error());
}

function navigationFirst(request) {
  return fetch(request)
    .then((response) => putInCache(request, response))
    .catch(() => caches.match(request).then((cachedResponse) => cachedResponse || caches.match("./offline.html")));
}
