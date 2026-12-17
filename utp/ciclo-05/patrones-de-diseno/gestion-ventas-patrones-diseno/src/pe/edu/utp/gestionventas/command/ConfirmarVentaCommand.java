package pe.edu.utp.gestionventas.command;

import pe.edu.utp.gestionventas.modelo.venta.Venta;

// Command concreto: encapsula la confirmacion de una venta.
public class ConfirmarVentaCommand implements ComandoVenta {
    private Venta venta;

    public ConfirmarVentaCommand(Venta venta) {
        if (venta == null) {
            throw new IllegalArgumentException("La venta no puede ser nula.");
        }

        this.venta = venta;
    }

    @Override
    public void ejecutar() {
        venta.confirmar();
    }

    @Override
    public String obtenerNombre() {
        return "CONFIRMAR_VENTA";
    }
}
