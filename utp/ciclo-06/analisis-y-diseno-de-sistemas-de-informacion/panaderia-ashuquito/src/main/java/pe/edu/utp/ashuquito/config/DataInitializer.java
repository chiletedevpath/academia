package pe.edu.utp.ashuquito.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.edu.utp.ashuquito.model.InventarioProducto;
import pe.edu.utp.ashuquito.model.Producto;
import pe.edu.utp.ashuquito.repository.InventarioProductoRepository;
import pe.edu.utp.ashuquito.repository.ProductoRepository;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner cargarDatosIniciales(ProductoRepository productoRepository,
                                           InventarioProductoRepository inventarioRepository) {
        return args -> {
            if (productoRepository.count() > 0) {
                return;
            }

            List<Producto> productos = productoRepository.saveAll(List.of(
                    new Producto("Pan francés", new BigDecimal("0.50"), true),
                    new Producto("Pan integral", new BigDecimal("0.80"), true),
                    new Producto("Pan de yema", new BigDecimal("1.00"), true),
                    new Producto("Queque personal", new BigDecimal("3.50"), true)
            ));

            inventarioRepository.saveAll(List.of(
                    new InventarioProducto(productos.get(0), 80),
                    new InventarioProducto(productos.get(1), 40),
                    new InventarioProducto(productos.get(2), 35),
                    new InventarioProducto(productos.get(3), 20)
            ));
        };
    }
}
