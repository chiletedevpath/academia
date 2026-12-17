package pe.edu.utp.ashuquito.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.ashuquito.dto.LineaProductoForm;
import pe.edu.utp.ashuquito.model.DetalleVenta;
import pe.edu.utp.ashuquito.model.Producto;
import pe.edu.utp.ashuquito.model.Venta;
import pe.edu.utp.ashuquito.repository.ProductoRepository;
import pe.edu.utp.ashuquito.repository.VentaRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

@Service
public class VentaService {
    private static final BigDecimal IMPORTE_MAXIMO = new BigDecimal("99999999.99");
    private final ProductoRepository productos;
    private final VentaRepository ventas;
    private final InventarioService inventario;

    public VentaService(ProductoRepository productos, VentaRepository ventas, InventarioService inventario) {
        this.productos = productos;
        this.ventas = ventas;
        this.inventario = inventario;
    }

    @Transactional
    public Venta registrarVenta(Long id, Integer cantidad) {
        LineaProductoForm linea = new LineaProductoForm();
        linea.setProductoId(id);
        linea.setCantidad(cantidad);
        return registrarVenta(List.of(linea));
    }

    @Transactional
    public Venta registrarVenta(List<LineaProductoForm> lineas) {
        SortedMap<Long, Integer> cantidades = new TreeMap<>();
        if (lineas != null)
            for (LineaProductoForm l : lineas) {
                if (l == null)
                    continue;
                if (l.getProductoId() == null) {
                    if (l.getCantidad() != null)
                        throw new IllegalArgumentException("Seleccione el producto para la cantidad ingresada.");
                    continue;
                }
                if (l.getCantidad() == null || l.getCantidad() <= 0)
                    throw new IllegalArgumentException(
                            "Cada producto seleccionado requiere una cantidad mayor a cero.");
                cantidades.merge(l.getProductoId(), l.getCantidad(), Math::addExact);
            }
        if (cantidades.isEmpty())
            throw new IllegalArgumentException("Agregue al menos un producto a la venta.");
        Venta venta = new Venta();
        venta.setFecha(LocalDateTime.now());
        venta.setEstado("REGISTRADA");
        BigDecimal total = BigDecimal.ZERO;
        Map<Long, Producto> seleccionados = new TreeMap<>();
        for (var entrada : cantidades.entrySet()) {
            Producto p = productos.findById(entrada.getKey()).orElseThrow(
                    () -> new IllegalArgumentException("Producto no encontrado."));
            if (!Boolean.TRUE.equals(p.getActivo()))
                throw new IllegalArgumentException("Producto inactivo: " + p.getNombre());
            seleccionados.put(p.getId(), p);
            BigDecimal subtotal = p.getPrecioVenta().multiply(BigDecimal.valueOf(entrada.getValue()));
            if (subtotal.compareTo(IMPORTE_MAXIMO) > 0) {
                throw new IllegalArgumentException("El subtotal supera el importe máximo permitido.");
            }

            total = total.add(subtotal);

            if (total.compareTo(IMPORTE_MAXIMO) > 0) {
                throw new IllegalArgumentException("El total de la venta supera el importe máximo permitido.");
            }
            venta.agregarDetalle(new DetalleVenta(p, entrada.getValue(), p.getPrecioVenta(), subtotal));
        }
        venta.setTotal(total);
        // En una única transacción: venta, detalle, stock y movimientos.
        Venta guardada = ventas.saveAndFlush(venta);
        for (var entrada : cantidades.entrySet()) {
            inventario.moverProducto(
                    seleccionados.get(entrada.getKey()), entrada.getValue(), "SALIDA", "VENTA-" + guardada.getId());
        }
        return guardada;
    }

    @Transactional(readOnly = true)
    public List<Venta> listar() {
        return ventas.findAllByOrderByFechaDesc();
    }

    @Transactional(readOnly = true)
    public Venta buscarPorId(Long id) {
        return ventas.findWithDetallesById(id).orElseThrow(() -> new IllegalArgumentException("Venta no encontrada."));
    }
}
