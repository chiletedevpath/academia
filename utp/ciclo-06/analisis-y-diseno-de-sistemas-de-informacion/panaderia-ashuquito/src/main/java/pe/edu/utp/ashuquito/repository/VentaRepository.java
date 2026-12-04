package pe.edu.utp.ashuquito.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.ashuquito.model.Venta;

import java.util.Optional;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    java.util.List<Venta> findAllByOrderByFechaDesc();

    @EntityGraph(attributePaths = {"detalles", "detalles.producto"})
    Optional<Venta> findWithDetallesById(Long id);
}