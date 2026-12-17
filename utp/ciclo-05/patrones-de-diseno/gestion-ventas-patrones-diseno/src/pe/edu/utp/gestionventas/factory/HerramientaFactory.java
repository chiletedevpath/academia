package pe.edu.utp.gestionventas.factory;

import pe.edu.utp.gestionventas.modelo.producto.Categoria;
import pe.edu.utp.gestionventas.modelo.producto.Producto;

// Fabrica concreta: crea productos de la categoria herramientas.
public class HerramientaFactory extends ProductoFactory {

    @Override
    public Producto crearProducto() {
        return construirProducto(
                "PROD001", "Martillo de acero",
                "Martillo de uña para carpintería", 25.00,
                10, 2, Categoria.HERRAMIENTAS
        );
    }
}
