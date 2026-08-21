package com.tecsup.catalogo.productos.service;

import com.tecsup.catalogo.productos.dto.ProductoRequest;
import com.tecsup.catalogo.productos.entity.Producto;
import com.tecsup.catalogo.productos.exception.RecursoNoEncontradoException;
import com.tecsup.catalogo.productos.exception.StockInsuficienteException;
import com.tecsup.catalogo.productos.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor

public class ProductoService {

    private final ProductoRepository productoRepository;

    public Producto crearProducto(ProductoRequest request) {

        Producto producto = Producto.builder()
                .nombre(request.getNombre().trim())
                .descripcion(request.getDescripcion().trim())
                .precio(request.getPrecio())
                .stock(request.getStock())
                .estado(request.getEstado())
                .fechaCreacion(LocalDateTime.now())
                .build();

        return productoRepository.save(producto);
    }

    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    public Producto buscarPorId(Long id) {

        return productoRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Producto no encontrado con ID: " + id)
                );
    }

    public Producto actualizarProducto(Long id, ProductoRequest request) {

        Producto producto = buscarPorId(id);

        producto.setNombre(request.getNombre().trim());
        producto.setDescripcion(request.getDescripcion().trim());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());
        producto.setEstado(request.getEstado());

        return productoRepository.save(producto);
    }

    public void eliminarProducto(Long id) {

        Producto producto = buscarPorId(id);

        productoRepository.delete(producto);

    }

    @Transactional
    public Producto reservarStock(Long id, Integer cantidad) {
        Producto producto = buscarConBloqueo(id);

        if (!Boolean.TRUE.equals(producto.getEstado())) {
            throw new StockInsuficienteException("El producto está inactivo");
        }

        if (producto.getStock() < cantidad) {
            throw new StockInsuficienteException(
                    "Stock insuficiente. Disponible: " + producto.getStock());
        }

        producto.setStock(producto.getStock() - cantidad);
        return productoRepository.save(producto);
    }

    @Transactional
    public Producto liberarStock(Long id, Integer cantidad) {
        Producto producto = buscarConBloqueo(id);
        producto.setStock(producto.getStock() + cantidad);
        return productoRepository.save(producto);
    }

    private Producto buscarConBloqueo(Long id) {
        return productoRepository.buscarPorIdConBloqueo(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Producto no encontrado con ID: " + id));
    }
}
