package pe.edu.utp.gestionventas.factory;

import pe.edu.utp.gestionventas.modelo.producto.Categoria;
import pe.edu.utp.gestionventas.modelo.producto.Producto;

// Fabrica concreta: crea productos de la categoria electricidad.
public class ElectricoFactory extends ProductoFactory {

    @Override
    public Producto crearProducto() {
        return construirProducto(
                "PROD003", "Multímetro digital", "Incluye puntas de prueba", 256.00,
                2, 1, Categoria.ELECTRICIDAD
        );
    }
}
