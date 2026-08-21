import { useCallback, useEffect, useMemo, useState } from "react";
import OrderForm from "./components/OrderForm";
import ProductForm from "./components/ProductForm";
import { createOrder, deleteOrder, getOrders, updateOrderStatus } from "./services/orderService";
import { createProduct, deleteProduct, getProducts, updateProduct } from "./services/productService";
import "./styles/app.css";

const money = new Intl.NumberFormat("es-PE", { style: "currency", currency: "PEN" });
const labels = { PENDIENTE: "Pendiente", CONFIRMADO: "Confirmado", EN_PREPARACION: "En preparación", ENTREGADO: "Entregado", CANCELADO: "Cancelado" };
const actions = {
  PENDIENTE: [{ status: "CONFIRMADO", label: "Confirmar" }, { status: "CANCELADO", label: "Cancelar", danger: true }],
  CONFIRMADO: [{ status: "EN_PREPARACION", label: "Preparar" }, { status: "CANCELADO", label: "Cancelar", danger: true }],
  EN_PREPARACION: [{ status: "ENTREGADO", label: "Entregar" }, { status: "CANCELADO", label: "Cancelar", danger: true }]
};

function App() {
  const [view, setView] = useState("products");
  const [products, setProducts] = useState([]);
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState(null);
  const [editingProduct, setEditingProduct] = useState(null);
  const [query, setQuery] = useState("");

  const loadProducts = useCallback(async () => {
    const data = await getProducts();
    setProducts(Array.isArray(data) ? data : []);
  }, []);
  const loadOrders = useCallback(async () => {
    const data = await getOrders();
    setOrders(Array.isArray(data) ? data : []);
  }, []);
  const loadCurrentView = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      if (view === "products") await loadProducts();
      else await Promise.all([loadProducts(), loadOrders()]);
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setLoading(false);
    }
  }, [loadOrders, loadProducts, view]);

  useEffect(() => {
    const loadPromise = Promise.resolve().then(loadCurrentView);
    return () => { void loadPromise; };
  }, [loadCurrentView]);
  useEffect(() => {
    if (!notice) return undefined;
    const timer = window.setTimeout(() => setNotice(null), 3500);
    return () => window.clearTimeout(timer);
  }, [notice]);

  const filteredProducts = useMemo(() => filterItems(products, query, ["nombre", "descripcion"]), [products, query]);
  const filteredOrders = useMemo(() => {
    const term = query.trim().toLocaleLowerCase("es");
    if (!term) return orders;
    return orders.filter((order) => [order.cliente, order.correoCliente, order.nombreProducto, labels[order.estado]].some((value) => String(value ?? "").toLocaleLowerCase("es").includes(term)));
  }, [orders, query]);
  const totalStock = useMemo(() => products.reduce((total, product) => total + Number(product.stock || 0), 0), [products]);
  const activeOrders = useMemo(() => orders.filter((order) => !["ENTREGADO", "CANCELADO"].includes(order.estado)).length, [orders]);

  function notify(type, message) { setNotice({ type, message }); }

  async function saveProduct(product) {
    setSubmitting(true);
    try {
      if (editingProduct) await updateProduct(editingProduct.id, product);
      else await createProduct(product);
      notify("success", editingProduct ? "Producto actualizado correctamente." : "Producto registrado correctamente.");
      setEditingProduct(null);
      await loadProducts();
      return true;
    } catch (requestError) { notify("error", requestError.message); return false; }
    finally { setSubmitting(false); }
  }

  async function removeProduct(product) {
    if (!window.confirm(`¿Deseas eliminar "${product.nombre}"?`)) return;
    try {
      await deleteProduct(product.id);
      if (editingProduct?.id === product.id) setEditingProduct(null);
      notify("success", "Producto eliminado correctamente.");
      await loadProducts();
    } catch (requestError) { notify("error", requestError.message); }
  }

  async function saveOrder(order) {
    setSubmitting(true);
    try {
      await createOrder(order);
      notify("success", "Pedido registrado en estado pendiente.");
      await loadOrders();
      return true;
    } catch (requestError) { notify("error", requestError.message); return false; }
    finally { setSubmitting(false); }
  }

  async function changeStatus(order, status) {
    try {
      await updateOrderStatus(order.id, status);
      notify("success", `Pedido actualizado a ${labels[status].toLowerCase()}.`);
      await Promise.all([loadOrders(), loadProducts()]);
    } catch (requestError) { notify("error", requestError.message); }
  }

  async function removeOrder(order) {
    if (!window.confirm(`¿Deseas eliminar el pedido #${order.id}?`)) return;
    try {
      await deleteOrder(order.id);
      notify("success", "Pedido eliminado correctamente.");
      await loadOrders();
    } catch (requestError) { notify("error", requestError.message); }
  }

  function changeView(next) { setView(next); setQuery(""); setEditingProduct(null); }
  const visibleItems = view === "products" ? filteredProducts : filteredOrders;

  return (
    <div className="app-shell">
      <header className="hero">
        <div className="hero__content"><p className="eyebrow">Gestión comercial</p><h1>Catálogo e inventario</h1><p className="hero__description">Administra productos y acompaña cada pedido desde su registro hasta la entrega.</p></div>
        <div className="hero__stats" aria-label="Resumen de la plataforma"><Stat value={products.length} label="Productos" /><Stat value={totalStock} label="Unidades" /><Stat value={activeOrders} label="Pedidos activos" /></div>
      </header>
      <nav className="view-tabs" aria-label="Módulos de la plataforma"><button className={view === "products" ? "active" : ""} onClick={() => changeView("products")}>Productos</button><button className={view === "orders" ? "active" : ""} onClick={() => changeView("orders")}>Pedidos</button></nav>
      {notice && <div className={`notice notice--${notice.type}`} role="status"><span>{notice.message}</span><button type="button" onClick={() => setNotice(null)}>Cerrar</button></div>}
      <main className="workspace">
        <aside className="form-panel">{view === "products" ? <ProductForm key={editingProduct?.id ?? "new"} editingProduct={editingProduct} onCancel={() => setEditingProduct(null)} onSave={saveProduct} submitting={submitting} /> : <OrderForm products={products} onSave={saveOrder} submitting={submitting} />}</aside>
        <section className="catalog-panel" aria-labelledby="catalog-title">
          <Toolbar view={view} query={query} setQuery={setQuery} />
          {loading && <div className="state-card" role="status">Cargando información...</div>}
          {!loading && error && <StateCard title="No pudimos cargar la información" text={error} retry={loadCurrentView} />}
          {!loading && !error && visibleItems.length === 0 && <StateCard title={query ? "No encontramos coincidencias" : view === "products" ? "Aún no hay productos" : "Aún no hay pedidos"} text={query ? "Prueba con otro término de búsqueda." : `Registra ${view === "products" ? "el primer producto" : "el primer pedido"} con el formulario.`} />}
          {!loading && !error && view === "products" && <ProductGrid products={filteredProducts} edit={setEditingProduct} remove={removeProduct} />}
          {!loading && !error && view === "orders" && <OrderList orders={filteredOrders} changeStatus={changeStatus} remove={removeOrder} />}
        </section>
      </main>
      <footer>Proyecto académico Tecsup · Fullstack con Java</footer>
    </div>
  );
}

function filterItems(items, query, fields) {
  const term = query.trim().toLocaleLowerCase("es");
  if (!term) return items;
  return items.filter((item) => fields.some((field) => String(item[field] ?? "").toLocaleLowerCase("es").includes(term)));
}
function Stat({ value, label }) { return <div><strong>{value}</strong><span>{label}</span></div>; }
function Toolbar({ view, query, setQuery }) { return <div className="catalog-toolbar"><div><p className="eyebrow">{view === "products" ? "Inventario actual" : "Seguimiento"}</p><h2 id="catalog-title">{view === "products" ? "Productos registrados" : "Pedidos registrados"}</h2></div><label className="search-field"><span className="sr-only">Buscar</span><input type="search" placeholder={view === "products" ? "Buscar por nombre o descripción" : "Buscar por cliente, producto o estado"} value={query} onChange={(event) => setQuery(event.target.value)} /></label></div>; }
function StateCard({ title, text, retry }) { return <div className={`state-card ${retry ? "state-card--error" : ""}`} role={retry ? "alert" : undefined}><h3>{title}</h3><p>{text}</p>{retry && <button type="button" className="button button--secondary" onClick={retry}>Reintentar</button>}</div>; }
function ProductGrid({ products, edit, remove }) { return <div className="product-grid">{products.map((product) => <article className="product-card" key={product.id}><div className="product-card__topline"><span className={`badge ${product.estado === false ? "badge--inactive" : ""}`}>{product.estado === false ? "Inactivo" : "Activo"}</span><span className="product-card__stock">{product.stock} unidades</span></div><div><h3>{product.nombre}</h3><p>{product.descripcion}</p></div><strong className="product-card__price">{money.format(Number(product.precio || 0))}</strong><div className="product-card__actions"><button className="button button--secondary" onClick={() => edit(product)}>Editar</button><button className="button button--danger" onClick={() => remove(product)}>Eliminar</button></div></article>)}</div>; }
function OrderList({ orders, changeStatus, remove }) { return <div className="order-list">{orders.map((order) => <article className="order-card" key={order.id}><div className="order-card__header"><div><span className="order-number">Pedido #{order.id}</span><h3>{order.nombreProducto}</h3></div><span className={`badge badge--${order.estado.toLowerCase()}`}>{labels[order.estado]}</span></div><div className="order-card__details"><p><strong>Cliente</strong>{order.cliente}</p><p><strong>Cantidad</strong>{order.cantidad}</p><p><strong>Total</strong>{money.format(Number(order.total || 0))}</p><p><strong>Fecha</strong>{new Date(order.fechaPedido).toLocaleString("es-PE")}</p></div><p className="order-email">{order.correoCliente}</p><div className="product-card__actions">{(actions[order.estado] || []).map((action) => <button key={action.status} className={`button ${action.danger ? "button--danger" : "button--secondary"}`} onClick={() => changeStatus(order, action.status)}>{action.label}</button>)}{["PENDIENTE", "CANCELADO"].includes(order.estado) && <button className="button button--ghost" onClick={() => remove(order)}>Eliminar</button>}</div></article>)}</div>; }

export default App;
