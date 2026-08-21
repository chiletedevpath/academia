package com.tecsup.catalogo.pedidos.service;

import com.tecsup.catalogo.pedidos.dto.PedidoRequest;
import com.tecsup.catalogo.pedidos.entity.Pedido;
import com.tecsup.catalogo.pedidos.entity.EstadoPedido;
import com.tecsup.catalogo.pedidos.exception.PedidoNotFoundException;
import com.tecsup.catalogo.pedidos.exception.ProductoNoDisponibleException;
import com.tecsup.catalogo.pedidos.exception.TransicionEstadoInvalidaException;
import com.tecsup.catalogo.pedidos.integration.ProductoCatalogoClient;
import com.tecsup.catalogo.pedidos.integration.ProductoResumen;
import com.tecsup.catalogo.pedidos.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoCatalogoClient productoCatalogoClient;

    public Pedido crearPedido(PedidoRequest request) {

        ProductoResumen producto = productoCatalogoClient.buscarPorId(request.getProductoId());

        if (!Boolean.TRUE.equals(producto.estado())) {
            throw new ProductoNoDisponibleException("El producto seleccionado está inactivo");
        }

        if (producto.stock() < request.getCantidad()) {
            throw new ProductoNoDisponibleException(
                    "Stock insuficiente. Disponible: " + producto.stock());
        }

        BigDecimal total = producto.precio()
                .multiply(BigDecimal.valueOf(request.getCantidad()));

        Pedido pedido = Pedido.builder()
                .cliente(request.getCliente().trim())
                .correoCliente(request.getCorreoCliente().trim().toLowerCase())
                .productoId(request.getProductoId())
                .nombreProducto(producto.nombre())
                .cantidad(request.getCantidad())
                .precioUnitario(producto.precio())
                .total(total)
                .estado(EstadoPedido.PENDIENTE)
                .fechaPedido(LocalDateTime.now())
                .build();

        return pedidoRepository.save(pedido);
    }

    public List<Pedido> listarPedidos() {
        return pedidoRepository.findAll();
    }

    public Pedido obtenerPedidoPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() ->
                        new PedidoNotFoundException(
                                "Pedido no encontrado con ID: " + id));
    }

    public void eliminarPedido(Long id) {

        Pedido pedido = obtenerPedidoPorId(id);

        if (!pedido.getEstado().permiteEliminacion()) {
            throw new TransicionEstadoInvalidaException(
                    "Solo se pueden eliminar pedidos pendientes o cancelados");
        }

        pedidoRepository.delete(pedido);
    }

    public Pedido actualizarEstado(Long id, EstadoPedido nuevoEstado) {

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() ->
                        new PedidoNotFoundException(
                                "Pedido no encontrado con ID: " + id));

        EstadoPedido estadoActual = pedido.getEstado();

        if (!estadoActual.puedeCambiarA(nuevoEstado)) {
            throw new TransicionEstadoInvalidaException(
                    "No se puede cambiar un pedido de " + estadoActual + " a " + nuevoEstado);
        }

        if (nuevoEstado == EstadoPedido.CONFIRMADO) {
            productoCatalogoClient.reservarStock(
                    pedido.getProductoId(), pedido.getCantidad());
        }

        if (nuevoEstado == EstadoPedido.CANCELADO
                && estadoActual != EstadoPedido.PENDIENTE) {
            productoCatalogoClient.liberarStock(
                    pedido.getProductoId(), pedido.getCantidad());
        }

        pedido.setEstado(nuevoEstado);

        return pedidoRepository.save(pedido);
    }
}
