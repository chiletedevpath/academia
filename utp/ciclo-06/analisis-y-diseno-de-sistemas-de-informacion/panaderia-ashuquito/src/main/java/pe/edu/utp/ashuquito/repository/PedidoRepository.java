package pe.edu.utp.ashuquito.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.ashuquito.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    java.util.List<Pedido> findAllByOrderByFechaPedidoDesc();
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"detalles", "detalles.producto", "cliente"})
    java.util.Optional<Pedido> findWithDetallesById(Long id);
}
