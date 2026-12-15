package com.chiletedevpath.comidaperucha.controller;

import com.chiletedevpath.comidaperucha.entity.Producto;
import com.chiletedevpath.comidaperucha.exception.GlobalExceptionHandler;
import com.chiletedevpath.comidaperucha.exception.RecursoNoEncontradoException;
import com.chiletedevpath.comidaperucha.service.ProductoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.CannotCreateTransactionException;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProductoControllerTests {

    private ProductoService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        service = mock(ProductoService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ProductoController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void respondeLaListaDeProductos() throws Exception {
        Producto producto = new Producto();
        producto.setProductoId(1L);
        producto.setNombre("Lomo saltado");
        producto.setPrecio(new BigDecimal("32.90"));
        producto.setEstado(true);
        when(service.listarProductos()).thenReturn(List.of(producto));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productoId").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Lomo saltado"));
    }

    @Test
    void responde404CuandoElProductoNoExiste() throws Exception {
        when(service.buscarProductoPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("No se encontró el producto con ID: 99"));

        mockMvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/productos/99"));
    }

    @Test
    void responde400CuandoElIdentificadorNoEsValido() throws Exception {
        mockMvc.perform(get("/api/productos/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("El parámetro proporcionado no es válido."))
                .andExpect(jsonPath("$.path").value("/api/productos/abc"));
    }

    @Test
    void responde503CuandoLaBaseNoEstaDisponible() throws Exception {
        when(service.listarProductos())
                .thenThrow(new DataAccessResourceFailureException("sin conexión"));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.message").value("La fuente de datos no está disponible temporalmente."));
    }

    @Test
    void responde405CuandoElMetodoNoEstaPermitido() throws Exception {
        mockMvc.perform(post("/api/productos"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void responde503CuandoNoPuedeIniciarLaTransaccion() throws Exception {
        when(service.listarProductos())
                .thenThrow(new CannotCreateTransactionException(
                        "No se pudo iniciar la transacción"));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
    }
}
