package pe.edu.utp.gestionventas.modelo.venta;

import pe.edu.utp.gestionventas.config.ConfiguracionSistema;
import pe.edu.utp.gestionventas.modelo.cliente.Cliente;
import pe.edu.utp.gestionventas.modelo.producto.Producto;
import pe.edu.utp.gestionventas.modelo.usuario.Usuario;
import pe.edu.utp.gestionventas.observer.StockObserver;
import pe.edu.utp.gestionventas.state.EstadoVenta;
import pe.edu.utp.gestionventas.state.EstadoVentaAnulada;
import pe.edu.utp.gestionventas.state.EstadoVentaConfirmada;
import pe.edu.utp.gestionventas.state.EstadoVentaCreada;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// GRASP Experto: Venta calcula importes porque conoce todos sus detalles.
public class Venta {
    private String idVenta;
    private Cliente cliente;
    private Usuario usuario;
    private List<DetalleVenta> detalles;
    private List<StockObserver> stockObservers;
    private EstadoVenta estadoVenta;
    private boolean stockRestaurado;

    // Crea una venta vacia asociada a un cliente y al usuario vendedor.
    public Venta(String idVenta, Cliente cliente, Usuario usuario) {
        if (idVenta == null || idVenta.isBlank()) {
            throw new IllegalArgumentException("El id de venta es obligatorio.");
        }

        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }

        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo.");
        }

        this.idVenta = idVenta;
        this.cliente = cliente;
        this.usuario = usuario;
        this.detalles = new ArrayList<>();
        this.stockObservers = new ArrayList<>();
        this.estadoVenta = new EstadoVentaCreada();
        this.stockRestaurado = false;
    }

    // State: reemplaza el comportamiento actual de la venta por otro estado.
    public void cambiarEstado(EstadoVenta nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El nuevo estado no puede ser nulo.");
        }

        if (nuevoEstado instanceof EstadoVentaConfirmada
                && estadoVenta instanceof EstadoVentaCreada && tieneDetalles()) {
            this.estadoVenta = nuevoEstado;
            return;
        }

        if (nuevoEstado instanceof EstadoVentaAnulada
                && (estadoVenta instanceof EstadoVentaCreada
                || estadoVenta instanceof EstadoVentaConfirmada)) {
            restaurarStock();
            this.estadoVenta = nuevoEstado;
            return;
        }

        throw new IllegalStateException("Transición de venta no permitida.");
    }

    // State: expone el nombre tecnico del estado actual de la venta.
    public String obtenerEstado() {
        if (this.estadoVenta == null) {
            return "SIN_ESTADO";
        }
        return this.estadoVenta.obtenerNombre();
    }

    public void confirmar() {
        this.estadoVenta.confirmar(this);
    }

    public void anular() {
        this.estadoVenta.anular(this);
    }

    public String obtenerIdVenta() {
        return this.idVenta;
    }

    // Expone una vista de solo lectura para reportes y comprobantes.
    public List<DetalleVenta> obtenerDetalles() {
        return Collections.unmodifiableList(detalles);
    }

    // Indica si la venta posee productos registrados para poder confirmarse.
    public boolean tieneDetalles() {
        return !detalles.isEmpty();
    }

    public boolean permiteAgregarProductos() {
        return estadoVenta.permiteAgregarProductos();
    }

    public boolean permiteExportar() {
        return estadoVenta.permiteExportar();
    }

    // Registra un detalle, descuenta stock y dispara notificaciones Observer.
    public boolean agregarDetalle(Producto producto, int cantidad) {
        if (!permiteAgregarProductos()) {
            System.out.println("No se pueden agregar productos a una venta en estado " + obtenerEstado() + ".");
            return false;
        }

        if (producto == null || !producto.tieneStockDisponible(cantidad)) {
            return false;
        }

        double subtotalNuevo = calcularSubtotal() + producto.obtenerPrecio() * cantidad;
        double totalNuevo = subtotalNuevo + subtotalNuevo * ConfiguracionSistema.obtenerInstancia().obtenerIgv();

        if (!Double.isFinite(subtotalNuevo) || !Double.isFinite(totalNuevo)) {
            return false;
        }

        DetalleVenta detalle = new DetalleVenta(producto, cantidad);

        if (!producto.reducirStock(cantidad)) {
            return false;
        }

        detalles.add(detalle);
        notificarObservadores(producto);
        return true;
    }

    // Revierte el stock descontado por los detalles registrados en la venta.
    private void restaurarStock() {
        if (stockRestaurado) {
            return;
        }

        Map<Producto, Integer> cantidades = new HashMap<>();

        for (DetalleVenta detalle : detalles) {
            cantidades.merge(detalle.obtenerProducto(), detalle.obtenerCantidad(), Math::addExact);
        }

        // Valida todas las reposiciones antes de modificar las existencias.
        for (Map.Entry<Producto, Integer> entrada : cantidades.entrySet()) {
            Math.addExact(entrada.getKey().obtenerStock(), entrada.getValue());
        }

        for (Map.Entry<Producto, Integer> entrada : cantidades.entrySet()) {
            entrada.getKey().aumentarStock(entrada.getValue());
        }

        stockRestaurado = true;
    }

    public double calcularSubtotal() {
        double subtotal = 0;

        for (DetalleVenta detalle : detalles) {
            subtotal += detalle.calcularSubtotal();
        }

        return subtotal;
    }

    public double calcularIgv() {
        return calcularSubtotal() * ConfiguracionSistema.obtenerInstancia().obtenerIgv();
    }

    public double calcularTotal() {
        return calcularSubtotal() + calcularIgv();
    }

    public void mostrarResumenVenta() {
        System.out.println("Venta: " + idVenta);

        for (DetalleVenta detalle : detalles) {
            System.out.printf(
                    "%s x %d = %s %.2f%n", detalle.obtenerProducto().obtenerNombre(),
                    detalle.obtenerCantidad(), ConfiguracionSistema.obtenerInstancia().obtenerMoneda(),
                    detalle.calcularSubtotal());
        }

        System.out.printf("Subtotal: %s %.2f%n",
                ConfiguracionSistema.obtenerInstancia().obtenerMoneda(), calcularSubtotal());
        System.out.printf("IGV: %s %.2f%n",
                ConfiguracionSistema.obtenerInstancia().obtenerMoneda(), calcularIgv());
        System.out.printf("Total: %s %.2f%n",
                ConfiguracionSistema.obtenerInstancia().obtenerMoneda(), calcularTotal());
    }

    // Suscribe observadores interesados en cambios de stock.
    public void agregarObservador(StockObserver observador) {
        if (observador != null && !stockObservers.contains(observador)) {
            stockObservers.add(observador);
        }
    }

    // Retira un observador para evitar notificaciones posteriores.
    public void quitarObservador(StockObserver observador) {
        stockObservers.remove(observador);
    }

    // Desacopla Venta de las acciones concretas ejecutadas por cada observer.
    private void notificarObservadores(Producto producto) {
        for (StockObserver observador : stockObservers) {
            observador.actualizar(producto);
        }
    }
}
