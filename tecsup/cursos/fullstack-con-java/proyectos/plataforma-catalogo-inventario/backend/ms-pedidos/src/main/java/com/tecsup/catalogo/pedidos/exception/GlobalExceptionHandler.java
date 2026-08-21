package com.tecsup.catalogo.pedidos.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductoNoDisponibleException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> manejarProductoNoDisponible(
            ProductoNoDisponibleException ex) {
        return crearError(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(TransicionEstadoInvalidaException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> manejarTransicionInvalida(
            TransicionEstadoInvalidaException ex) {
        return crearError(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> manejarCuerpoInvalido(
            HttpMessageNotReadableException ex) {
        return crearError(HttpStatus.BAD_REQUEST, "El cuerpo o estado del pedido no es válido");
    }

    @ExceptionHandler(CatalogoNoDisponibleException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, Object> manejarCatalogoNoDisponible(
            CatalogoNoDisponibleException ex) {
        return crearError(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
    }

    @ExceptionHandler(PedidoNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> manejarPedidoNoEncontrado(
            PedidoNotFoundException ex) {

        return crearError(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> manejarValidaciones(
            MethodArgumentNotValidException ex) {

        Map<String, String> detalles = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                detalles.put(error.getField(), error.getDefaultMessage())
        );

        Map<String, Object> error = crearError(
                HttpStatus.BAD_REQUEST,
                "La solicitud contiene datos inválidos");
        error.put("errores", detalles);
        return error;
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, Object> manejarErrorGeneral(
            Exception ex) {

        return crearError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor");
    }

    private Map<String, Object> crearError(HttpStatus status, String mensaje) {
        Map<String, Object> error = new HashMap<>();
        error.put("estado", status.value());
        error.put("mensaje", mensaje);
        error.put("fecha", LocalDateTime.now());
        return error;
    }
}
