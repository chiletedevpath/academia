package pe.edu.utp.ashuquito.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.ashuquito.model.DetalleAbastecimiento;

public interface DetalleAbastecimientoRepository extends JpaRepository<DetalleAbastecimiento, Long> {
    java.util.List<DetalleAbastecimiento> findByAbastecimientoId(Long id);
}
