package com.tecsup.catalogo.pedidos.dto;

import com.tecsup.catalogo.pedidos.entity.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record EstadoPedidoRequest(
        @NotNull(message = "El estado es obligatorio")
        EstadoPedido estado
) {
}
