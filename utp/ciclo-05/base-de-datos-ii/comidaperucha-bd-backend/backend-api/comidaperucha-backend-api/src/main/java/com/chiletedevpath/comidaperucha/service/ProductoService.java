package com.chiletedevpath.comidaperucha.service;

import com.chiletedevpath.comidaperucha.entity.Producto;
import com.chiletedevpath.comidaperucha.exception.RecursoNoEncontradoException;
import com.chiletedevpath.comidaperucha.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio encargado de manejar la lógica de productos.
 */
@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    /**
     * Retorna todos los productos registrados en la base central.
     */
    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    /**
     * Busca un producto por su ID.
     *
     * Si el producto no existe, lanza una excepción controlada
     * para que GlobalExceptionHandler devuelva un JSON con estado 404.
     */
    public Producto buscarProductoPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el producto con ID: " + id
                ));
    }
}
