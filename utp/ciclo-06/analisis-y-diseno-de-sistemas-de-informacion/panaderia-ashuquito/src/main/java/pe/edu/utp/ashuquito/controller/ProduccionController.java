package pe.edu.utp.ashuquito.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.utp.ashuquito.dto.*;
import pe.edu.utp.ashuquito.repository.*;
import pe.edu.utp.ashuquito.service.ProduccionService;

@Controller
@RequestMapping("/produccion")
public class ProduccionController {
    private final ProduccionService servicio;
    private final ProductoRepository productos;
    private final InsumoRepository insumos;
    private final ConsumoInsumoRepository consumos;

    public ProduccionController(ProduccionService servicio, ProductoRepository productos, InsumoRepository insumos,
            ConsumoInsumoRepository consumos) {
        this.servicio = servicio;
        this.productos = productos;
        this.insumos = insumos;
        this.consumos = consumos;
    }

    private void cargar(Model m) {
        m.addAttribute("productos", productos.findByActivoTrueOrderByNombreAsc());
        m.addAttribute("insumos", insumos.findAllByOrderByNombreAsc());
    }

    @GetMapping
    public String listar(Model m) {
        m.addAttribute("registros", servicio.listar());
        return "produccion/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model m) {
        OperacionForm f = new OperacionForm();
        f.getInsumos().add(new LineaInsumoForm());
        m.addAttribute("form", f);
        cargar(m);
        return "produccion/form";
    }

    @PostMapping
    public String guardar(@ModelAttribute("form") OperacionForm form,
            BindingResult errores, Model m,
            RedirectAttributes flash) {
        if (errores.hasErrors()) {
            m.addAttribute("error", "Revise los valores ingresados antes de guardar.");
            cargar(m);
            return "produccion/form";
        }
        try {
            var p = servicio.registrar(form);
            flash.addFlashAttribute("exito", "Producción #" + p.getId()
                    + " registrada y existencias actualizadas.");
            return "redirect:/produccion";
        } catch (IllegalArgumentException | IllegalStateException | ArithmeticException e) {
            m.addAttribute("error", e.getMessage());
            if (form.getInsumos() == null || form.getInsumos().isEmpty())
                form.getInsumos().add(new LineaInsumoForm());
            cargar(m);
            return "produccion/form";
        }
    }

    @GetMapping("/{id}/consumos")
    public String consumos(@PathVariable Long id, Model m) {
        m.addAttribute("registros", consumos.findByProduccionId(id));
        m.addAttribute("referencia", id);
        return "produccion/consumos";
    }
}
