const e = React.createElement;

/* =========================
   ANIMACIONES PARA LA PARTE HTML ESTÁTICA
========================= */

(function activarAnimacionesEstaticas() {
  function iniciar() {
    const elementos = document.querySelectorAll(
      ".nosotros-empresa .container, .dato-card"
    );

    if (!elementos.length) return;

    elementos.forEach(function (elemento, index) {
      elemento.classList.add("reveal-static");
      elemento.style.transitionDelay = index * 0.08 + "s";
    });

    const observer = new IntersectionObserver(
      function (entradas) {
        entradas.forEach(function (entrada) {
          if (entrada.isIntersecting) {
            entrada.target.classList.add("is-visible");
            observer.unobserve(entrada.target);
          }
        });
      },
      {
        threshold: 0.2
      }
    );

    elementos.forEach(function (elemento) {
      observer.observe(elemento);
    });
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", iniciar);
  } else {
    iniciar();
  }
})();

/* =========================
   DATA
========================= */

const misionVision = [
  {
    id: "mision",
    titulo: "Misión",
    icono: "🎯",
    etiqueta: "Lo que practicamos",
    texto:
      "Construir una experiencia web académica clara, responsive y ordenada para presentar productos, locales simulados y formularios de pedido sin representar una empresa real.",
    puntos: ["Frontend demostrativo", "Datos ficticios", "Validación académica"]
  },
  {
    id: "vision",
    titulo: "Visión",
    icono: "🌟",
    etiqueta: "Hacia dónde evoluciona",
    texto:
      "Servir como base de aprendizaje para mejorar arquitectura frontend, consumo seguro de datos, accesibilidad y documentación técnica dentro de Chilete DevPath.",
    puntos: ["Mejora continua", "Buenas prácticas", "Ruta formativa"]
  }
];

const valores = [
  {
    icono: "🥖",
    titulo: "Coherencia Visual",
    texto:
      "Componentes, colores y contenidos pensados para que la experiencia se perciba uniforme en toda la web."
  },
  {
    icono: "🤝",
    titulo: "Claridad Académica",
    texto:
      "Cada sección diferencia con honestidad lo demostrativo de una operación comercial real."
  },
  {
    icono: "❤️",
    titulo: "Identidad Peruana",
    texto:
      "Inspiración gastronómica peruana usada como contexto creativo para practicar diseño y desarrollo web."
  },
  {
    icono: "📈",
    titulo: "Evolución Técnica",
    texto:
      "Base preparada para mejorar código, accesibilidad, rendimiento y conexión controlada con servicios de apoyo."
  },
  {
    icono: "✅",
    titulo: "Datos Controlados",
    texto:
      "Locales, contactos y pedidos se mantienen como información ficticia para evitar confusión con negocios reales."
  },
  {
    icono: "🔥",
    titulo: "Cuidado del Detalle",
    texto:
      "Revisión de textos, rutas, estados y formularios para sostener una presentación académica prolija."
  },
  {
    icono: "🫶",
    titulo: "Aprendizaje Responsable",
    texto:
      "El proyecto se usa como evidencia formativa dentro de una ruta de mejora profesional."
  }
];

const cifras = [
  {
    numero: 6,
    prefijo: "",
    etiqueta: "Páginas funcionales",
    progreso: 92
  },
  {
    numero: 4,
    prefijo: "",
    etiqueta: "Locales simulados",
    progreso: 74
  },
  {
    numero: 3,
    prefijo: "",
    etiqueta: "Flujos principales",
    progreso: 86
  },
  {
    numero: 2026,
    prefijo: "",
    etiqueta: "Periodo académico",
    progreso: 100
  }
];

/* =========================
   HOOKS
========================= */

function useReveal(threshold) {
  const ref = React.useRef(null);
  const [visible, setVisible] = React.useState(false);

  React.useEffect(function () {
    const nodo = ref.current;

    if (!nodo) return;

    const observer = new IntersectionObserver(
      function (entradas) {
        const entrada = entradas[0];

        if (entrada.isIntersecting) {
          setVisible(true);
          observer.disconnect();
        }
      },
      {
        threshold: threshold || 0.2,
        rootMargin: "0px 0px -70px 0px"
      }
    );

    observer.observe(nodo);

    return function () {
      observer.disconnect();
    };
  }, [threshold]);

  return [ref, visible];
}

function useCounter(numeroFinal, activo, duracion) {
  const [valor, setValor] = React.useState(0);

  React.useEffect(
    function () {
      if (!activo) return;

      let inicio = null;
      const tiempo = duracion || 1400;

      function animar(timestamp) {
        if (!inicio) inicio = timestamp;

        const progreso = Math.min((timestamp - inicio) / tiempo, 1);
        const suavizado = 1 - Math.pow(1 - progreso, 3);

        setValor(Math.round(numeroFinal * suavizado));

        if (progreso < 1) {
          requestAnimationFrame(animar);
        }
      }

      const frame = requestAnimationFrame(animar);

      return function () {
        cancelAnimationFrame(frame);
      };
    },
    [numeroFinal, activo, duracion]
  );

  return valor;
}

/* =========================
   COMPONENTES
========================= */

function MisionVision() {
  const [seleccionado, setSeleccionado] = React.useState(misionVision[0]);
  const [ref, visible] = useReveal(0.25);

  return e(
    "section",
    {
      ref: ref,
      className: visible
        ? "nosotros-mv react-section reveal-section is-visible"
        : "nosotros-mv react-section reveal-section"
    },
    e(
      "div",
      { className: "container" },

      e("span", { className: "section-eyebrow" }, "Nuestro propósito"),
      e("h2", { className: "nosotros-seccion-titulo" }, "Misión y Visión"),

      e(
        "div",
        { className: "mv-tabs" },
        misionVision.map(function (item) {
          return e(
            "button",
            {
              key: item.id,
              type: "button",
              className:
                seleccionado.id === item.id ? "mv-tab is-active" : "mv-tab",
              onClick: function () {
                setSeleccionado(item);
              }
            },
            e("span", { className: "mv-tab__icono", "aria-hidden": "true" }, item.icono),
            e("span", null, item.titulo)
          );
        })
      ),

      e(
        "div",
        { className: "mv-layout" },

        e(
          "div",
          { className: "mv-visual" },
          e("div", { className: "mv-orbita", "aria-hidden": "true" }, seleccionado.icono),
          e("div", { className: "mv-mini mv-mini--one" }, "UI"),
          e("div", { className: "mv-mini mv-mini--two" }, "Datos"),
          e("div", { className: "mv-mini mv-mini--three" }, "Demo")
        ),

        e(
          "article",
          { className: "mv-panel" },
          e("span", { className: "mv-panel__label" }, seleccionado.etiqueta),
          e("h3", { className: "mv-panel__titulo" }, seleccionado.titulo),
          e("p", { className: "mv-panel__texto" }, seleccionado.texto),

          e(
            "div",
            { className: "mv-puntos" },
            seleccionado.puntos.map(function (punto) {
              return e("span", { key: punto, className: "mv-punto" }, punto);
            })
          )
        )
      )
    )
  );
}

function Valores() {
  const [ref, visible] = useReveal(0.2);

  return e(
    "section",
    {
      ref: ref,
      className: visible
        ? "nosotros-valores react-section reveal-section is-visible"
        : "nosotros-valores react-section reveal-section"
    },
    e(
      "div",
      { className: "container" },

      e("span", { className: "section-eyebrow" }, "Lo que nos representa"),
      e("h2", { className: "nosotros-seccion-titulo" }, "Nuestros Valores"),

      e(
        "div",
        { className: "nosotros-valores__grid" },

        valores.map(function (valor, index) {
          return e(
            "article",
            {
              key: valor.titulo,
              className: "valor-card",
              style: {
                animationDelay: index * 0.08 + "s"
              }
            },

            e("div", { className: "valor-card__icono", "aria-hidden": "true" }, valor.icono),
            e("h3", { className: "valor-card__titulo" }, valor.titulo),
            e("p", { className: "valor-card__texto" }, valor.texto)
          );
        })
      )
    )
  );
}

function CifraCard(props) {
  const valorAnimado = useCounter(props.numero, props.visible, 1500);

  return e(
    "article",
    {
      className: props.visible ? "cifra-card is-visible" : "cifra-card",
      style: {
        transitionDelay: props.index * 0.12 + "s"
      }
    },

    e(
      "span",
      { className: "cifra-card__numero" },
      props.prefijo + valorAnimado
    ),

    e("span", { className: "cifra-card__label" }, props.etiqueta),

    e(
      "div",
      { className: "cifra-card__barra" },
      e("span", {
        className: "cifra-card__progreso",
        style: {
          width: props.visible ? props.progreso + "%" : "0%"
        }
      })
    )
  );
}

function Cifras() {
  const [ref, visible] = useReveal(0.1);

  return e(
    "section",
    {
      ref: ref,
      className: visible
        ? "nosotros-cifras react-section reveal-section is-visible"
        : "nosotros-cifras react-section reveal-section"
    },
    e(
      "div",
      { className: "container" },

      e(
        "span",
        { className: "section-eyebrow section-eyebrow--light" },
        "Evidencia académica"
      ),

      e(
        "h2",
        { className: "nosotros-seccion-titulo nosotros-seccion-titulo--light" },
        "Alcance del proyecto"
      ),

      e(
        "div",
        { className: "nosotros-cifras__grid" },
        cifras.map(function (cifra, index) {
          return e(CifraCard, {
            key: cifra.etiqueta,
            numero: cifra.numero,
            prefijo: cifra.prefijo,
            etiqueta: cifra.etiqueta,
            progreso: cifra.progreso,
            visible: visible,
            index: index
          });
        })
      )
    )
  );
}

function FraseFinal() {
  const frase =
    "Una buena demo no necesita fingir ser real: necesita explicar bien lo que construye.";

  const palabras = frase.split(" ");
  const [ref, visible] = useReveal(0.35);

  return e(
    "section",
    {
      ref: ref,
      className: visible
        ? "nosotros-frase react-section frase-visible"
        : "nosotros-frase react-section"
    },
    e(
      "div",
      { className: "container frase-container" },

      e("span", { className: "section-eyebrow" }, "Nuestra esencia"),

      e(
        "blockquote",
        { className: "nosotros-frase__texto" },
        palabras.map(function (palabra, index) {
          return e(
            "span",
            {
              key: index,
              className: "frase-palabra",
              style: {
                transitionDelay: index * 0.09 + "s"
              }
            },
            palabra + (index < palabras.length - 1 ? "\u00A0" : "")
          );
        })
      ),

      e(
        "p",
        { className: "nosotros-frase__autor" },
        "Proyecto académico ComidaPerucha"
      )
    )
  );
}

function NosotrosReact() {
  return e(
    React.Fragment,
    null,
    e(MisionVision),
    e(Valores),
    e(Cifras),
    e(FraseFinal)
  );
}

const contenedor = document.getElementById("nosotros-react-root");

if (contenedor) {
  const root = ReactDOM.createRoot(contenedor);
  root.render(e(NosotrosReact));
} else {
  console.error("No se encontró el contenedor nosotros-react-root");
}
