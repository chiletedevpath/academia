package com.chiletedevpath.comidaperucha.dto;

import java.math.BigDecimal;

/**
 * DTO para representar los datos de la vista vw_dist_productos_mas_vendidos_global.
 */
public record ProductoMasVendidoDto(
        String nodo,
        String local,
        Long localId,
        Long productoId,
        String producto,
        String categoria,
        Long cantidadVendida,
        BigDecimal totalGenerado
) {
}
