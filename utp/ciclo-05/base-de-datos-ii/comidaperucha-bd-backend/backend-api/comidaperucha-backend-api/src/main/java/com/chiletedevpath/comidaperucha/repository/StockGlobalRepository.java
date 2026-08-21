package com.chiletedevpath.comidaperucha.repository;

import com.chiletedevpath.comidaperucha.dto.StockGlobalDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio para consultar la vista vw_dist_stock_global.
 * <p>
 * Se usa EntityManager y query nativo porque la vista no tiene clave primaria.
 */
@Repository
public class StockGlobalRepository {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Consulta el stock global consolidado desde la vista distribuida.
     */
    public List<StockGlobalDto> listarStockGlobal() {
        String sql = """
                SELECT
                    nodo,
                    local,
                    local_id,
                    producto_id,
                    producto,
                    categoria,
                    stock_actual,
                    stock_minimo,
                    estado_stock
                FROM vw_dist_stock_global
                ORDER BY local, producto
                """;

        return entityManager.createNativeQuery(sql).getResultList().stream().map(row -> {
            Object[] columns = (Object[]) row;

            return new StockGlobalDto((String) columns[0], (String) columns[1], ((Number) columns[2]).longValue(), ((Number) columns[3]).longValue(), (String) columns[4], (String) columns[5], ((Number) columns[6]).intValue(), ((Number) columns[7]).intValue(), (String) columns[8]);
        }).toList();
    }
}
