package com.chiletedevpath.comidaperucha.repository;

import com.chiletedevpath.comidaperucha.dto.ResumenPagoDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repositorio para consultar la vista vw_dist_resumen_pagos_global.
 * <p>
 * Se usa EntityManager y query nativo porque la vista no tiene clave primaria.
 */
@Repository
public class ResumenPagoRepository {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Consulta el resumen de pagos consolidado desde los nodos/locales.
     */
    public List<ResumenPagoDto> listarResumenPagos() {
        String sql = """
                SELECT
                    nodo,
                    local,
                    local_id,
                    metodo_pago,
                    estado_pago,
                    cantidad_pagos,
                    monto_total
                FROM vw_dist_resumen_pagos_global
                ORDER BY local, estado_pago, metodo_pago
                """;

        return entityManager.createNativeQuery(sql).getResultList().stream().map(row -> {
            Object[] columns = (Object[]) row;

            return new ResumenPagoDto((String) columns[0], (String) columns[1], ((Number) columns[2]).longValue(), (String) columns[3], (String) columns[4], ((Number) columns[5]).longValue(), (BigDecimal) columns[6]);
        }).toList();
    }
}
