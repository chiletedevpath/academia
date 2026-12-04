package pe.edu.utp.ashuquito.dto;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
public class OperacionForm {
    private Long clienteId;
    private Long proveedorId;
    private Long productoId;
    private Integer cantidadProducida;
    @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
    private LocalDate fechaEntrega;
    private List<LineaProductoForm> productos = new ArrayList<>();
    private List<LineaInsumoForm> insumos = new ArrayList<>();
    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long v) { clienteId=v; }
    public Long getProveedorId() { return proveedorId; }
    public void setProveedorId(Long v) { proveedorId=v; }
    public Long getProductoId() { return productoId; }
    public void setProductoId(Long v) { productoId=v; }
    public Integer getCantidadProducida() { return cantidadProducida; }
    public void setCantidadProducida(Integer v) { cantidadProducida=v; }
    public LocalDate getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDate v) { fechaEntrega=v; }
    public List<LineaProductoForm> getProductos() { return productos; }
    public void setProductos(List<LineaProductoForm> v) { productos=v; }
    public List<LineaInsumoForm> getInsumos() { return insumos; }
    public void setInsumos(List<LineaInsumoForm> v) { insumos=v; }
}
