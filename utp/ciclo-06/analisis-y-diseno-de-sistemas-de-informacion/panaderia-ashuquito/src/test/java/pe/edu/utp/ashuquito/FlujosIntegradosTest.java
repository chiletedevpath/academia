package pe.edu.utp.ashuquito;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.utp.ashuquito.dto.*;
import pe.edu.utp.ashuquito.model.*;
import pe.edu.utp.ashuquito.repository.*;
import pe.edu.utp.ashuquito.service.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class FlujosIntegradosTest {
    @Autowired CatalogoService catalogos;
    @Autowired InventarioProductoRepository stockProductos;
    @Autowired InventarioInsumoRepository stockInsumos;
    @Autowired VentaRepository ventas;
    @Autowired ProduccionRepository producciones;
    @Autowired VentaService ventaService;
    @Autowired ProduccionService produccionService;
    @Autowired AbastecimientoService abastecimientoService;
    @Autowired PedidoService pedidoService;

    private static LineaInsumoForm insumo(Long id,String cantidad,String costo) {
        LineaInsumoForm l=new LineaInsumoForm();l.setInsumoId(id);l.setCantidad(new BigDecimal(cantidad));
        if(costo!=null)l.setCostoUnitario(new BigDecimal(costo));return l;
    }
    private static LineaProductoForm producto(Long id,int cantidad) {
        LineaProductoForm l=new LineaProductoForm();l.setProductoId(id);l.setCantidad(cantidad);return l;
    }

    @Test
    void flujoDeAbastecimientoProduccionVentaYPedido() {
        Producto p=catalogos.guardarProducto(null,"Pan de prueba", "Producto de integración",new BigDecimal("1.50"),true);
        Insumo harina=catalogos.guardarInsumo(null,"Harina de prueba","kg");
        Proveedor proveedor=catalogos.guardarProveedor(null,"Proveedor prueba", "912345678");
        Cliente cliente=catalogos.guardarCliente(null,"Ana","Prueba","955555555");
        OperacionForm abastecimiento=new OperacionForm();
        abastecimiento.setProveedorId(proveedor.getId());
        abastecimiento.setInsumos(List.of(insumo(harina.getId(),"10.000","4.00")));
        abastecimientoService.registrar(abastecimiento);
        assertEquals(0,stockInsumos.findByInsumoId(harina.getId()).orElseThrow().getCantidadDisponible().compareTo(new BigDecimal("10.000")));

        OperacionForm produccion=new OperacionForm();produccion.setProductoId(p.getId());produccion.setCantidadProducida(20);
        produccion.setInsumos(List.of(insumo(harina.getId(),"2.500",null)));
        produccionService.registrar(produccion);
        assertEquals(20,stockProductos.findByProductoId(p.getId()).orElseThrow().getCantidadDisponible().intValue());
        assertEquals(0,stockInsumos.findByInsumoId(harina.getId()).orElseThrow().getCantidadDisponible().compareTo(new BigDecimal("7.500")));

        Venta venta=ventaService.registrarVenta(List.of(producto(p.getId(),3)));
        assertEquals(0,venta.getTotal().compareTo(new BigDecimal("4.50")));
        assertEquals(17,stockProductos.findByProductoId(p.getId()).orElseThrow().getCantidadDisponible().intValue());
        assertEquals(1,ventaService.buscarPorId(venta.getId()).getDetalles().size());

        OperacionForm pedido=new OperacionForm();pedido.setClienteId(cliente.getId());
        pedido.setFechaEntrega(LocalDate.now().plusDays(2));pedido.setProductos(List.of(producto(p.getId(),4)));
        Pedido guardado=pedidoService.registrar(pedido);
        pedidoService.cambiarEstado(guardado.getId(),"EN_PREPARACION");
        pedidoService.cambiarEstado(guardado.getId(),"LISTO");
        assertEquals("LISTO",pedidoService.detalle(guardado.getId()).getEstado());
        assertEquals(17,stockProductos.findByProductoId(p.getId()).orElseThrow().getCantidadDisponible().intValue());
    }

    @Test
    void ventaInsuficienteRevierteOperacion() {
        Producto p=catalogos.guardarProducto(null,"Producto sin stock",null,new BigDecimal("2.00"),true);
        long antes=ventas.count();
        assertThrows(IllegalStateException.class,()->ventaService.registrarVenta(List.of(producto(p.getId(),2))));
        assertEquals(antes,ventas.count());
        assertEquals(0,stockProductos.findByProductoId(p.getId()).orElseThrow().getCantidadDisponible().intValue());
    }

    @Test
    void produccionInsuficienteRevierteOperacion() {
        Producto p=catalogos.guardarProducto(null,"Produccion sin insumos",null,new BigDecimal("1.00"),true);
        Insumo i=catalogos.guardarInsumo(null,"Insumo sin stock","kg");
        long antes=producciones.count();
        OperacionForm form=new OperacionForm();form.setProductoId(p.getId());form.setCantidadProducida(12);
        form.setInsumos(List.of(insumo(i.getId(),"1.000",null)));
        assertThrows(IllegalStateException.class,()->produccionService.registrar(form));
        assertEquals(antes,producciones.count());
        assertEquals(0,stockProductos.findByProductoId(p.getId()).orElseThrow().getCantidadDisponible().intValue());
    }
}
