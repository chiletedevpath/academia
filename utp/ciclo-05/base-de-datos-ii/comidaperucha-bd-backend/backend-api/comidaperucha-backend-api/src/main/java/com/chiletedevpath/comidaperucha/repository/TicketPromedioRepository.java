package com.chiletedevpath.comidaperucha.repository;

import com.chiletedevpath.comidaperucha.dto.TicketPromedioDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repositorio para consultar la vista vw_dist_ticket_promedio_global.
 * Se usa EntityManager y query nativo porque la vista no tiene clave primaria.
 */
@Repository
public class TicketPromedioRepository {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Consulta el ticket promedio consolidado desde los nodos/locales.
     */
    public List<TicketPromedioDto> listarTicketPromedio() {
        String sql = """
                SELECT
                    nodo,
                    local,
                    local_id,
                    cantidad_pedidos_validos,
                    total_vendido,
                    ticket_promedio
                FROM vw_dist_ticket_promedio_global
                ORDER BY local
                """;

        return entityManager.createNativeQuery(sql).getResultList().stream().map(row -> {
            Object[] columns = (Object[]) row;

            return new TicketPromedioDto((String) columns[0], (String) columns[1], ((Number) columns[2]).longValue(), ((Number) columns[3]).longValue(), (BigDecimal) columns[4], (BigDecimal) columns[5]);
        }).toList();
    }
}
