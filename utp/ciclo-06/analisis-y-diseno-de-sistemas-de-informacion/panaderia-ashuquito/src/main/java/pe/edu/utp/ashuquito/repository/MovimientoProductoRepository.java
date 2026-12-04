package pe.edu.utp.ashuquito.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.ashuquito.model.MovimientoProducto;

public interface MovimientoProductoRepository extends JpaRepository<MovimientoProducto, Long> {
    java.util.List<MovimientoProducto> findAllByOrderByFechaDesc();
}
