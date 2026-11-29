import java.math.BigDecimal;

enum EstadoProducto { EN_VENTA, RETIRADO }

public abstract class Producto {

    private Integer idProducto; // null = aún no persistido
    private String referenciaComercial; // referencia de negocio, única
    private String descripcion;
    private BigDecimal precioVenta;
    private EstadoProducto estado;

    public Producto(Integer idProducto, String referenciaComercial, String descripcion,
                    BigDecimal precioVenta, EstadoProducto estado) {
        this.idProducto = idProducto;
        this.referenciaComercial = referenciaComercial.trim();
        this.descripcion = descripcion.trim();
        this.precioVenta = precioVenta;
        this.estado = estado;
    }

    // El estado se consulta aquí; impedir vender un producto retirado corresponde al servicio.
    public boolean estaEnVenta() {
        return estado == EstadoProducto.EN_VENTA;
    }

    public abstract boolean validarCantidad(BigDecimal cantidad);

    public abstract BigDecimal calcularImporte(BigDecimal cantidad);

    public Integer getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Integer idProducto) {
        this.idProducto = idProducto;
    }

    public String getReferenciaComercial() {
        return referenciaComercial;
    }

    public void setReferenciaComercial(String referenciaComercial) {
        this.referenciaComercial = referenciaComercial.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion.trim();
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = precioVenta;
    }

    public EstadoProducto getEstado() {
        return estado;
    }

    public void setEstado(EstadoProducto estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return String.format("%-5s %-15s %-25s %-10s %s%n",
                idProducto, referenciaComercial, descripcion, precioVenta, estado);
    }
}
