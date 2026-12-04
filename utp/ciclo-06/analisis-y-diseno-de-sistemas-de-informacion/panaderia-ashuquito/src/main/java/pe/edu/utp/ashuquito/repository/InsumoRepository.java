package pe.edu.utp.ashuquito.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.ashuquito.model.Insumo;

public interface InsumoRepository extends JpaRepository<Insumo, Long> {
    java.util.List<Insumo> findAllByOrderByNombreAsc();
}
