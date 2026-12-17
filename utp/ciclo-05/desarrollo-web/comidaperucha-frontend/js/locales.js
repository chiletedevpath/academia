/* =========================
   LOCALES
========================= */

const LOCALES_DEMO = [
  {
    clave: "aula-demo-central",
    nombre: "Cocina del Centro",
    distrito: "Cercado de Lima",
    direccion: "Frente a la plaza del barrio",
    telefono: "Anexo 101",
    imagen: "assets/images/local-central.webp"
  },
  {
    clave: "nodo-cocina-norte",
    nombre: "Cocina del Norte",
    distrito: "Los Olivos",
    direccion: "A una cuadra del mercado",
    telefono: "Anexo 102",
    imagen: "assets/images/local-norte.webp"
  },
  {
    clave: "nodo-cocina-sur",
    nombre: "Cocina del Sur",
    distrito: "Chorrillos",
    direccion: "Junto al parque del barrio",
    telefono: "Anexo 103",
    imagen: "assets/images/local-sur.webp"
  },
  {
    clave: "nodo-cocina-este",
    nombre: "Cocina del Este",
    distrito: "Ate",
    direccion: "Cerca del paradero principal",
    telefono: "Anexo 104",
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
