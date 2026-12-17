package pe.edu.utp.gestionventas.command;

// Patron Command: encapsula una accion ejecutable sobre una venta.
public interface ComandoVenta {

    void ejecutar();

    String obtenerNombre();
}
