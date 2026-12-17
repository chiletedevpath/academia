package pe.edu.utp.ashuquito.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.ashuquito.model.*;
import pe.edu.utp.ashuquito.repository.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventarioService {
    private final InventarioProductoRepository productos;
    private final InventarioInsumoRepository insumos;
    private final MovimientoProductoRepository movimientosProductos;
    private final MovimientoInsumoRepository movimientosInsumos;

    public InventarioService(InventarioProductoRepository productos, InventarioInsumoRepository insumos,
            MovimientoProductoRepository movimientosProductos, MovimientoInsumoRepository movimientosInsumos) {
        this.productos = productos;
        this.insumos = insumos;
        this.movimientosProductos = movimientosProductos;
        this.movimientosInsumos = movimientosInsumos;
    }

    @Transactional(readOnly = true)
    public List<InventarioProducto> listarInventario() {
        return productos.findAllByOrderByProductoNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<InventarioInsumo> listarInventarioInsumos() {
        return insumos.findAllByOrderByInsumoNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<MovimientoProducto> movimientosProductos() {
        return movimientosProductos.findAllByOrderByFechaDesc();
    }

    @Transactional(readOnly = true)
    public List<MovimientoInsumo> movimientosInsumos() {
        return movimientosInsumos.findAllByOrderByFechaDesc();
    }

    // Se utiliza un bloqueo de escritura en las operaciones que cambian stock.
    // Todos los cambios forman parte de la transacción del servicio de negocio
    // invocante.
    public void moverProducto(Producto producto, int cantidad, String tipo, String referencia) {
        if (cantidad <= 0 || !("ENTRADA".equals(tipo) || "SALIDA".equals(tipo)))
            throw new IllegalArgumentException("Tipo de movimiento o cantidad inválidos.");
        InventarioProducto i = productos.bloquear(producto.getId())
                .orElseThrow(() -> new IllegalStateException("Inventario de producto no encontrado."));
        int delta = "ENTRADA".equals(tipo) ? cantidad : -cantidad;
        int nuevo = Math.addExact(i.getCantidadDisponible(), delta);
        if (nuevo < 0)
            throw new IllegalStateException(
                    "Stock insuficiente de " + producto.getNombre() + ". Disponible: " + i.getCantidadDisponible());
        i.setCantidadDisponible(nuevo);
        productos.save(i);
        movimientosProductos.save(new MovimientoProducto(producto, tipo, cantidad, LocalDateTime.now(), referencia));
    }

    public void moverInsumo(Insumo insumo, BigDecimal cantidad, String tipo, String referencia) {
        if (!("ENTRADA".equals(tipo) || "SALIDA".equals(tipo)) || cantidad == null
                || cantidad.compareTo(BigDecimal.ZERO) <= 0 || cantidad.scale() > 3
                || cantidad.compareTo(new BigDecimal("999999999.999")) > 0)
            throw new IllegalArgumentException("La cantidad de insumo debe ser positiva y tener hasta 3 decimales.");
        InventarioInsumo i = insumos.bloquear(insumo.getId())
                .orElseThrow(() -> new IllegalStateException("Inventario de insumo no encontrado."));
        BigDecimal nuevo = "ENTRADA".equals(tipo) ? i.getCantidadDisponible().add(cantidad)
                : i.getCantidadDisponible().subtract(cantidad);
        if (nuevo.signum() < 0)
            throw new IllegalStateException(
                    "Stock insuficiente de " + insumo.getNombre() + ". Disponible: " + i.getCantidadDisponible());
        if (nuevo.compareTo(new BigDecimal("999999999.999")) > 0) {
            throw new IllegalStateException("El stock de insumo supera el límite permitido.");
        }

        i.setCantidadDisponible(nuevo);
        insumos.save(i);
        MovimientoInsumo movimiento = new MovimientoInsumo();
        movimiento.setInsumo(insumo);
        movimiento.setTipoMovimiento(tipo);
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setCantidad(cantidad);
        movimiento.setReferencia(referencia);
        movimientosInsumos.save(movimiento);
    }
}
