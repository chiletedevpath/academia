package pe.edu.utp.ashuquito.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.ashuquito.model.Abastecimiento;

public interface AbastecimientoRepository extends JpaRepository<Abastecimiento, Long> {
    java.util.List<Abastecimiento> findAllByOrderByFechaDesc();
}
