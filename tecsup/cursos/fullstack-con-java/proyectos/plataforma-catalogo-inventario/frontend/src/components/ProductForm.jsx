import { useState } from "react";

const initialValues = { nombre: "", descripcion: "", precio: "", stock: "" };

function ProductForm({ editingProduct, onCancel, onSave, submitting }) {
  const [values, setValues] = useState(() => editingProduct ? {
    nombre: editingProduct.nombre ?? "",
    descripcion: editingProduct.descripcion ?? "",
    precio: String(editingProduct.precio ?? ""),
    stock: String(editingProduct.stock ?? "")
  } : initialValues);
  const [errors, setErrors] = useState({});

  function handleChange(event) {
    const { name, value } = event.target;
    setValues((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: "" }));
  }

  function validate() {
    const nextErrors = {};
    if (values.nombre.trim().length < 2) nextErrors.nombre = "Ingresa al menos 2 caracteres.";
    if (values.descripcion.trim().length < 5) nextErrors.descripcion = "Ingresa al menos 5 caracteres.";
    if (values.precio === "" || Number(values.precio) <= 0) nextErrors.precio = "El precio debe ser mayor que cero.";
    if (values.stock === "" || !Number.isInteger(Number(values.stock)) || Number(values.stock) < 0) nextErrors.stock = "El stock debe ser un número entero positivo o cero.";
    setErrors(nextErrors);
    return Object.keys(nextErrors).length === 0;
  }

  async function handleSubmit(event) {
    event.preventDefault();
    if (!validate()) return;
    const saved = await onSave({ nombre: values.nombre.trim(), descripcion: values.descripcion.trim(), precio: Number(values.precio), stock: Number(values.stock), estado: editingProduct?.estado ?? true });
    if (saved) setValues(initialValues);
  }

  return (
    <form className="product-form" onSubmit={handleSubmit} noValidate>
      <div className="form-heading">
        <p className="eyebrow">{editingProduct ? "Modo edición" : "Nuevo registro"}</p>
        <h2>{editingProduct ? "Actualizar producto" : "Agregar producto"}</h2>
        <p>Completa la información requerida para guardar el producto.</p>
      </div>
      <label><span>Nombre</span><input name="nombre" value={values.nombre} onChange={handleChange} placeholder="Ej. Teclado mecánico" maxLength="100" aria-invalid={Boolean(errors.nombre)} />{errors.nombre && <small className="field-error">{errors.nombre}</small>}</label>
      <label><span>Descripción</span><textarea name="descripcion" value={values.descripcion} onChange={handleChange} placeholder="Describe brevemente el producto" rows="4" maxLength="250" aria-invalid={Boolean(errors.descripcion)} />{errors.descripcion && <small className="field-error">{errors.descripcion}</small>}</label>
      <div className="form-row">
        <label><span>Precio (S/)</span><input name="precio" type="number" min="0.01" step="0.01" value={values.precio} onChange={handleChange} placeholder="0.00" aria-invalid={Boolean(errors.precio)} />{errors.precio && <small className="field-error">{errors.precio}</small>}</label>
        <label><span>Stock</span><input name="stock" type="number" min="0" step="1" value={values.stock} onChange={handleChange} placeholder="0" aria-invalid={Boolean(errors.stock)} />{errors.stock && <small className="field-error">{errors.stock}</small>}</label>
      </div>
      <div className="form-actions">
        <button className="button button--primary" type="submit" disabled={submitting}>{submitting ? "Guardando..." : editingProduct ? "Guardar cambios" : "Registrar producto"}</button>
        {editingProduct && <button className="button button--ghost" type="button" onClick={onCancel} disabled={submitting}>Cancelar</button>}
      </div>
    </form>
  );
}

export default ProductForm;
