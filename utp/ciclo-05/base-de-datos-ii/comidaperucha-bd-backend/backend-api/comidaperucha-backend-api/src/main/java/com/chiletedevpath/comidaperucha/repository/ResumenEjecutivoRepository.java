package com.chiletedevpath.comidaperucha.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

/**
 * Repositorio para consultar la vista JSON vw_mongo_resumen_ejecutivo_distribuido.
 */
@Repository
public class ResumenEjecutivoRepository {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Retorna el resumen ejecutivo distribuido como texto JSON.
     * <p>
     * Se convierte el resultado a text desde PostgreSQL para evitar problemas
     * de mapeo automático de tipos json/jsonb en Hibernate.
     */
    public String obtenerResumenEjecutivo() {
        String sql = """
                SELECT row_to_json(v)::text
                FROM vw_mongo_resumen_ejecutivo_distribuido v
                LIMIT 1
                """;

        Object resultado = entityManager.createNativeQuery(sql).getSingleResult();

        return resultado.toString();
    }
}
