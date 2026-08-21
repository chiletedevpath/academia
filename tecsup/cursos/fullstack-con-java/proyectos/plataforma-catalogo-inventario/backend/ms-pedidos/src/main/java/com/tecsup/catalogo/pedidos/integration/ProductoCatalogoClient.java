package com.tecsup.catalogo.pedidos.integration;

public interface ProductoCatalogoClient {

    ProductoResumen buscarPorId(Long productoId);

    void reservarStock(Long productoId, Integer cantidad);

    void liberarStock(Long productoId, Integer cantidad);
}
