package com.chiletedevpath.comidaperucha.controller;

import com.chiletedevpath.comidaperucha.entity.Local;
import com.chiletedevpath.comidaperucha.service.LocalService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para exponer locales de la base central.
 */
@RestController
@RequestMapping("/api/locales")
@RequiredArgsConstructor
public class LocalController {

    private final LocalService localService;

    /**
     * Endpoint:
     * GET http://localhost:8080/api/locales
     */
    @GetMapping
    public List<Local> listarLocales() {
        return localService.listarLocales();
    }
}
