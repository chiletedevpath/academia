package pe.edu.utp.gestionventas.adapter;

import pe.edu.utp.gestionventas.modelo.venta.Venta;

// Adapter concreto: traduce una Venta al formato del servicio externo.
public class FacturacionExternaAdapter implements ExportadorVenta {
    private ServicioFacturacionExterna servicioExterno;

    public FacturacionExternaAdapter(ServicioFacturacionExterna servicioExterno) {
        if (servicioExterno == null) {
            throw new IllegalArgumentException("El servicio externo no puede ser nulo.");
        }

        this.servicioExterno = servicioExterno;
    }

    // Convierte el objeto Venta en los parametros que espera el servicio externo.
    @Override
    public void exportar(Venta venta) {
        if (venta == null) {
            throw new IllegalArgumentException("La venta no puede ser nula.");
        }

        if (!venta.permiteExportar()) {
            throw new IllegalStateException("Solo se pueden exportar ventas confirmadas.");
        }

        servicioExterno.enviarDocumento(
                venta.obtenerIdVenta(),
                venta.calcularTotal(),
                venta.obtenerEstado()
        );
    }
}
