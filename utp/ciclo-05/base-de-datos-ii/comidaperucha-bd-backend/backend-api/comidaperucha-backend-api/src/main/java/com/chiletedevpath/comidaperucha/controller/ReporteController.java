package com.chiletedevpath.comidaperucha.controller;

import com.chiletedevpath.comidaperucha.dto.*;
import com.chiletedevpath.comidaperucha.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST para exponer reportes distribuidos.
 */
@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    /**
     * Endpoint:
     * GET http://localhost:8080/api/reportes/stock-global
     */
    @GetMapping("/stock-global")
    public List<StockGlobalDto> listarStockGlobal() {
        return reporteService.listarStockGlobal();
    }

    /**
     * Endpoint:
     * GET http://localhost:8080/api/reportes/ventas-diarias
     */
    @GetMapping("/ventas-diarias")
    public List<VentasDiariasDto> listarVentasDiarias() {
        return reporteService.listarVentasDiarias();
    }

    /**
     * Endpoint:
     * GET http://localhost:8080/api/reportes/productos-mas-vendidos
     */
    @GetMapping("/productos-mas-vendidos")
    public List<ProductoMasVendidoDto> listarProductosMasVendidos() {
        return reporteService.listarProductosMasVendidos();
    }

    /**
     * Endpoint:
     * GET http://localhost:8080/api/reportes/resumen-pagos
     */
    @GetMapping("/resumen-pagos")
    public List<ResumenPagoDto> listarResumenPagos() {
        return reporteService.listarResumenPagos();
    }

    /**
     * Endpoint:
     * GET http://localhost:8080/api/reportes/ticket-promedio
     */
    @GetMapping("/ticket-promedio")
    public List<TicketPromedioDto> listarTicketPromedio() {
        return reporteService.listarTicketPromedio();
    }

    /**
     * Endpoint:
     * GET http://localhost:8080/api/reportes/resumen-ejecutivo
     */
    @GetMapping(value = "/resumen-ejecutivo", produces = MediaType.APPLICATION_JSON_VALUE)
    public String obtenerResumenEjecutivo() {
        return reporteService.obtenerResumenEjecutivo();
    }
}
