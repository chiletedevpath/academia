package com.tecsup.catalogo.pedidos.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PedidoRequest {

    @NotBlank(message = "El cliente es obligatorio")
    @Size(min = 2, max = 100, message = "El cliente debe tener entre 2 y 100 caracteres")
    private String cliente;

    @Email(message = "Correo inválido")
    @NotBlank(message = "El correo es obligatorio")
    private String correoCliente;

    @NotNull(message = "El productoId es obligatorio")
    private Long productoId;

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor a 0")
    private Integer cantidad;
}
