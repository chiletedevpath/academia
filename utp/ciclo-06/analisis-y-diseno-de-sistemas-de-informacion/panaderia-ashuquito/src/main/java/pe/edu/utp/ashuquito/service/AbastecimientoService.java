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
public class AbastecimientoService {
    private final AbastecimientoRepository abastecimientos;
    private final ProveedorRepository proveedores;
    private final InsumoRepository insumos;
    private final InventarioService inventario;

    public AbastecimientoService(AbastecimientoRepository abastecimientos, ProveedorRepository proveedores,
            InsumoRepository insumos, InventarioService inventario) {
        this.abastecimientos = abastecimientos;
        this.proveedores = proveedores;
        this.insumos = insumos;
        this.inventario = inventario;
    }

    @Transactional
    public Abastecimiento registrar(OperacionForm form) {
        if (form.getProveedorId() == null)
            throw new IllegalArgumentException("Seleccione un proveedor.");
        SortedMap<Long, LineaInsumoForm> seleccion = new TreeMap<>();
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
                            "La cantidad del abastecimiento debe ser positiva y tener hasta tres decimales.");
                if (l.getCostoUnitario() == null || l.getCostoUnitario().signum() < 0
                        || l.getCostoUnitario().scale() > 2
                        || l.getCostoUnitario().compareTo(new BigDecimal("99999999.99")) > 0)
                    throw new IllegalArgumentException("El costo unitario debe ser válido (hasta dos decimales).");
                if (seleccion.putIfAbsent(l.getInsumoId(), l) != null)
                    throw new IllegalArgumentException("No repita el mismo insumo en un abastecimiento.");
            }
        if (seleccion.isEmpty())
            throw new IllegalArgumentException("Agregue al menos un insumo recibido.");
        Abastecimiento a = new Abastecimiento();
        a.setFecha(LocalDateTime.now());
        a.setProveedor(proveedores.findById(form.getProveedorId())
                .orElseThrow(() -> new IllegalArgumentException("Proveedor no encontrado.")));
        Map<Long, Insumo> seleccionados = new TreeMap<>();
        for (var l : seleccion.entrySet()) {
            Insumo insumo = insumos.findById(l.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Insumo no encontrado."));
            seleccionados.put(l.getKey(), insumo);
            DetalleAbastecimiento d = new DetalleAbastecimiento();
            d.setInsumo(insumo);
            d.setCantidad(l.getValue().getCantidad());
            d.setCostoUnitario(l.getValue().getCostoUnitario());
            a.agregarDetalle(d);
        }
        Abastecimiento guardado = abastecimientos.saveAndFlush(a);
        for (var l : seleccion.entrySet())
            inventario.moverInsumo(seleccionados.get(l.getKey()), l.getValue().getCantidad(), "ENTRADA",
                    "ABASTECIMIENTO-" + guardado.getId());
        return guardado;
    }

    @Transactional(readOnly = true)
    public List<Abastecimiento> listar() {
        return abastecimientos.findAllByOrderByFechaDesc();
    }
}
