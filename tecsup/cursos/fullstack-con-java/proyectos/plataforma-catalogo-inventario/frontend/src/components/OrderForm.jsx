import { useMemo, useState } from "react";

const initialForm = { cliente: "", correoCliente: "", productoId: "", cantidad: 1 };

function OrderForm({ products, onSave, submitting }) {
  const [form, setForm] = useState(initialForm);
  const [errors, setErrors] = useState({});
  const availableProducts = useMemo(
    () => products.filter((product) => product.estado !== false && Number(product.stock) > 0),
    [products]
  );

  function updateField(event) {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: "" }));
  }

  function validate() {
    const next = {};
    if (form.cliente.trim().length < 2) next.cliente = "Ingresa el nombre del cliente.";
    if (!/^\S+@\S+\.\S+$/.test(form.correoCliente)) next.correoCliente = "Ingresa un correo válido.";
    if (!form.productoId) next.productoId = "Selecciona un producto disponible.";
    if (Number(form.cantidad) < 1) next.cantidad = "La cantidad debe ser mayor a cero.";
    const selected = products.find((product) => String(product.id) === String(form.productoId));
    if (selected && Number(form.cantidad) > Number(selected.stock)) next.cantidad = `Stock disponible: ${selected.stock}.`;
    setErrors(next);
    return Object.keys(next).length === 0;
  }

  async function handleSubmit(event) {
    event.preventDefault();
    if (!validate()) return;
    const saved = await onSave({
      cliente: form.cliente.trim(),
      correoCliente: form.correoCliente.trim(),
      productoId: Number(form.productoId),
      cantidad: Number(form.cantidad)
    });
    if (saved) setForm(initialForm);
  }

  return (
    <form className="product-form" onSubmit={handleSubmit} noValidate>
      <div className="form-heading">
        <p className="eyebrow">Nuevo pedido</p>
        <h2>Registrar solicitud</h2>
        <p>El precio se obtiene del catálogo y el stock se reserva al confirmar.</p>
      </div>
      <label>Cliente<input name="cliente" value={form.cliente} onChange={updateField} aria-invalid={Boolean(errors.cliente)} placeholder="Nombre completo" />{errors.cliente && <small className="field-error">{errors.cliente}</small>}</label>
      <label>Correo<input name="correoCliente" type="email" value={form.correoCliente} onChange={updateField} aria-invalid={Boolean(errors.correoCliente)} placeholder="cliente@correo.com" />{errors.correoCliente && <small className="field-error">{errors.correoCliente}</small>}</label>
      <label>Producto<select name="productoId" value={form.productoId} onChange={updateField} aria-invalid={Boolean(errors.productoId)}><option value="">Selecciona un producto</option>{availableProducts.map((product) => <option key={product.id} value={product.id}>{product.nombre} · {product.stock} disponibles</option>)}</select>{errors.productoId && <small className="field-error">{errors.productoId}</small>}</label>
      <label>Cantidad<input name="cantidad" type="number" min="1" value={form.cantidad} onChange={updateField} aria-invalid={Boolean(errors.cantidad)} />{errors.cantidad && <small className="field-error">{errors.cantidad}</small>}</label>
      {availableProducts.length === 0 && <p className="form-hint">No hay productos activos con stock disponible.</p>}
      <button className="button button--primary" disabled={submitting || availableProducts.length === 0}>{submitting ? "Registrando..." : "Registrar pedido"}</button>
    </form>
  );
}

export default OrderForm;
