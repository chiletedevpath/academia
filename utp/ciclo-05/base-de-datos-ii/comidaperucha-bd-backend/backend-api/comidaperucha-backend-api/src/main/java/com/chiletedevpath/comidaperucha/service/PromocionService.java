package com.chiletedevpath.comidaperucha.service;

import com.chiletedevpath.comidaperucha.entity.Promocion;
import com.chiletedevpath.comidaperucha.repository.PromocionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio encargado de manejar la logica de promociones.
 */
@Service
@RequiredArgsConstructor
public class PromocionService {

    private final PromocionRepository promocionRepository;

    /**
     * Retorna todas las promociones registradas en la base central.
     */
    public List<Promocion> listarPromociones() {
        return promocionRepository.findAll();
    }
}
