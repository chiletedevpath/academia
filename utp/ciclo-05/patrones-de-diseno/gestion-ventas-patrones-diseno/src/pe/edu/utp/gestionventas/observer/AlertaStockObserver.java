package pe.edu.utp.gestionventas.observer;

import pe.edu.utp.gestionventas.modelo.producto.Producto;

// Observer concreto: emite alerta cuando un producto requiere reposicion.
public class AlertaStockObserver implements StockObserver {

    // Reacciona solo si el producto notificado llego al stock minimo.
    @Override
    public void actualizar(Producto producto) {
        if (producto.estaBajoStock()) {
            System.out.printf("Stock bajo: %s (%d unidades disponibles)%n",
                    producto.obtenerNombre(),
                    producto.obtenerStock());
        }
    }
}
