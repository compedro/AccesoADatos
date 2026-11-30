import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LineaVenta {

    private Integer idLinea; // null = aún no persistida
    private Integer idVenta; // FK lógica; la asigna Venta.agregarLinea
    private int numeroOrden;
    private Producto producto;
    private BigDecimal cantidad;
    private BigDecimal precioUnitario; // precio realmente cobrado, copiado al crear la línea
    private BigDecimal importe; // derivado; sin setter para no romper su coherencia
    private List<Devolucion> devoluciones;

    public LineaVenta(Integer idLinea, Integer idVenta, int numeroOrden, Producto producto,
                      BigDecimal cantidad, BigDecimal precioUnitario) {
        this.idLinea = idLinea;
        this.idVenta = idVenta;
        this.numeroOrden = numeroOrden;
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.importe = precioUnitario.multiply(cantidad).setScale(2, RoundingMode.HALF_UP);
        this.devoluciones = new ArrayList<Devolucion>();
    }

    /**
     * Regla acumulada en el dominio, igual que Proveedor.agregarAcuerdo.
     * El importe se calcula siempre con el precio cobrado en la línea, nunca con
     * el precio vigente del catálogo. La última devolución se limita al importe
     * que queda para que el redondeo no permita reintegrar de más.
     */
    public boolean registrarDevolucion(BigDecimal cantidadDevuelta, String motivo,
                                       LocalDateTime fechaHora, Empleado empleado,
                                       boolean aptaParaVenta) {
        if (producto == null || cantidadDevuelta == null || motivo == null || fechaHora == null) {
            return false;
        }
        if (motivo.trim().isEmpty() || empleado == null) {
            return false;
        }
        if (!producto.validarCantidad(cantidadDevuelta)) {
            return false;
        }
        if (calcularImporteDevuelto().compareTo(importe) >= 0) {
            return false;
        }
        if (calcularCantidadDevuelta().add(cantidadDevuelta).compareTo(cantidad) > 0) {
            return false;
        }

        BigDecimal calculado = precioUnitario.multiply(cantidadDevuelta).setScale(2, RoundingMode.HALF_UP);
        BigDecimal restante = importe.subtract(calcularImporteDevuelto());
        BigDecimal aplicado = calculado;
        if (calculado.compareTo(restante) > 0) {
            aplicado = restante;
        }

        Devolucion devolucion = new Devolucion(null, this, cantidadDevuelta, motivo.trim(),
                fechaHora, empleado, aplicado, aptaParaVenta);
        devoluciones.add(devolucion);
        return true;
    }

    public BigDecimal calcularCantidadDevuelta() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < devoluciones.size(); i++) {
            total = total.add(devoluciones.get(i).getCantidad());
        }
        return total;
    }

    public BigDecimal calcularImporteDevuelto() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < devoluciones.size(); i++) {
            total = total.add(devoluciones.get(i).getImporteReintegrado());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public Integer getIdLinea() {
        return idLinea;
    }

    public void setIdLinea(Integer idLinea) {
        this.idLinea = idLinea;
    }

    public Integer getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(Integer idVenta) {
        this.idVenta = idVenta;
    }

    public int getNumeroOrden() {
        return numeroOrden;
    }

    public void setNumeroOrden(int numeroOrden) {
        this.numeroOrden = numeroOrden;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public List<Devolucion> getDevoluciones() {
        return devoluciones;
    }

    @Override
    public String toString() {
        String referencia = producto == null ? "-" : producto.getReferenciaComercial();
        return String.format("%-5s %-6s %-3d %-12s %-10s %-10s %s%n",
                idLinea, idVenta, numeroOrden, referencia, cantidad, precioUnitario, importe);
    }
}
