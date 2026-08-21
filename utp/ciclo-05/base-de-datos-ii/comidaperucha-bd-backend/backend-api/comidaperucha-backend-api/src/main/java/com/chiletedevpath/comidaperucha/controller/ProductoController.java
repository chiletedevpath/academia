package com.chiletedevpath.comidaperucha.controller;

import com.chiletedevpath.comidaperucha.entity.Producto;
import com.chiletedevpath.comidaperucha.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para exponer productos de la base central.
 */
@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    /**
     * Endpoint:
     * GET http://localhost:8080/api/productos
     */
    @GetMapping
    public List<Producto> listarProductos() {
        return productoService.listarProductos();
    }

    /**
     * Endpoint:
     * GET http://localhost:8080/api/productos/{id}
     */
    @GetMapping("/{id}")
    public Producto buscarProductoPorId(@PathVariable Long id) {
        return productoService.buscarProductoPorId(id);
    }
}
