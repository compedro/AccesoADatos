import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class InscripcionCampana {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Integer idInscripcion; // null = aún no persistida
    private Cliente cliente;
    private Campana campana;
    private LocalDate fechaInscripcion;

    public InscripcionCampana(Integer idInscripcion, Cliente cliente, Campana campana,
                              LocalDate fechaInscripcion) {
        this.idInscripcion = idInscripcion;
        this.cliente = cliente;
        this.campana = campana;
        this.fechaInscripcion = fechaInscripcion;
    }

    public Integer getIdInscripcion() {
        return idInscripcion;
    }

    public void setIdInscripcion(Integer idInscripcion) {
        this.idInscripcion = idInscripcion;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Campana getCampana() {
        return campana;
    }

    public void setCampana(Campana campana) {
        this.campana = campana;
    }

    public LocalDate getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(LocalDate fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    @Override
    public String toString() {
        String codigoCliente = cliente == null ? "-" : cliente.getCodigoCliente();
        String codigoCampana = campana == null ? "-" : campana.getCodigoCampana();
        String textoFecha = fechaInscripcion == null ? "-" : fechaInscripcion.format(FORMATO_FECHA);
        return String.format("%-5s %-12s %-12s %s%n",
                idInscripcion, codigoCliente, codigoCampana, textoFecha);
    }
}
