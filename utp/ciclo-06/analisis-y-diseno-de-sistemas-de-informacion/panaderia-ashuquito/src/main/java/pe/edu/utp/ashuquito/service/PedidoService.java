package pe.edu.utp.ashuquito.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.ashuquito.model.*;
import pe.edu.utp.ashuquito.dto.*;
import pe.edu.utp.ashuquito.repository.*;
import java.time.*;
import java.util.*;

@Service
public class PedidoService {
    public static final List<String> ESTADOS=List.of("PENDIENTE","EN_PREPARACION","LISTO","ENTREGADO","CANCELADO");
    private final PedidoRepository pedidos;
    private final ClienteRepository clientes;
    private final ProductoRepository productos;
    public PedidoService(PedidoRepository pedidos,ClienteRepository clientes,ProductoRepository productos) {
        this.pedidos=pedidos;this.clientes=clientes;this.productos=productos;
    }
    @Transactional
    public Pedido registrar(OperacionForm form) {
        if(form.getClienteId()==null) throw new IllegalArgumentException("Seleccione un cliente.");
        if(form.getFechaEntrega()==null || form.getFechaEntrega().isBefore(LocalDate.now()))
            throw new IllegalArgumentException("La fecha de entrega no puede ser anterior a hoy.");
        SortedMap<Long,Integer> cantidades=new TreeMap<>();
        if(form.getProductos()!=null) for(LineaProductoForm l:form.getProductos()) {
            if(l==null) continue;
            if(l.getProductoId()==null) { if(l.getCantidad()!=null) throw new IllegalArgumentException("Seleccione el producto para la cantidad ingresada."); continue; }
            if(l.getCantidad()==null || l.getCantidad()<=0) throw new IllegalArgumentException("Ingrese cantidades positivas.");
            cantidades.merge(l.getProductoId(),l.getCantidad(),Math::addExact);
        }
        if(cantidades.isEmpty()) throw new IllegalArgumentException("Seleccione al menos un producto.");
        Pedido p=new Pedido();p.setCliente(clientes.findById(form.getClienteId()).orElseThrow(()->new IllegalArgumentException("Cliente no encontrado.")));
        p.setFechaPedido(LocalDateTime.now());p.setFechaEntrega(form.getFechaEntrega());p.setEstado("PENDIENTE");
        for(var l:cantidades.entrySet()) {
            Producto producto=productos.findById(l.getKey()).orElseThrow(()->new IllegalArgumentException("Producto no encontrado."));
            if(!Boolean.TRUE.equals(producto.getActivo())) throw new IllegalArgumentException("Producto inactivo: "+producto.getNombre());
            DetallePedido d=new DetallePedido();d.setProducto(producto);d.setCantidad(l.getValue());p.agregarDetalle(d);
        }
        return pedidos.save(p);
    }
    @Transactional
    public void cambiarEstado(Long id,String nuevo) {
        if(!ESTADOS.contains(nuevo)) throw new IllegalArgumentException("Estado inválido.");
        Pedido p=pedidos.findById(id).orElseThrow(()->new IllegalArgumentException("Pedido no encontrado."));
        String actual=p.getEstado();
        if(actual.equals(nuevo)) return;
        boolean valido=switch(actual) {
            case "PENDIENTE" -> nuevo.equals("EN_PREPARACION")||nuevo.equals("CANCELADO");
            case "EN_PREPARACION" -> nuevo.equals("LISTO")||nuevo.equals("CANCELADO");
            case "LISTO" -> nuevo.equals("ENTREGADO")||nuevo.equals("CANCELADO");
            default -> false;
        };
        if(!valido) throw new IllegalArgumentException("Transición de estado no permitida: "+actual+" → "+nuevo);
        p.setEstado(nuevo);pedidos.save(p);
        // Un pedido no descuenta stock; esa acción corresponde a Registrar venta.
    }
    @Transactional(readOnly=true)
    public List<Pedido> listar() { return pedidos.findAllByOrderByFechaPedidoDesc(); }
    @Transactional(readOnly=true)
    public Pedido detalle(Long id) { return pedidos.findWithDetallesById(id).orElseThrow(()->new IllegalArgumentException("Pedido no encontrado.")); }
}
