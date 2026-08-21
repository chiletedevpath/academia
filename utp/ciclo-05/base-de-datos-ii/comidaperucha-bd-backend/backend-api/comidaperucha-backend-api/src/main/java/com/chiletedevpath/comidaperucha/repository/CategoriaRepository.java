package com.chiletedevpath.comidaperucha.repository;

import com.chiletedevpath.comidaperucha.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio JPA para consultar categorías desde la base central.
 */
@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
