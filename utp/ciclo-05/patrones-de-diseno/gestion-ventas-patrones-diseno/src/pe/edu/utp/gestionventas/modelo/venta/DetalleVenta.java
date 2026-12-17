package pe.edu.utp.gestionventas.modelo.venta;

import pe.edu.utp.gestionventas.modelo.producto.Producto;

// GRASP Experto: DetalleVenta calcula su subtotal con cantidad y precio.
public class DetalleVenta {
    private Producto producto;
    private int cantidad;
    private double precioUnitario;

    // Conserva el precio unitario usado en el momento de la venta.
    public DetalleVenta(Producto producto, int cantidad) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo.");
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }

        if (!Double.isFinite(producto.obtenerPrecio() * cantidad)) {
            throw new IllegalArgumentException("El subtotal del detalle excede el rango permitido.");
        }

        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = producto.obtenerPrecio();
    }

    public double calcularSubtotal() {
        return this.cantidad * this.precioUnitario;
    }

    public Producto obtenerProducto() {
        return this.producto;
    }

    public int obtenerCantidad() {
        return this.cantidad;
    }

    public double obtenerPrecioUnitario() {
        return this.precioUnitario;
    }
}
