package com.tecsup.catalogo.pedidos.service;

import com.tecsup.catalogo.pedidos.entity.EstadoPedido;
import com.tecsup.catalogo.pedidos.entity.Pedido;
import com.tecsup.catalogo.pedidos.exception.TransicionEstadoInvalidaException;
import com.tecsup.catalogo.pedidos.integration.ProductoCatalogoClient;
import com.tecsup.catalogo.pedidos.repository.PedidoRepository;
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
class EstadoPedidoServiceTests {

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
    void confirmarPedidoReservaStock() {
        Pedido pedido = pedido(EstadoPedido.PENDIENTE);
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(pedido)).thenReturn(pedido);

        Pedido actualizado = pedidoService.actualizarEstado(1L, EstadoPedido.CONFIRMADO);

        verify(productoCatalogoClient).reservarStock(10L, 3);
        assertEquals(EstadoPedido.CONFIRMADO, actualizado.getEstado());
    }

    @Test
    void cancelarPedidoConfirmadoLiberaStock() {
        Pedido pedido = pedido(EstadoPedido.CONFIRMADO);
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(pedido)).thenReturn(pedido);

        pedidoService.actualizarEstado(1L, EstadoPedido.CANCELADO);

        verify(productoCatalogoClient).liberarStock(10L, 3);
    }

    @Test
    void cancelarPedidoPendienteNoModificaStock() {
        Pedido pedido = pedido(EstadoPedido.PENDIENTE);
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(pedido)).thenReturn(pedido);

        pedidoService.actualizarEstado(1L, EstadoPedido.CANCELADO);

        verify(productoCatalogoClient, never()).liberarStock(10L, 3);
    }

    @Test
    void impideSaltarDePendienteAEntregado() {
        Pedido pedido = pedido(EstadoPedido.PENDIENTE);
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));

        assertThrows(TransicionEstadoInvalidaException.class,
                () -> pedidoService.actualizarEstado(1L, EstadoPedido.ENTREGADO));

        verify(pedidoRepository, never()).save(pedido);
    }

    private Pedido pedido(EstadoPedido estado) {
        return Pedido.builder()
                .id(1L)
                .productoId(10L)
                .cantidad(3)
                .estado(estado)
                .build();
    }
}
