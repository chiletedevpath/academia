package pe.edu.utp.ashuquito.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.utp.ashuquito.dto.*;
import pe.edu.utp.ashuquito.repository.*;
import pe.edu.utp.ashuquito.service.AbastecimientoService;

@Controller
@RequestMapping("/abastecimientos")
public class AbastecimientoController {
    private final AbastecimientoService servicio;
    private final ProveedorRepository proveedores;
    private final InsumoRepository insumos;
    private final DetalleAbastecimientoRepository detalles;

    public AbastecimientoController(AbastecimientoService servicio, ProveedorRepository proveedores,
            InsumoRepository insumos,
            DetalleAbastecimientoRepository detalles) {
        this.servicio = servicio;
        this.proveedores = proveedores;
        this.insumos = insumos;
        this.detalles = detalles;
    }

    private void cargar(Model m) {
        m.addAttribute("proveedores", proveedores.findAllByOrderByNombreAsc());
        m.addAttribute("insumos", insumos.findAllByOrderByNombreAsc());
    }

    @GetMapping
    public String listar(Model m) {
        m.addAttribute("registros", servicio.listar());
        return "abastecimientos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model m) {
        OperacionForm f = new OperacionForm();
        f.getInsumos().add(new LineaInsumoForm());
        m.addAttribute("form", f);
        cargar(m);
        return "abastecimientos/form";
    }

    @PostMapping
    public String guardar(@ModelAttribute("form") OperacionForm form,
            BindingResult errores, Model m,
            RedirectAttributes flash) {
        if (errores.hasErrors()) {
            m.addAttribute("error", "Revise cantidades y costos del abastecimiento.");
            cargar(m);
            return "abastecimientos/form";
        }
        try {
            var a = servicio.registrar(form);
            flash.addFlashAttribute("exito", "Abastecimiento #" + a.getId()
                    + " registrado y existencias actualizadas.");
            return "redirect:/abastecimientos";
        } catch (IllegalArgumentException | IllegalStateException | ArithmeticException e) {
            m.addAttribute("error", e.getMessage());
            if (form.getInsumos() == null || form.getInsumos().isEmpty())
                form.getInsumos().add(new LineaInsumoForm());
            cargar(m);
            return "abastecimientos/form";
        }
    }

    @GetMapping("/{id}/detalles")
    public String detalles(@PathVariable Long id, Model m) {
        m.addAttribute("registros", detalles.findByAbastecimientoId(id));
        m.addAttribute("referencia", id);
        return "abastecimientos/detalles";
    }
}
