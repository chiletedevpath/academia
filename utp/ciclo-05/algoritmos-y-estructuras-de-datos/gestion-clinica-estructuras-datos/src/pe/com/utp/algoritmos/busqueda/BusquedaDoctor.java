package pe.com.utp.algoritmos.busqueda;

import pe.com.utp.modelo.persona.Doctor;

public class BusquedaDoctor {

    public Doctor buscarPorCodigo(Doctor[] doctores, int totalDoctores, String codigoDoctor) {
        for (int i = 0; i < totalDoctores; i++) {
            if (doctores[i].getCodigo().equalsIgnoreCase(codigoDoctor)) {
                return doctores[i];
            }
        }

        return null;
    }
}
