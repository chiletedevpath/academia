package pe.edu.utp.gestionventas.command;

import pe.edu.utp.gestionventas.modelo.venta.Venta;

// Command concreto: encapsula la anulacion de una venta.
public class AnularVentaCommand implements ComandoVenta {
    private Venta venta;

    public AnularVentaCommand(Venta venta) {
        if (venta == null) {
            throw new IllegalArgumentException("La venta no puede ser nula.");
        }

        this.venta = venta;
    }

    @Override
    public void ejecutar() {
        venta.anular();
    }

    @Override
    public String obtenerNombre() {
        return "ANULAR_VENTA";
    }
}
