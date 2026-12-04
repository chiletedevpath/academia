package pe.edu.utp.ashuquito.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "consumo_insumo")
public class ConsumoInsumo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "produccion_id", nullable = false)
    private Produccion produccion;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "insumo_id", nullable = false)
    private Insumo insumo;

    @Column(name = "cantidad_utilizada", precision = 12, scale = 3, nullable = false)
    private BigDecimal cantidadUtilizada;

    public ConsumoInsumo() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Produccion getProduccion() { return produccion; }
    public void setProduccion(Produccion produccion) { this.produccion = produccion; }
    public Insumo getInsumo() { return insumo; }
    public void setInsumo(Insumo insumo) { this.insumo = insumo; }
    public BigDecimal getCantidadUtilizada() { return cantidadUtilizada; }
    public void setCantidadUtilizada(BigDecimal cantidadUtilizada) { this.cantidadUtilizada = cantidadUtilizada; }
}
