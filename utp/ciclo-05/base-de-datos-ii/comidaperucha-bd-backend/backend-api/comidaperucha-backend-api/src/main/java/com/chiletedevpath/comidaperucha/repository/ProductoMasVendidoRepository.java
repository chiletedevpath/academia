package com.chiletedevpath.comidaperucha.repository;

import com.chiletedevpath.comidaperucha.dto.ProductoMasVendidoDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repositorio para consultar la vista vw_dist_productos_mas_vendidos_global.
 * <p>
 * Se usa EntityManager y query nativo porque la vista no tiene clave primaria.
 */
@Repository
public class ProductoMasVendidoRepository {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Consulta los productos más vendidos consolidados desde los nodos/locales.
     */
    public List<ProductoMasVendidoDto> listarProductosMasVendidos() {
        String sql = """
                SELECT
                    nodo,
                    local,
                    local_id,
                    producto_id,
                    producto,
                    categoria,
                    cantidad_vendida,
                    total_generado
                FROM vw_dist_productos_mas_vendidos_global
                ORDER BY cantidad_vendida DESC, total_generado DESC
                """;

        return entityManager.createNativeQuery(sql).getResultList().stream().map(row -> {
            Object[] columns = (Object[]) row;

            return new ProductoMasVendidoDto((String) columns[0], (String) columns[1], ((Number) columns[2]).longValue(), ((Number) columns[3]).longValue(), (String) columns[4], (String) columns[5], ((Number) columns[6]).longValue(), (BigDecimal) columns[7]);
        }).toList();
    }
}
