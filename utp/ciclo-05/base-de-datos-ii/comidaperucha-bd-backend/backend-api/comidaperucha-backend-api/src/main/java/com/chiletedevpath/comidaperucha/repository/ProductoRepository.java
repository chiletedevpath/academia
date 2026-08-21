package com.chiletedevpath.comidaperucha.repository;

import com.chiletedevpath.comidaperucha.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio JPA para consultar productos desde la base central.
 */
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
}
