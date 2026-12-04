package pe.edu.utp.ashuquito.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "abastecimiento")
public class Abastecimiento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "proveedor_id", nullable = false)
    private Proveedor proveedor;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @OneToMany(mappedBy = "abastecimiento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleAbastecimiento> detalles = new ArrayList<>();

    public void agregarDetalle(DetalleAbastecimiento detalle) {
        detalles.add(detalle);
        detalle.setAbastecimiento(this);
    }

    public List<DetalleAbastecimiento> getDetalles() { return detalles; }

    public Abastecimiento() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Proveedor getProveedor() { return proveedor; }
    public void setProveedor(Proveedor proveedor) { this.proveedor = proveedor; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
}
