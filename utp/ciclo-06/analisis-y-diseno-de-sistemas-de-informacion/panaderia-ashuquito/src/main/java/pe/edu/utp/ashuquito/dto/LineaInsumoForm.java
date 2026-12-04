package pe.edu.utp.ashuquito.dto;
import java.math.BigDecimal;
public class LineaInsumoForm {
    private Long insumoId;
    private BigDecimal cantidad;
    private BigDecimal costoUnitario;
    public Long getInsumoId() { return insumoId; }
    public void setInsumoId(Long insumoId) { this.insumoId = insumoId; }
    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }
    public BigDecimal getCostoUnitario() { return costoUnitario; }
    public void setCostoUnitario(BigDecimal costoUnitario) { this.costoUnitario = costoUnitario; }
}
