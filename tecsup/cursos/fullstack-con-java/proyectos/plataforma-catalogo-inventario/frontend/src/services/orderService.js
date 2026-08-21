const baseUrl = import.meta.env.VITE_API_BASE_URL?.replace(/\/$/, "") || "/api";
const API_URL = `${baseUrl}/pedidos`;

async function request(url, options = {}) {
  let response;
  try {
    response = await fetch(url, options);
  } catch {
    throw new Error("No se pudo conectar con la API de pedidos. Verifica que el backend esté iniciado.");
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
  return content ? JSON.parse(content) : null;
}

const jsonOptions = (method, body) => ({
  method,
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify(body)
});

export function getOrders() { return request(API_URL); }
export function createOrder(order) { return request(API_URL, jsonOptions("POST", order)); }
export function updateOrderStatus(id, estado) { return request(`${API_URL}/${id}/estado`, jsonOptions("PATCH", { estado })); }
export function deleteOrder(id) { return request(`${API_URL}/${id}`, { method: "DELETE" }); }
