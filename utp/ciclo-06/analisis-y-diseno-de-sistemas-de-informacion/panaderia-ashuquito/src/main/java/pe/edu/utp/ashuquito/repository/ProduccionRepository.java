package pe.edu.utp.ashuquito.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.ashuquito.model.Produccion;

public interface ProduccionRepository extends JpaRepository<Produccion, Long> {
    java.util.List<Produccion> findAllByOrderByFechaDesc();
}
