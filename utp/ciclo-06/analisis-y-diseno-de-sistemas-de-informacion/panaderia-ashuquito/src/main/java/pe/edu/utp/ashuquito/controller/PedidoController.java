package pe.edu.utp.ashuquito.controller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.utp.ashuquito.dto.*;
import pe.edu.utp.ashuquito.service.PedidoService;
import pe.edu.utp.ashuquito.repository.*;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {
    private final PedidoService servicio;private final ClienteRepository clientes;private final ProductoRepository productos;
    public PedidoController(PedidoService servicio,ClienteRepository clientes,ProductoRepository productos) {
        this.servicio=servicio;this.clientes=clientes;this.productos=productos;
    }
    private void cargar(Model m){m.addAttribute("clientes",clientes.findAllByOrderByNombresAsc());m.addAttribute("productos",productos.findByActivoTrueOrderByNombreAsc());}
    @GetMapping
    public String listar(Model m){m.addAttribute("registros",servicio.listar());return "pedidos/lista";}
    @GetMapping("/nuevo")
    public String nuevo(Model m){OperacionForm f=new OperacionForm();f.getProductos().add(new LineaProductoForm());
        m.addAttribute("form",f);cargar(m);return "pedidos/form";}
    @PostMapping
    public String guardar(@ModelAttribute("form") OperacionForm form,BindingResult errores,Model m){
        if(errores.hasErrors()) {m.addAttribute("error","Revise las cantidades y la fecha de entrega.");cargar(m);return "pedidos/form";}
        try{return "redirect:/pedidos/"+servicio.registrar(form).getId();}
        catch(IllegalArgumentException|ArithmeticException e) {m.addAttribute("error",e.getMessage());
            if(form.getProductos()==null||form.getProductos().isEmpty())form.getProductos().add(new LineaProductoForm());
            cargar(m);return "pedidos/form";}
    }
    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id,Model m){m.addAttribute("pedido",servicio.detalle(id));m.addAttribute("estados",PedidoService.ESTADOS);return "pedidos/detalle";}
    @PostMapping("/{id}/estado")
    public String cambiar(@PathVariable Long id,@RequestParam String estado,RedirectAttributes flash){
        try{servicio.cambiarEstado(id,estado);flash.addFlashAttribute("ok","Estado actualizado.");}
        catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/pedidos/"+id;
    }
}
