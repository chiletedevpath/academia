package com.chiletedevpath.comidaperucha.controller;

import com.chiletedevpath.comidaperucha.entity.Promocion;
import com.chiletedevpath.comidaperucha.service.PromocionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para exponer promociones de la base central.
 */
@RestController
@RequestMapping("/api/promociones")
@RequiredArgsConstructor
public class PromocionController {

    private final PromocionService promocionService;

    /**
     * Endpoint:
     * GET http://localhost:8080/api/promociones
     */
    @GetMapping
    public List<Promocion> listarPromociones() {
        return promocionService.listarPromociones();
    }
}
