package com.tecsup.catalogo.pedidos.service;

import com.tecsup.catalogo.pedidos.dto.PedidoRequest;
import com.tecsup.catalogo.pedidos.entity.Pedido;
import com.tecsup.catalogo.pedidos.entity.EstadoPedido;
import com.tecsup.catalogo.pedidos.exception.ProductoNoDisponibleException;
import com.tecsup.catalogo.pedidos.integration.ProductoCatalogoClient;
import com.tecsup.catalogo.pedidos.integration.ProductoResumen;
import com.tecsup.catalogo.pedidos.repository.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTests {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProductoCatalogoClient productoCatalogoClient;

    private PedidoService pedidoService;

    @BeforeEach
    void configurar() {
        pedidoService = new PedidoService(pedidoRepository, productoCatalogoClient);
    }

    @Test
    void creaPedidoConDatosOficialesDelCatalogo() {
        PedidoRequest request = crearRequest(1L, 2);
        ProductoResumen producto = new ProductoResumen(
                1L, "Teclado mecánico", new BigDecimal("159.90"), 8, true);

        when(productoCatalogoClient.buscarPorId(1L)).thenReturn(producto);
        when(pedidoRepository.save(any(Pedido.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        pedidoService.crearPedido(request);

        ArgumentCaptor<Pedido> captor = ArgumentCaptor.forClass(Pedido.class);
        verify(pedidoRepository).save(captor.capture());
        Pedido guardado = captor.getValue();

        assertEquals("Teclado mecánico", guardado.getNombreProducto());
        assertEquals(new BigDecimal("159.90"), guardado.getPrecioUnitario());
        assertEquals(new BigDecimal("319.80"), guardado.getTotal());
        assertEquals(EstadoPedido.PENDIENTE, guardado.getEstado());
    }

    @Test
    void rechazaPedidoCuandoElStockEsInsuficiente() {
        PedidoRequest request = crearRequest(1L, 5);
        when(productoCatalogoClient.buscarPorId(1L)).thenReturn(
                new ProductoResumen(1L, "Mouse", new BigDecimal("30.00"), 2, true));

        ProductoNoDisponibleException exception = assertThrows(
                ProductoNoDisponibleException.class,
                () -> pedidoService.crearPedido(request));

        assertEquals("Stock insuficiente. Disponible: 2", exception.getMessage());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void rechazaPedidoCuandoElProductoEstaInactivo() {
        PedidoRequest request = crearRequest(1L, 1);
        when(productoCatalogoClient.buscarPorId(1L)).thenReturn(
                new ProductoResumen(1L, "Mouse", new BigDecimal("30.00"), 10, false));

        assertThrows(
                ProductoNoDisponibleException.class,
                () -> pedidoService.crearPedido(request));

        verify(pedidoRepository, never()).save(any());
    }

    private PedidoRequest crearRequest(Long productoId, int cantidad) {
        PedidoRequest request = new PedidoRequest();
        request.setCliente("Ana Torres");
        request.setCorreoCliente("ANA@EXAMPLE.COM");
        request.setProductoId(productoId);
        request.setCantidad(cantidad);
        return request;
    }
}
