package com.chiletedevpath.comidaperucha.dto;

/**
 * DTO para representar los datos de la vista vw_dist_stock_global.
 * No se usa @Entity porque la vista no tiene una clave primaria física.
 */
public record StockGlobalDto(
        String nodo,
        String local,
        Long localId,
        Long productoId,
        String producto,
        String categoria,
        Integer stockActual,
        Integer stockMinimo,
        String estadoStock
) {
}
