package pe.edu.utp.ashuquito.controller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pe.edu.utp.ashuquito.repository.*;

@Controller
public class InicioController {
    private final ProductoRepository productos;
    private final InsumoRepository insumos;
    private final VentaRepository ventas;
    private final PedidoRepository pedidos;
    private final InventarioProductoRepository stockProductos;
    private final InventarioInsumoRepository stockInsumos;
    public InicioController(ProductoRepository productos,InsumoRepository insumos,VentaRepository ventas,
                            PedidoRepository pedidos,InventarioProductoRepository stockProductos,
                            InventarioInsumoRepository stockInsumos) {
        this.productos=productos;this.insumos=insumos;this.ventas=ventas;this.pedidos=pedidos;
        this.stockProductos=stockProductos;this.stockInsumos=stockInsumos;
    }
    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("numeroProductos",productos.count());
        model.addAttribute("numeroInsumos",insumos.count());
        model.addAttribute("numeroVentas",ventas.count());
        model.addAttribute("numeroPedidos",pedidos.count());
        model.addAttribute("alertasProductos",stockProductos.findAll().stream().filter(x->x.getCantidadDisponible()<=10).toList());
        model.addAttribute("alertasInsumos",stockInsumos.findAll().stream().filter(x->x.getCantidadDisponible().compareTo(new java.math.BigDecimal("5"))<=0).toList());
        return "inicio";
    }
}
