import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

enum EstadoVenta { PENDIENTE_COBRO, PAGADA }

public class Venta {

    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Integer idVenta; // null = aún no persistida
    private String referenciaTicket; // referencia de negocio, única
    private LocalDateTime fechaHora;
    private Estacion estacion;
    private Empleado empleado;
    private Cliente cliente; // null = compra anónima
    private EstadoVenta estado;
    private List<LineaVenta> lineas;
    private List<Pagos> pagos;

    public Venta(Integer idVenta, String referenciaTicket, LocalDateTime fechaHora,
                 Estacion estacion, Empleado empleado, Cliente cliente) {
        this.idVenta = idVenta;
        this.referenciaTicket = referenciaTicket.trim();
        this.fechaHora = fechaHora;
        this.estacion = estacion;
        this.empleado = empleado;
        this.cliente = cliente;
        this.estado = EstadoVenta.PENDIENTE_COBRO;
        this.lineas = new ArrayList<LineaVenta>();
        this.pagos = new ArrayList<Pagos>();
    }

    /**
     * Validación centralizada antes de construir la línea, igual que
     * GestorCampanas.crearCampana. El precio se copia aquí: nunca se busca
     * después en el catálogo, para no recalcular tickets antiguos.
     */
    public boolean agregarLinea(int numeroOrden, Producto producto,
                                BigDecimal cantidad, BigDecimal precioUnitario) {
        if (estado == EstadoVenta.PAGADA) {
            return false;
        }
        if (producto == null || numeroOrden < 1 || cantidad == null || precioUnitario == null) {
            return false;
        }
        if (precioUnitario.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        if (!producto.validarCantidad(cantidad)) {
            return false;
        }
        for (int i = 0; i < lineas.size(); i++) {
            if (lineas.get(i).getNumeroOrden() == numeroOrden) {
                return false;
            }
        }
        LineaVenta linea = new LineaVenta(null, idVenta, numeroOrden, producto, cantidad, precioUnitario);
        lineas.add(linea);
        return true;
    }

    public BigDecimal calcularTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < lineas.size(); i++) {
            total = total.add(lineas.get(i).getImporte());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public boolean agregarPago(Pagos pago) {
        if (estado == EstadoVenta.PAGADA || pago == null) {
            return false;
        }
        if (pago.getImporte() == null || pago.getImporte().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        pago.setIdVenta(idVenta);
        pagos.add(pago);
        return true;
    }

    public BigDecimal calcularImportePagado() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < pagos.size(); i++) {
            total = total.add(pagos.get(i).getImporte());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public boolean confirmarPago() {
        if (estado == EstadoVenta.PAGADA || lineas.isEmpty()) {
            return false;
        }
        if (calcularImportePagado().compareTo(calcularTotal()) != 0) {
            return false;
        }
        estado = EstadoVenta.PAGADA;
        return true;
    }

    public Integer getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(Integer idVenta) {
        this.idVenta = idVenta;
    }

    public String getReferenciaTicket() {
        return referenciaTicket;
    }

    public void setReferenciaTicket(String referenciaTicket) {
        this.referenciaTicket = referenciaTicket.trim();
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public Estacion getEstacion() {
        return estacion;
    }

    public void setEstacion(Estacion estacion) {
        this.estacion = estacion;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public EstadoVenta getEstado() {
        return estado;
    }

    // Sin setEstado: el único cambio permitido es Venta.confirmarPago.

    public List<LineaVenta> getLineas() {
        return lineas;
    }

    public List<Pagos> getPagos() {
        return pagos;
    }

    @Override
    public String toString() {
        String textoCliente = cliente == null ? "ANÓNIMA" : cliente.getCodigoCliente();
        return String.format("%-5s %-10s %-20s %-16s %-12s %s%n",
                idVenta, referenciaTicket, fechaHora.format(FORMATO_FECHA_HORA),
                estado, textoCliente, calcularTotal());
    }
}
