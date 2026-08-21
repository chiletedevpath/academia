package com.chiletedevpath.comidaperucha.dto;

import java.math.BigDecimal;

/**
 * DTO para representar los datos de la vista vw_dist_resumen_pagos_global.
 */
public record ResumenPagoDto(
        String nodo,
        String local,
        Long localId,
        String metodoPago,
        String estadoPago,
        Long cantidadPagos,
        BigDecimal montoTotal
) {
}
