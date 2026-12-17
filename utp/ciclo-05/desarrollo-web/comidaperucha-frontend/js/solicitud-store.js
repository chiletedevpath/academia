/* =========================
   SOLICITUD COMPARTIDA
========================= */

(function iniciarSolicitudStore() {
  const STORAGE_KEY = "comidaperucha-solicitud";
  const IGV_INCLUIDO_FACTOR = 18 / 118;

  function normalizarItem(item) {
    if (!item || typeof item !== "object") return null;

    const id = String(item.id ?? "").trim();
    const tipo = item.tipo || "producto";
    const nombre = String(item.nombre ?? "").trim();
    const precio = Number(item.precio);
    const cantidad = Number(item.cantidad ?? 1);

    if (!id || !nombre || !["producto", "promocion"].includes(tipo)
        || !["number", "string"].includes(typeof item.precio)
        || !Number.isFinite(precio) || precio <= 0
        || !["number", "string"].includes(typeof (item.cantidad ?? 1))
        || !Number.isSafeInteger(cantidad) || cantidad < 1
        || !Number.isFinite(precio * cantidad)) {
      return null;
    }

    return {
      id,
      tipo,
      nombre,
      precio,
      cantidad,
      imagen: String(item.imagen || item.imagenUrl || "").trim()
    };
  }

  function obtenerSolicitud() {
    try {
      const datos = JSON.parse(localStorage.getItem(STORAGE_KEY) || "[]");
      return Array.isArray(datos)
        ? datos.map(normalizarItem).filter(Boolean)
        : [];
    } catch (error) {
      console.warn("No se pudo leer la solicitud guardada.", error);
      return [];
    }
  }

  function guardarSolicitud(items) {
    const itemsNormalizados = Array.isArray(items)
      ? items.map(normalizarItem).filter(Boolean)
      : [];

    localStorage.setItem(STORAGE_KEY, JSON.stringify(itemsNormalizados));
    window.dispatchEvent(new CustomEvent("comidaperucha:solicitud-actualizada"));

    return itemsNormalizados;
  }

  function agregarItem(item) {
    const nuevoItem = normalizarItem(item);
    const solicitud = obtenerSolicitud();

    if (!nuevoItem) return solicitud;

    const existente = solicitud.find(
      (itemSolicitud) => itemSolicitud.id === nuevoItem.id && itemSolicitud.tipo === nuevoItem.tipo
    );

    if (existente) {
      const combinado = normalizarItem({
        ...existente,
        cantidad: existente.cantidad + nuevoItem.cantidad
      });

      if (!combinado) return solicitud;

      existente.cantidad = combinado.cantidad;
      return guardarSolicitud(solicitud);
    }

    return guardarSolicitud([...solicitud, nuevoItem]);
  }

  function actualizarCantidad(id, tipo, cantidad) {
    const cantidadNormalizada = Number(cantidad);
    const solicitud = obtenerSolicitud();

    if (!["number", "string"].includes(typeof cantidad)
        || !Number.isSafeInteger(cantidadNormalizada)
        || cantidadNormalizada < 1) {
      return solicitud;
    }

    return guardarSolicitud(
      solicitud.map((item) =>
        item.id === String(id) && item.tipo === tipo
          ? normalizarItem({ ...item, cantidad: cantidadNormalizada }) || item
          : item
      )
    );
  }

  function quitarItem(id, tipo) {
    return guardarSolicitud(
      obtenerSolicitud().filter((item) => item.id !== String(id) || item.tipo !== tipo)
    );
  }

  function limpiarSolicitud() {
    localStorage.removeItem(STORAGE_KEY);
    window.dispatchEvent(new CustomEvent("comidaperucha:solicitud-actualizada"));
    return [];
  }

  function calcularTotales(items = obtenerSolicitud()) {
    const total = items.reduce((suma, item) => suma + Number(item.precio) * Number(item.cantidad), 0);
    const igvIncluido = total * IGV_INCLUIDO_FACTOR;
    const cantidadTotal = items.reduce((suma, item) => suma + Number(item.cantidad), 0);

    return { total, igvIncluido, cantidadTotal };
  }

  window.ComidaPeruchaSolicitud = {
    agregarItem,
    actualizarCantidad,
    calcularTotales,
    guardarSolicitud,
    limpiarSolicitud,
    obtenerSolicitud,
    quitarItem
  };
})();
