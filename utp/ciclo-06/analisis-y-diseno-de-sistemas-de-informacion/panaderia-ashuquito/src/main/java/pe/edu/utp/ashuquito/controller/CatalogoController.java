package pe.edu.utp.ashuquito.controller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.utp.ashuquito.service.CatalogoService;
import pe.edu.utp.ashuquito.repository.*;
import java.math.BigDecimal;

@Controller
public class CatalogoController {
    private final CatalogoService servicio;
    private final ProductoRepository productos;
    private final InsumoRepository insumos;
    private final ClienteRepository clientes;
    private final ProveedorRepository proveedores;
    private final InventarioProductoRepository stockProductos;
    private final InventarioInsumoRepository stockInsumos;
    public CatalogoController(CatalogoService servicio,ProductoRepository productos,InsumoRepository insumos,
            ClienteRepository clientes,ProveedorRepository proveedores,InventarioProductoRepository stockProductos,
            InventarioInsumoRepository stockInsumos) {
        this.servicio=servicio;this.productos=productos;this.insumos=insumos;this.clientes=clientes;
        this.proveedores=proveedores;this.stockProductos=stockProductos;this.stockInsumos=stockInsumos;
    }
    @GetMapping("/productos")
    public String productos(@RequestParam(required=false) Long editar,Model m) {
        m.addAttribute("registros",productos.findAll());m.addAttribute("inventario",stockProductos.findAll());
        m.addAttribute("stocks",stockProductos.findAll().stream().collect(java.util.stream.Collectors.toMap(i->i.getProducto().getId(),i->i.getCantidadDisponible())));
        m.addAttribute("edit",editar==null?null:productos.findById(editar).orElse(null));return "catalogos/productos";
    }
    @PostMapping("/productos")
    public String guardarProducto(@RequestParam(required=false) Long id,@RequestParam String nombre,
       @RequestParam(required=false) String descripcion,@RequestParam BigDecimal precioVenta,
       @RequestParam(defaultValue="false") boolean activo,RedirectAttributes flash) {
        try { servicio.guardarProducto(id,nombre,descripcion,precioVenta,activo);flash.addFlashAttribute("ok","Producto guardado correctamente."); }
        catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/productos";
    }
    @GetMapping("/insumos")
    public String insumos(@RequestParam(required=false) Long editar,Model m) {
        m.addAttribute("registros",insumos.findAllByOrderByNombreAsc());m.addAttribute("inventario",stockInsumos.findAll());
        m.addAttribute("stocks",stockInsumos.findAll().stream().collect(java.util.stream.Collectors.toMap(i->i.getInsumo().getId(),i->i.getCantidadDisponible())));
        m.addAttribute("edit",editar==null?null:insumos.findById(editar).orElse(null));return "catalogos/insumos";
    }
    @PostMapping("/insumos")
    public String guardarInsumo(@RequestParam(required=false) Long id,@RequestParam String nombre,
       @RequestParam String unidadMedida,RedirectAttributes flash) {
        try {servicio.guardarInsumo(id,nombre,unidadMedida);flash.addFlashAttribute("ok","Insumo guardado correctamente.");}
        catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/insumos";
    }
    @GetMapping("/clientes")
    public String clientes(@RequestParam(required=false) Long editar,Model m) {
        m.addAttribute("registros",clientes.findAllByOrderByNombresAsc());
        m.addAttribute("edit",editar==null?null:clientes.findById(editar).orElse(null));return "catalogos/clientes";
    }
    @PostMapping("/clientes")
    public String guardarCliente(@RequestParam(required=false) Long id,@RequestParam String nombres,
       @RequestParam String apellidos,@RequestParam(required=false) String telefono,RedirectAttributes flash) {
        try {servicio.guardarCliente(id,nombres,apellidos,telefono);flash.addFlashAttribute("ok","Cliente guardado correctamente.");}
        catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/clientes";
    }
    @GetMapping("/proveedores")
    public String proveedores(@RequestParam(required=false) Long editar,Model m) {
        m.addAttribute("registros",proveedores.findAllByOrderByNombreAsc());
        m.addAttribute("edit",editar==null?null:proveedores.findById(editar).orElse(null));return "catalogos/proveedores";
    }
    @PostMapping("/proveedores")
    public String guardarProveedor(@RequestParam(required=false) Long id,@RequestParam String nombre,
       @RequestParam(required=false) String telefono,RedirectAttributes flash) {
        try {servicio.guardarProveedor(id,nombre,telefono);flash.addFlashAttribute("ok","Proveedor guardado correctamente.");}
        catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/proveedores";
    }
}
