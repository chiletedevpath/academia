const baseUrl = import.meta.env.VITE_API_BASE_URL?.replace(/\/$/, "") || "/api";
const API_URL = `${baseUrl}/productos`;

async function request(url, options = {}) {
  let response;
  try {
    response = await fetch(url, options);
  } catch {
    throw new Error("No se pudo conectar con la API. Verifica que el backend esté iniciado.");
  }

  if (!response.ok) {
    let detail = "";
    try {
      const body = await response.json();
      detail = body.mensaje || body.message || body.error || "";
    } catch {
      // La API puede responder sin un cuerpo JSON.
    }
    throw new Error(detail || `La solicitud no pudo completarse (HTTP ${response.status}).`);
  }

  if (response.status === 204) return null;

  const content = await response.text();
  if (!content) return null;

  try {
    return JSON.parse(content);
  } catch {
    return content;
  }
}

export function getProducts() { return request(API_URL); }
export function createProduct(product) { return request(API_URL, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(product) }); }
export function updateProduct(id, product) { return request(`${API_URL}/${id}`, { method: "PUT", headers: { "Content-Type": "application/json" }, body: JSON.stringify(product) }); }
export function deleteProduct(id) { return request(`${API_URL}/${id}`, { method: "DELETE" }); }
