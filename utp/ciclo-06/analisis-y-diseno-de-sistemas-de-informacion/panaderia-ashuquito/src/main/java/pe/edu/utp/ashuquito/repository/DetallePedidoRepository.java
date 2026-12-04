package pe.edu.utp.ashuquito.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.ashuquito.model.DetallePedido;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {
    java.util.List<DetallePedido> findByPedidoId(Long id);
}
