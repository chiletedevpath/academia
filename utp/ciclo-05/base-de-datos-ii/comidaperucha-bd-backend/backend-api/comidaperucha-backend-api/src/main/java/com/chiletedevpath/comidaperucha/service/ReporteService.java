package com.chiletedevpath.comidaperucha.service;

import com.chiletedevpath.comidaperucha.dto.*;
import com.chiletedevpath.comidaperucha.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio encargado de consultar reportes distribuidos desde la base central.
 */
@Service
@RequiredArgsConstructor
public class ReporteService {

    private final StockGlobalRepository stockGlobalRepository;
    private final VentasDiariasRepository ventasDiariasRepository;
    private final ProductoMasVendidoRepository productoMasVendidoRepository;
    private final ResumenPagoRepository resumenPagoRepository;
    private final TicketPromedioRepository ticketPromedioRepository;
    private final ResumenEjecutivoRepository resumenEjecutivoRepository;

    /**
     * Retorna el stock global consolidado desde los nodos/locales.
     */
    public List<StockGlobalDto> listarStockGlobal() {
        return stockGlobalRepository.listarStockGlobal();
    }

    /**
     * Retorna las ventas diarias consolidadas desde los nodos/locales.
     */
    public List<VentasDiariasDto> listarVentasDiarias() {
        return ventasDiariasRepository.listarVentasDiarias();
    }

    /**
     * Retorna los productos más vendidos consolidados desde los nodos/locales.
     */
    public List<ProductoMasVendidoDto> listarProductosMasVendidos() {
        return productoMasVendidoRepository.listarProductosMasVendidos();
    }

    /**
     * Retorna el resumen de pagos consolidado desde los nodos/locales.
     */
    public List<ResumenPagoDto> listarResumenPagos() {
        return resumenPagoRepository.listarResumenPagos();
    }

    /**
     * Retorna el ticket promedio consolidado desde los nodos/locales.
     */
    public List<TicketPromedioDto> listarTicketPromedio() {
        return ticketPromedioRepository.listarTicketPromedio();
    }

    /**
     * Retorna el resumen ejecutivo distribuido en formato JSON.
     */
    public String obtenerResumenEjecutivo() {
        return resumenEjecutivoRepository.obtenerResumenEjecutivo();
    }
}
