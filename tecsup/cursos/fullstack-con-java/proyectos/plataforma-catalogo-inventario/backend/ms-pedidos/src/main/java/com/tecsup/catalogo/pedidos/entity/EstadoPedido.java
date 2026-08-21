package com.tecsup.catalogo.pedidos.entity;

import java.util.EnumSet;
import java.util.Set;

public enum EstadoPedido {
    PENDIENTE,
    CONFIRMADO,
    EN_PREPARACION,
    ENTREGADO,
    CANCELADO;

    public boolean puedeCambiarA(EstadoPedido destino) {
        return switch (this) {
            case PENDIENTE -> EnumSet.of(CONFIRMADO, CANCELADO).contains(destino);
            case CONFIRMADO -> EnumSet.of(EN_PREPARACION, CANCELADO).contains(destino);
            case EN_PREPARACION -> EnumSet.of(ENTREGADO, CANCELADO).contains(destino);
            case ENTREGADO, CANCELADO -> false;
        };
    }

    public boolean permiteEliminacion() {
        return Set.of(PENDIENTE, CANCELADO).contains(this);
    }
}
