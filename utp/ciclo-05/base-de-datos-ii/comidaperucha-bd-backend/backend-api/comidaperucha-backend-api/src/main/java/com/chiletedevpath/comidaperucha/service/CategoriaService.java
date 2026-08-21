package com.chiletedevpath.comidaperucha.service;

import com.chiletedevpath.comidaperucha.entity.Categoria;
import com.chiletedevpath.comidaperucha.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio encargado de manejar la lógica de categorías.
 */
@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    /**
     * Retorna todas las categorías registradas en la base central.
     */
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }
}
