package com.tecsup.catalogo.productos.service;

import com.tecsup.catalogo.productos.entity.Producto;
import com.tecsup.catalogo.productos.exception.StockInsuficienteException;
import com.tecsup.catalogo.productos.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoStockServiceTests {

    @Mock
    private ProductoRepository productoRepository;

    private ProductoService productoService;

    @BeforeEach
    void configurar() {
        productoService = new ProductoService(productoRepository);
    }

    @Test
    void reservaStockDisponible() {
        Producto producto = productoConStock(8);
        when(productoRepository.buscarPorIdConBloqueo(1L))
                .thenReturn(Optional.of(producto));
        when(productoRepository.save(producto)).thenReturn(producto);

        Producto actualizado = productoService.reservarStock(1L, 3);

        assertEquals(5, actualizado.getStock());
        verify(productoRepository).save(producto);
    }

    @Test
    void rechazaReservaSuperiorAlStock() {
        Producto producto = productoConStock(2);
        when(productoRepository.buscarPorIdConBloqueo(1L))
                .thenReturn(Optional.of(producto));

        assertThrows(StockInsuficienteException.class,
                () -> productoService.reservarStock(1L, 3));

        verify(productoRepository, never()).save(producto);
    }

    @Test
    void reponeStockAlLiberar() {
        Producto producto = productoConStock(2);
        when(productoRepository.buscarPorIdConBloqueo(1L))
                .thenReturn(Optional.of(producto));
        when(productoRepository.save(producto)).thenReturn(producto);

        Producto actualizado = productoService.liberarStock(1L, 3);

        assertEquals(5, actualizado.getStock());
    }

    private Producto productoConStock(int stock) {
        return Producto.builder()
                .id(1L)
                .stock(stock)
                .estado(true)
                .build();
    }
}
