package pe.edu.utp.ashuquito.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.ashuquito.model.MovimientoInsumo;

public interface MovimientoInsumoRepository extends JpaRepository<MovimientoInsumo, Long> {
    java.util.List<MovimientoInsumo> findAllByOrderByFechaDesc();
}
