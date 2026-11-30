import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Devolucion {

    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Integer idDevolucion; // null = aún no persistida
    private LineaVenta linea;
    private BigDecimal cantidad;
    private String motivo;
    private LocalDateTime fechaHora;
    private Empleado empleado;
    private BigDecimal importeReintegrado;
    private boolean aptaParaVenta;

    public Devolucion(Integer idDevolucion, LineaVenta linea, BigDecimal cantidad,
                      String motivo, LocalDateTime fechaHora, Empleado empleado,
                      BigDecimal importeReintegrado, boolean aptaParaVenta) {
        this.idDevolucion = idDevolucion;
        this.linea = linea;
        this.cantidad = cantidad;
        this.motivo = motivo.trim();
        this.fechaHora = fechaHora;
        this.empleado = empleado;
        this.importeReintegrado = importeReintegrado;
        this.aptaParaVenta = aptaParaVenta;
    }

    public Integer getIdDevolucion() {
        return idDevolucion;
    }

    public void setIdDevolucion(Integer idDevolucion) {
        this.idDevolucion = idDevolucion;
    }

    public LineaVenta getLinea() {
        return linea;
    }

    public void setLinea(LineaVenta linea) {
        this.linea = linea;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo.trim();
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }

    public BigDecimal getImporteReintegrado() {
        return importeReintegrado;
    }

    public void setImporteReintegrado(BigDecimal importeReintegrado) {
        this.importeReintegrado = importeReintegrado;
    }

    public boolean isAptaParaVenta() {
        return aptaParaVenta;
    }

    public void setAptaParaVenta(boolean aptaParaVenta) {
        this.aptaParaVenta = aptaParaVenta;
    }

    @Override
    public String toString() {
        String idLineaTexto = linea == null ? "-" : linea.getIdLinea() == null ? "-" : linea.getIdLinea().toString();
        String numeroEmpleado = empleado == null ? "-" : empleado.getNumeroInterno();
        return String.format("%-5s %-6s %-8s %-18s %-20s %-8s %-10s %s%n",
                idDevolucion, idLineaTexto, cantidad, motivo,
                fechaHora.format(FORMATO_FECHA_HORA), numeroEmpleado,
                importeReintegrado, aptaParaVenta);
    }
}
