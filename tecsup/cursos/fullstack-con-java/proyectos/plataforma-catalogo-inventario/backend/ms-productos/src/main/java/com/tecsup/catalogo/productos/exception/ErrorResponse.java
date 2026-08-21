package com.tecsup.catalogo.productos.exception;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor

public class ErrorResponse {

    private String mensaje;

    private LocalDateTime fecha;
}