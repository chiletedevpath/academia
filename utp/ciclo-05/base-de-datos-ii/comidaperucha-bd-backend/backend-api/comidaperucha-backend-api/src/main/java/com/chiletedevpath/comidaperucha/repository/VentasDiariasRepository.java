package com.chiletedevpath.comidaperucha.repository;

import com.chiletedevpath.comidaperucha.dto.VentasDiariasDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Repositorio para consultar la vista vw_dist_ventas_diarias_global.
 * <p>
 * Se usa EntityManager y query nativo porque la vista no tiene clave primaria.
 */
@Repository
public class VentasDiariasRepository {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Consulta las ventas diarias consolidadas desde los nodos/locales.
     */
    public List<VentasDiariasDto> listarVentasDiarias() {
        String sql = """
                SELECT
                    nodo,
                    local,
                    local_id,
                    fecha_venta,
                    cantidad_pedidos,
                    total_ventas,
                    ticket_promedio
                FROM vw_dist_ventas_diarias_global
                ORDER BY local, fecha_venta
                """;

        return entityManager.createNativeQuery(sql).getResultList().stream().map(row -> {
            Object[] columns = (Object[]) row;

            return new VentasDiariasDto((String) columns[0], (String) columns[1], ((Number) columns[2]).longValue(), (LocalDate) columns[3], ((Number) columns[4]).longValue(), (BigDecimal) columns[5], (BigDecimal) columns[6]);
        }).toList();
    }
}
