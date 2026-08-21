package com.chiletedevpath.comidaperucha.repository;

import com.chiletedevpath.comidaperucha.entity.Local;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio JPA para consultar locales desde la base central.
 */
@Repository
public interface LocalRepository extends JpaRepository<Local, Long> {
}
