package com.tecsup.catalogo.pedidos.integration;

import java.math.BigDecimal;

public record ProductoResumen(
        Long id,
        String nombre,
        BigDecimal precio,
        Integer stock,
        Boolean estado
) {
}
