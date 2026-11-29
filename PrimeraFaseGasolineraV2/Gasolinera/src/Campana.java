import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Campana {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Integer idCampana; // null = aún no persistida
    private String codigoCampana; // referencia de negocio, única
    private String nombre;
    private String descripcion;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private List<InscripcionCampana> inscripciones;

    public Campana(Integer idCampana, String codigoCampana, String nombre, String descripcion,
                   LocalDate fechaInicio, LocalDate fechaFin) {
        this.idCampana = idCampana;
        this.codigoCampana = codigoCampana.trim();
        this.nombre = nombre.trim();
        this.descripcion = descripcion.trim();
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.inscripciones = new ArrayList<InscripcionCampana>();
    }

    /**
     * Devuelve false si el cliente ya está inscrito o si los datos son nulos.
     * La inscripción creada queda con idInscripcion null hasta persistirla.
     */
    public boolean inscribir(Cliente cliente, LocalDate fechaInscripcion) {
        if (cliente == null || fechaInscripcion == null) {
            return false;
        }
        if (estaInscrito(cliente)) {
            return false;
        }
        InscripcionCampana inscripcion = new InscripcionCampana(null, cliente, this, fechaInscripcion);
        inscripciones.add(inscripcion);
        return true;
    }

    public boolean estaInscrito(Cliente cliente) {
        if (cliente == null || cliente.getCodigoCliente() == null) {
            return false;
        }
        for (int i = 0; i < inscripciones.size(); i++) {
            InscripcionCampana inscripcion = inscripciones.get(i);
            Cliente inscrito = inscripcion.getCliente();
            if (inscrito != null && cliente.getCodigoCliente().equals(inscrito.getCodigoCliente())) {
                return true;
            }
        }
        return false;
    }

    public Integer getIdCampana() {
        return idCampana;
    }

    public void setIdCampana(Integer idCampana) {
        this.idCampana = idCampana;
    }

    public String getCodigoCampana() {
        return codigoCampana;
    }

    public void setCodigoCampana(String codigoCampana) {
        this.codigoCampana = codigoCampana.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion.trim();
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public List<InscripcionCampana> getInscripciones() {
        return inscripciones;
    }

    @Override
    public String toString() {
        String inicio = fechaInicio == null ? "-" : fechaInicio.format(FORMATO_FECHA);
        String fin = fechaFin == null ? "-" : fechaFin.format(FORMATO_FECHA);
        return String.format("%-5s %-12s %-20s %s - %s (%d inscritos)%n",
                idCampana, codigoCampana, nombre, inicio, fin, inscripciones.size());
    }
}
