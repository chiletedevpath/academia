package pe.edu.utp.ashuquito.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.ashuquito.model.*;
import pe.edu.utp.ashuquito.repository.*;
import pe.edu.utp.ashuquito.dto.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ProduccionService {
    private final ProduccionRepository producciones;
    private final ProductoRepository productos;
    private final InsumoRepository insumos;
    private final InventarioService inventario;

    public ProduccionService(ProduccionRepository producciones, ProductoRepository productos, InsumoRepository insumos,
            InventarioService inventario) {
        this.producciones = producciones;
        this.productos = productos;
        this.insumos = insumos;
        this.inventario = inventario;
    }

    @Transactional
    public Produccion registrar(OperacionForm form) {
        if (form.getProductoId() == null || form.getCantidadProducida() == null || form.getCantidadProducida() <= 0)
            throw new IllegalArgumentException("Seleccione el producto elaborado e indique una cantidad positiva.");
        SortedMap<Long, BigDecimal> cantidades = new TreeMap<>();
        if (form.getInsumos() != null)
            for (LineaInsumoForm l : form.getInsumos()) {
                if (l == null)
                    continue;
                if (l.getInsumoId() == null) {
                    if (l.getCantidad() != null || l.getCostoUnitario() != null)
                        throw new IllegalArgumentException("Seleccione el insumo para la cantidad ingresada.");
                    continue;
                }
                if (l.getCantidad() == null || l.getCantidad().signum() <= 0 || l.getCantidad().scale() > 3
                        || l.getCantidad().compareTo(new BigDecimal("999999999.999")) > 0)
                    throw new IllegalArgumentException(
                            "Ingrese cantidades de consumo positivas (hasta tres decimales).");
                cantidades.merge(l.getInsumoId(), l.getCantidad(), BigDecimal::add);
            }
        if (cantidades.isEmpty())
            throw new IllegalArgumentException("Registre al menos un insumo consumido.");
        Producto producto = productos.findById(form.getProductoId())
                .orElseThrow(() -> new IllegalArgumentException("Producto no registrado."));
        if (!Boolean.TRUE.equals(producto.getActivo()))
            throw new IllegalArgumentException("El producto está inactivo.");
        Produccion produccion = new Produccion();
        produccion.setProducto(producto);
        produccion.setCantidadProducida(form.getCantidadProducida());
        produccion.setFecha(LocalDateTime.now());
        Map<Long, Insumo> seleccionados = new TreeMap<>();
        for (var l : cantidades.entrySet()) {
            if (l.getValue().compareTo(new BigDecimal("999999999.999")) > 0 || l.getValue().scale() > 3)
                throw new IllegalArgumentException("Cantidad de consumo fuera de rango.");
            Insumo insumo = insumos.findById(l.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Insumo no registrado."));
            seleccionados.put(insumo.getId(), insumo);
            ConsumoInsumo d = new ConsumoInsumo();
            d.setInsumo(insumo);
            d.setCantidadUtilizada(l.getValue());
            produccion.agregarConsumo(d);
        }
        Produccion guardada = producciones.saveAndFlush(produccion);
        // La operación completa se revierte si alguno de los consumos excede el
        // inventario.
        for (var l : cantidades.entrySet())
            inventario.moverInsumo(seleccionados.get(l.getKey()), l.getValue(), "SALIDA",
                    "PRODUCCION-" + guardada.getId());
        inventario.moverProducto(producto, form.getCantidadProducida(), "ENTRADA", "PRODUCCION-" + guardada.getId());
        return guardada;
    }

    @Transactional(readOnly = true)
    public List<Produccion> listar() {
        return producciones.findAllByOrderByFechaDesc();
    }
}
