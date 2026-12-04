package pe.edu.utp.ashuquito.controller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.ashuquito.service.InventarioService;

@Controller
public class InventarioController {
    private final InventarioService inventario;
    public InventarioController(InventarioService inventario){this.inventario=inventario;}
    @GetMapping("/inventario")
    public String inventario(Model m){m.addAttribute("productos",inventario.listarInventario());m.addAttribute("insumos",inventario.listarInventarioInsumos());return "inventario/index";}
    @GetMapping("/movimientos")
    public String movimientos(Model m){m.addAttribute("productos",inventario.movimientosProductos());m.addAttribute("insumos",inventario.movimientosInsumos());return "inventario/movimientos";}
}
