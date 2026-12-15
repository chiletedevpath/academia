package pe.com.utp.persistencia;

import pe.com.utp.modelo.persona.Paciente;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;

public class ArchivoPaciente {

    public boolean guardarPacientes(String rutaArchivo, Paciente[] pacientes, int totalPacientes) {
        Path archivo = Path.of(rutaArchivo);
        try {
            if (archivo.getParent() != null) {
                Files.createDirectories(archivo.getParent());
            }
        } catch (IOException e) {
            System.out.println("No se pudo preparar la carpeta de pacientes: " + e.getMessage());
            return false;
        }

        try (PrintWriter escritor = new PrintWriter(Files.newBufferedWriter(archivo))) {
            escritor.println("codigo,dni,nombres,apellidos,telefono,correo,edad");

            for (int i = 0; i < totalPacientes; i++) {
                Paciente paciente = pacientes[i];
                escritor.println(String.join(",",
                        Csv.campo(paciente.getCodigo()),
                        Csv.campo(paciente.getDni()),
                        Csv.campo(paciente.getNombres()),
                        Csv.campo(paciente.getApellidos()),
                        Csv.campo(paciente.getTelefono()),
                        Csv.campo(paciente.getCorreo()),
                        Csv.campo(paciente.getEdad())
                ));
            }
            if (escritor.checkError()) {
                System.out.println("No se pudo completar la escritura de pacientes.");
                return false;
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error al guardar pacientes: " + e.getMessage());
            return false;
        }
    }
}
