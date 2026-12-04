package pe.edu.utp.ashuquito.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.ashuquito.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    java.util.List<Cliente> findAllByOrderByNombresAsc();
}
