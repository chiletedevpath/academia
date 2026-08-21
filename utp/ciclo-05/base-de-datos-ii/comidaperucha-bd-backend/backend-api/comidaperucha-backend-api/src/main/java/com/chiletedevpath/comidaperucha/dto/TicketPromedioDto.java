package com.chiletedevpath.comidaperucha.dto;

import java.math.BigDecimal;

/**
 * DTO para representar los datos de la vista vw_dist_ticket_promedio_global.
 */
public record TicketPromedioDto(
        String nodo,
        String local,
        Long localId,
        Long cantidadPedidosValidos,
        BigDecimal totalVendido,
        BigDecimal ticketPromedio
) {
}
