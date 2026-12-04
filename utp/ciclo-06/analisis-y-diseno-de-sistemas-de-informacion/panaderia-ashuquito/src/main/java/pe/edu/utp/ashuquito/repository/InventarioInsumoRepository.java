package pe.edu.utp.ashuquito.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import pe.edu.utp.ashuquito.model.InventarioInsumo;

public interface InventarioInsumoRepository extends JpaRepository<InventarioInsumo, Long> {
    java.util.List<InventarioInsumo> findAllByOrderByInsumoNombreAsc();
    java.util.Optional<InventarioInsumo> findByInsumoId(Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from InventarioInsumo i where i.insumo.id = :id")
    java.util.Optional<InventarioInsumo> bloquear(@Param("id") Long id);
}
