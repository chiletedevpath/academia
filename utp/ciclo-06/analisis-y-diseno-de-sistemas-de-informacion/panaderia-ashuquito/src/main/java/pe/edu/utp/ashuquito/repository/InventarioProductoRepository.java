package pe.edu.utp.ashuquito.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.ashuquito.model.InventarioProducto;

import java.util.List;
import java.util.Optional;

public interface InventarioProductoRepository extends JpaRepository<InventarioProducto, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select i from InventarioProducto i where i.producto.id = :id")
    Optional<InventarioProducto> bloquear(@org.springframework.data.repository.query.Param("id") Long id);
    Optional<InventarioProducto> findByProductoId(Long productoId);
    List<InventarioProducto> findAllByOrderByProductoNombreAsc();
}
