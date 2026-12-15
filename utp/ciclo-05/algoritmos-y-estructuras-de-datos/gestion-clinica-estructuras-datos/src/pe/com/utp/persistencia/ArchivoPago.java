package pe.com.utp.persistencia;

import pe.com.utp.modelo.pago.Pago;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;

public class ArchivoPago {

    public boolean guardarPagos(String rutaArchivo, Pago[] pagos, int totalPagos) {
        Path archivo = Path.of(rutaArchivo);
        try {
            if (archivo.getParent() != null) {
                Files.createDirectories(archivo.getParent());
            }
        } catch (IOException e) {
            System.out.println("No se pudo preparar la carpeta de pagos: " + e.getMessage());
            return false;
        }

        try (PrintWriter escritor = new PrintWriter(Files.newBufferedWriter(archivo))) {
            escritor.println("codigo,codigoCita,monto,tipoPago,fechaPago");

            for (int i = 0; i < totalPagos; i++) {
                Pago pago = pagos[i];
                escritor.println(String.join(",",
                        Csv.campo(pago.getCodigo()),
                        Csv.campo(pago.getCodigoCita()),
                        Csv.campo(pago.getMonto()),
                        Csv.campo(pago.getTipoPago()),
                        Csv.campo(pago.getFechaPago())
                ));
            }
            if (escritor.checkError()) {
                System.out.println("No se pudo completar la escritura de pagos.");
                return false;
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error al guardar pagos: " + e.getMessage());
            return false;
        }
    }
}
