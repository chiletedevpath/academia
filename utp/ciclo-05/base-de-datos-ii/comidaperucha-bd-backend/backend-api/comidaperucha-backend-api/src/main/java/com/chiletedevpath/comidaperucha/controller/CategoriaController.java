package com.chiletedevpath.comidaperucha.controller;

import com.chiletedevpath.comidaperucha.entity.Categoria;
import com.chiletedevpath.comidaperucha.service.CategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para exponer categorías de la base central.
 */
@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService categoriaService;

    /**
     * Endpoint:
     * GET http://localhost:8080/api/categorias
     */
    @GetMapping
    public List<Categoria> listarCategorias() {
        return categoriaService.listarCategorias();
    }
}
