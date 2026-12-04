package pe.edu.utp.ashuquito.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.ashuquito.dto.LineaProductoForm;
import pe.edu.utp.ashuquito.dto.OperacionForm;
import pe.edu.utp.ashuquito.model.Venta;
import pe.edu.utp.ashuquito.repository.ProductoRepository;
import pe.edu.utp.ashuquito.service.InventarioService;
import pe.edu.utp.ashuquito.service.VentaService;

@Controller
@RequestMapping("/ventas")
public class VentaController {
    private final VentaService servicio;
    private final ProductoRepository productos;
    private final InventarioService inventario;

    public VentaController(VentaService servicio, ProductoRepository productos, InventarioService inventario) {
        this.servicio = servicio;
        this.productos = productos;
        this.inventario = inventario;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("ventas", servicio.listar());
        return "ventas/lista";
    }

    private void cargar(Model m) {
        m.addAttribute("productos", productos.findByActivoTrueOrderByNombreAsc());
        m.addAttribute("inventario", inventario.listarInventario());
    }

    @GetMapping("/nueva")
    public String nueva(Model m) {
        OperacionForm form = new OperacionForm();
        form.getProductos().add(new LineaProductoForm());
        m.addAttribute("form", form);
        cargar(m);
        return "ventas/form";
    }

    @PostMapping
    public String guardar(@ModelAttribute("form") OperacionForm form, BindingResult errores, Model m) {
        if (errores.hasErrors()) {
            m.addAttribute("error", "Corrija los valores numéricos del formulario antes de continuar.");
            cargar(m);
            return "ventas/form";
        }
        try {
            Venta venta = servicio.registrarVenta(form.getProductos());
            return "redirect:/ventas/" + venta.getId();
        } catch (IllegalArgumentException | IllegalStateException | ArithmeticException e) {
            m.addAttribute("error", e.getMessage());
            if (form.getProductos() == null || form.getProductos().isEmpty())
                form.getProductos().add(new LineaProductoForm());
            cargar(m);
            return "ventas/form";
        }
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model m) {
        m.addAttribute("venta", servicio.buscarPorId(id));
        return "ventas/exito";
    }
}
