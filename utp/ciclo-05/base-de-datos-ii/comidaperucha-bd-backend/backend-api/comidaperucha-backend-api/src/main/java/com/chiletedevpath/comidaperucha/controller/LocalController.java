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

    @GetMapping
    public List<Local> listarLocales() {
        return localService.listarLocales();
    }
}
