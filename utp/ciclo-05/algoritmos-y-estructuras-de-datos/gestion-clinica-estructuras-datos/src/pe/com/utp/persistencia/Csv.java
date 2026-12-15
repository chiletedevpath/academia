package pe.com.utp.persistencia;

final class Csv {

    private Csv() {
    }

    static String campo(Object valor) {
        String texto = String.valueOf(valor);

        if (texto.contains(",") || texto.contains("\"")
                || texto.contains("\n") || texto.contains("\r")) {
            return "\"" + texto.replace("\"", "\"\"") + "\"";
        }

        return texto;
    }
}
