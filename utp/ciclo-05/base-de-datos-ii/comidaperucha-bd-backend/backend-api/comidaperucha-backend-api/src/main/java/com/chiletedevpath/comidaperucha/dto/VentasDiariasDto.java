package com.chiletedevpath.comidaperucha.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO para representar los datos de la vista vw_dist_ventas_diarias_global.
 *
 * No se usa @Entity porque la vista no tiene una clave primaria física.
 */
public record VentasDiariasDto(
        String nodo,
        String local,
        Long localId,
        LocalDate fechaVenta,
        Long cantidadPedidos,
        BigDecimal totalVentas,
        BigDecimal ticketPromedio
) {
}
