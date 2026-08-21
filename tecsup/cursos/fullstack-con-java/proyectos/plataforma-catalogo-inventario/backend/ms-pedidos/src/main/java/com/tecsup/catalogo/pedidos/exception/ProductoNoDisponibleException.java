package com.tecsup.catalogo.pedidos.exception;

public class ProductoNoDisponibleException extends RuntimeException {

    public ProductoNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
