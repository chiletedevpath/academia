package pe.edu.utp.ashuquito.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.ashuquito.model.ConsumoInsumo;

public interface ConsumoInsumoRepository extends JpaRepository<ConsumoInsumo, Long> {
    java.util.List<ConsumoInsumo> findByProduccionId(Long id);
}
