package pe.edu.utp.gestionventas.factory;

import pe.edu.utp.gestionventas.modelo.producto.Categoria;
import pe.edu.utp.gestionventas.modelo.producto.Producto;

// Fabrica concreta: crea productos de la categoria pinturas.
public class PinturaFactory extends ProductoFactory {

    @Override
    public Producto crearProducto() {
        return construirProducto(
                "PROD002", "Pintura blanca de 1 galón",
                "Pintura látex para interiores", 38.00,
                5, 1, Categoria.PINTURAS
        );
    }
}
