package com.chiletedevpath.comidaperucha.service;

import com.chiletedevpath.comidaperucha.entity.Local;
import com.chiletedevpath.comidaperucha.repository.LocalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio encargado de manejar la lógica de locales.
 */
@Service
@RequiredArgsConstructor
public class LocalService {

    private final LocalRepository localRepository;

    /**
     * Retorna todos los locales registrados en la base central.
     */
    public List<Local> listarLocales() {
        return localRepository.findAll();
    }
}
