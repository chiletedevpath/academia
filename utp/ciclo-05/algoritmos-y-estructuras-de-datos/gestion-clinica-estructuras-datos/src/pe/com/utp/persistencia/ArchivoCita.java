package pe.com.utp.persistencia;

import pe.com.utp.modelo.cita.Cita;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;

public class ArchivoCita {

    public boolean guardarCitas(String rutaArchivo, Cita[] citas, int totalCitas) {
        Path archivo = Path.of(rutaArchivo);
        try {
            if (archivo.getParent() != null) {
                Files.createDirectories(archivo.getParent());
            }
        } catch (IOException e) {
            System.out.println("No se pudo preparar la carpeta de citas: " + e.getMessage());
            return false;
        }

        try (PrintWriter escritor = new PrintWriter(Files.newBufferedWriter(archivo))) {
            escritor.println("codigo,paciente,doctor,fecha,hora,estado,motivo");

            for (int i = 0; i < totalCitas; i++) {
                Cita cita = citas[i];
                escritor.println(String.join(",",
                        Csv.campo(cita.getCodigo()),
                        Csv.campo(cita.getPaciente().getCodigo()),
                        Csv.campo(cita.getDoctor().getCodigo()),
                        Csv.campo(cita.getFecha()),
                        Csv.campo(cita.getHora()),
                        Csv.campo(cita.getEstado()),
                        Csv.campo(cita.getMotivo())
                ));
            }
            if (escritor.checkError()) {
                System.out.println("No se pudo completar la escritura de citas.");
                return false;
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error al guardar citas: " + e.getMessage());
            return false;
        }
    }
}
