/* =========================
   LOCALES
========================= */

const LOCALES_DEMO = [
  {
    clave: "aula-demo-central",
    nombre: "Aula Demo Central",
    distrito: "Entorno académico",
    direccion: "Punto de atención simulado 01",
    telefono: "Canal demo 101",
    imagen: "assets/images/local-central.webp"
  },
  {
    clave: "nodo-cocina-norte",
    nombre: "Nodo Cocina Norte",
    distrito: "Zona demostrativa norte",
    direccion: "Punto de atención simulado 02",
    telefono: "Canal demo 102",
    imagen: "assets/images/local-norte.webp"
  },
  {
    clave: "nodo-cocina-sur",
    nombre: "Nodo Cocina Sur",
    distrito: "Zona demostrativa sur",
    direccion: "Punto de atención simulado 03",
    telefono: "Canal demo 103",
    imagen: "assets/images/local-sur.webp"
  },
  {
    clave: "nodo-cocina-este",
    nombre: "Nodo Cocina Este",
    distrito: "Zona demostrativa este",
    direccion: "Punto de atención simulado 04",
    telefono: "Canal demo 104",
    imagen: "assets/images/local-este.webp"
  }
];

function clonarLocalesDemo() {
  return LOCALES_DEMO.map((local) => ({ ...local }));
}

async function cargarLocales() {
  return clonarLocalesDemo();
}

function crearMetaItem(etiqueta, valor) {
  const item = document.createElement("p");
  item.className = "card__meta-item";

  const strong = document.createElement("strong");
  strong.textContent = `${etiqueta}:`;

  item.append(strong, ` ${valor}`);
  return item;
}

function crearCardLocal(local) {
  const card = document.createElement("article");
  card.className = "card";

  const media = document.createElement("div");
  media.className = "card__media";

  const imagen = document.createElement("img");
  imagen.className = "card__image";
  imagen.src = local.imagen;
  imagen.alt = `Vista referencial de ${local.nombre}`;
  imagen.loading = "lazy";
  imagen.decoding = "async";
  media.appendChild(imagen);

  const body = document.createElement("div");
  body.className = "card__body";

  const eyebrow = document.createElement("span");
  eyebrow.className = "card__eyebrow";
  eyebrow.textContent = "LOCAL DEMO";

  const titulo = document.createElement("h2");
  titulo.className = "card__title";
  titulo.textContent = local.nombre;

  const acciones = document.createElement("div");
  acciones.className = "card__actions";

  const enlace = document.createElement("a");
  enlace.className = "card__action";
  enlace.href = "contacto.html";
  enlace.textContent = "Coordinar atención";

  acciones.appendChild(enlace);
  body.append(
    eyebrow,
    titulo,
    crearMetaItem("Zona", local.distrito),
    crearMetaItem("Referencia", local.direccion),
    crearMetaItem("Horario", "Atención simulada | 8:00 am - 10:00 pm"),
    crearMetaItem("Contacto", local.telefono),
    acciones
  );

  card.append(media, body);
  return card;
}

function renderizarLocales(contenedor, listaLocales) {
  if (!contenedor) return;

  contenedor.replaceChildren(...listaLocales.map(crearCardLocal));
}

async function inicializarLocales() {
  const contenedor = document.getElementById("locales-container");
  if (!contenedor) return;

  const locales = await cargarLocales();
  renderizarLocales(contenedor, locales);
}

if (document.readyState === "loading") {
  document.addEventListener("DOMContentLoaded", inicializarLocales, { once: true });
} else {
  inicializarLocales();
}
