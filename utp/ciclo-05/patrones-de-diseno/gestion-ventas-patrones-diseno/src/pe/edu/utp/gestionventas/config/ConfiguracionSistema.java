package pe.edu.utp.gestionventas.config;

// Patron Singleton: centraliza la configuracion general del sistema.
public class ConfiguracionSistema {
    private static ConfiguracionSistema instancia;

    private String nombreSistema;
    private String version;
    private String moneda;
    private double igv;

    // Constructor privado para evitar instancias externas con new.
    private ConfiguracionSistema() {
        this.nombreSistema = "Gestión de Ventas con Patrones de Diseño";
        this.version = "1.0";
        this.moneda = "S/";
        this.igv = 0.18;
    }

    public static ConfiguracionSistema obtenerInstancia() {
        if (instancia == null) {
            instancia = new ConfiguracionSistema();
        }

        return instancia;
    }

    public String obtenerNombreSistema() {
        return nombreSistema;
    }

    public String obtenerVersion() {
        return version;
    }

    public String obtenerMoneda() {
        return moneda;
    }

    public double obtenerIgv() {
        return igv;
    }
}
