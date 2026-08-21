package com.tecsup.catalogo.pedidos.integration;

import com.tecsup.catalogo.pedidos.exception.CatalogoNoDisponibleException;
import com.tecsup.catalogo.pedidos.exception.ProductoNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class HttpProductoCatalogoClient implements ProductoCatalogoClient {

    private final RestClient restClient;

    public HttpProductoCatalogoClient(
            @Value("${services.productos.url}") String productosUrl) {
        this.restClient = RestClient.create(productosUrl);
    }

    @Override
    public ProductoResumen buscarPorId(Long productoId) {
        try {
            ProductoResumen producto = restClient.get()
                    .uri("/api/productos/{id}", productoId)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (request, response) -> {
                        throw new ProductoNoDisponibleException(
                                "Producto no encontrado con ID: " + productoId);
                    })
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw new CatalogoNoDisponibleException(
                                "El catálogo de productos rechazó la consulta");
                    })
                    .body(ProductoResumen.class);

            if (producto == null) {
                throw new CatalogoNoDisponibleException(
                        "El catálogo de productos devolvió una respuesta vacía");
            }

            return producto;
        } catch (ProductoNoDisponibleException | CatalogoNoDisponibleException exception) {
            throw exception;
        } catch (ResourceAccessException exception) {
            throw new CatalogoNoDisponibleException(
                    "No se pudo conectar con el catálogo de productos");
        }
    }

    @Override
    public void reservarStock(Long productoId, Integer cantidad) {
        ajustarStock(productoId, cantidad, "reservar");
    }

    @Override
    public void liberarStock(Long productoId, Integer cantidad) {
        ajustarStock(productoId, cantidad, "liberar");
    }

    private void ajustarStock(Long productoId, Integer cantidad, String operacion) {
        try {
            restClient.patch()
                    .uri("/api/productos/{id}/stock/{operacion}", productoId, operacion)
                    .body(Map.of("cantidad", cantidad))
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (request, response) -> {
                        throw new ProductoNoDisponibleException(
                                "Producto no encontrado con ID: " + productoId);
                    })
                    .onStatus(status -> status.value() == 409, (request, response) -> {
                        throw new ProductoNoDisponibleException(
                                "No fue posible reservar el stock solicitado");
                    })
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw new CatalogoNoDisponibleException(
                                "El catálogo rechazó el ajuste de stock");
                    })
                    .toBodilessEntity();
        } catch (ProductoNoDisponibleException | CatalogoNoDisponibleException exception) {
            throw exception;
        } catch (ResourceAccessException exception) {
            throw new CatalogoNoDisponibleException(
                    "No se pudo conectar con el catálogo de productos");
        }
    }
}
