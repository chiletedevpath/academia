package pe.edu.utp.ashuquito.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.ashuquito.model.Proveedor;

public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {
    java.util.List<Proveedor> findAllByOrderByNombreAsc();
}
