package com.chiletedevpath.comidaperucha.repository;

import com.chiletedevpath.comidaperucha.entity.Promocion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio JPA para consultar promociones desde la base central.
 */
@Repository
public interface PromocionRepository extends JpaRepository<Promocion, Long> {
}
