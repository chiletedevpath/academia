package com.tecsup.catalogo.productos.controller;

import com.tecsup.catalogo.productos.dto.ProductoRequest;
import com.tecsup.catalogo.productos.dto.AjusteStockRequest;
import com.tecsup.catalogo.productos.entity.Producto;
import com.tecsup.catalogo.productos.service.ProductoService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;

@CrossOrigin(origins = "${app.cors.allowed-origin}")
@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {
    private final ProductoService productoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto crearProducto(@Valid @RequestBody ProductoRequest request) {
        return productoService.crearProducto(request);
    }

    @GetMapping
    public List<Producto> listarProductos() {
        return productoService.listarProductos();
    }

    @GetMapping("/{id}")
    public Producto buscarPorId(@PathVariable Long id) {
        return productoService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public Producto actualizarProducto(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequest request
    ) {
        return productoService.actualizarProducto(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarProducto(@PathVariable Long id) {
        productoService.eliminarProducto(id);
    }

    @PatchMapping("/{id}/stock/reservar")
    public Producto reservarStock(
            @PathVariable Long id,
            @Valid @RequestBody AjusteStockRequest request) {
        return productoService.reservarStock(id, request.cantidad());
    }

    @PatchMapping("/{id}/stock/liberar")
    public Producto liberarStock(
            @PathVariable Long id,
            @Valid @RequestBody AjusteStockRequest request) {
        return productoService.liberarStock(id, request.cantidad());
    }
}
