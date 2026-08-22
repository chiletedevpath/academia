package com.chiletedevpath.comidaperucha.service;

import com.chiletedevpath.comidaperucha.entity.Producto;
import com.chiletedevpath.comidaperucha.exception.RecursoNoEncontradoException;
import com.chiletedevpath.comidaperucha.repository.ProductoRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProductoServiceTests {

    private final ProductoRepository repository = mock(ProductoRepository.class);
    private final ProductoService service = new ProductoService(repository);

    @Test
    void listaLosProductosDelRepositorio() {
        Producto producto = producto(1L, "Ají de gallina");
        when(repository.findAll()).thenReturn(List.of(producto));

        List<Producto> resultado = service.listarProductos();

        assertEquals(1, resultado.size());
        assertEquals("Ají de gallina", resultado.get(0).getNombre());
    }

    @Test
    void obtieneUnProductoExistente() {
        Producto producto = producto(7L, "Causa limeña");
        when(repository.findById(7L)).thenReturn(Optional.of(producto));

        Producto resultado = service.buscarProductoPorId(7L);

        assertEquals(7L, resultado.getProductoId());
    }

    @Test
    void rechazaUnProductoInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> service.buscarProductoPorId(99L));
    }

    private Producto producto(Long id, String nombre) {
        Producto producto = new Producto();
        producto.setProductoId(id);
        producto.setNombre(nombre);
        producto.setEstado(true);
        return producto;
    }
}
