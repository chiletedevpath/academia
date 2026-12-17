package pe.edu.utp.gestionventas.factory;

import pe.edu.utp.gestionventas.modelo.producto.Categoria;
import pe.edu.utp.gestionventas.modelo.producto.Producto;

// Fabrica concreta: crea productos de la categoria construccion.
public class ConstruccionFactory extends ProductoFactory {

    @Override
    public Producto crearProducto() {
        return construirProducto(
                "PROD004", "Barreta de acero", "Barreta hexagonal de 1,5 m", 123.99,
                4, 1, Categoria.CONSTRUCCION
        );
    }
}
