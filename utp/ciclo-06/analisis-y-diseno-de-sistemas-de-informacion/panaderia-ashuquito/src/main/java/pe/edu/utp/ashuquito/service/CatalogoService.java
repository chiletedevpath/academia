package pe.edu.utp.ashuquito.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.ashuquito.model.*;
import pe.edu.utp.ashuquito.repository.*;

import java.math.BigDecimal;

@Service
public class CatalogoService {
    private final ProductoRepository productos;
    private final InventarioProductoRepository inventarioProductos;
    private final InsumoRepository insumos;
    private final InventarioInsumoRepository inventarioInsumos;
    private final ClienteRepository clientes;
    private final ProveedorRepository proveedores;

    public CatalogoService(ProductoRepository productos, InventarioProductoRepository inventarioProductos,
            InsumoRepository insumos, InventarioInsumoRepository inventarioInsumos,
            ClienteRepository clientes, ProveedorRepository proveedores) {
        this.productos = productos;
        this.inventarioProductos = inventarioProductos;
        this.insumos = insumos;
        this.inventarioInsumos = inventarioInsumos;
        this.clientes = clientes;
        this.proveedores = proveedores;
    }

    private String requerido(String texto, String campo, int limite) {
        if (texto == null || texto.isBlank())
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        String valor = texto.trim();
        if (valor.length() > limite)
            throw new IllegalArgumentException(campo + " supera los " + limite + " caracteres.");
        return valor;
    }

    private String opcional(String texto, int limite) {
        if (texto == null || texto.isBlank())
            return null;
        if (texto.trim().length() > limite)
            throw new IllegalArgumentException("El texto supera los " + limite + " caracteres.");
        return texto.trim();
    }

    @Transactional
    public Producto guardarProducto(Long id, String nombre, String descripcion, BigDecimal precio, boolean activo) {
        if (precio == null || precio.signum() <= 0 || precio.scale() > 2
                || precio.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new IllegalArgumentException(
                    "El precio debe ser mayor a cero, no superar 99999999.99 y tener hasta dos decimales.");
        }
        Producto p = id == null ? new Producto()
                : productos.findById(id).orElseThrow(() -> new IllegalArgumentException("Producto inexistente."));
        p.setNombre(requerido(nombre, "nombre", 100));
        p.setDescripcion(opcional(descripcion, 255));
        p.setPrecioVenta(precio);
        p.setActivo(activo);
        Producto guardado = productos.save(p);
        if (inventarioProductos.findByProductoId(guardado.getId()).isEmpty())
            inventarioProductos.save(new InventarioProducto(guardado, 0));
        return guardado;
    }

    @Transactional
    public Insumo guardarInsumo(Long id, String nombre, String unidad) {
        Insumo i = id == null ? new Insumo()
                : insumos.findById(id).orElseThrow(() -> new IllegalArgumentException("Insumo inexistente."));
        i.setNombre(requerido(nombre, "nombre", 100));
        i.setUnidadMedida(requerido(unidad, "unidad de medida", 30));
        Insumo guardado = insumos.save(i);
        if (inventarioInsumos.findByInsumoId(guardado.getId()).isEmpty()) {
            InventarioInsumo inv = new InventarioInsumo();
            inv.setInsumo(guardado);
            inv.setCantidadDisponible(BigDecimal.ZERO);
            inventarioInsumos.save(inv);
        }
        return guardado;
    }

    @Transactional
    public Cliente guardarCliente(Long id, String nombres, String apellidos, String telefono) {
        Cliente c = id == null ? new Cliente()
                : clientes.findById(id).orElseThrow(() -> new IllegalArgumentException("Cliente inexistente."));
        c.setNombres(requerido(nombres, "nombres", 80));
        c.setApellidos(requerido(apellidos, "apellidos", 80));
        c.setTelefono(opcional(telefono, 20));
        return clientes.save(c);
    }

    @Transactional
    public Proveedor guardarProveedor(Long id, String nombre, String telefono) {
        Proveedor p = id == null ? new Proveedor()
                : proveedores.findById(id).orElseThrow(() -> new IllegalArgumentException("Proveedor inexistente."));
        p.setNombre(requerido(nombre, "nombre", 120));
        p.setTelefono(opcional(telefono, 20));
        return proveedores.save(p);
    }
}
