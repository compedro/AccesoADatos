import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

enum EstadoIncidencia { ABIERTA, EN_PROCESO, CERRADA }

public class Incidencia {

    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Integer idIncidencia; // null = aún no persistida
    private String referencia; // referencia de negocio, única en la empresa
    private String descripcion;
    private LocalDateTime fechaHoraApertura;
    private EstadoIncidencia estado;
    private Estacion estacion;
    private Empleado responsable; // null = sin asignar

    public Incidencia(Integer idIncidencia, String referencia, String descripcion,
                      LocalDateTime fechaHoraApertura, Estacion estacion,
                      Empleado responsable) {
        this.idIncidencia = idIncidencia;
        this.referencia = referencia.trim();
        this.descripcion = descripcion.trim();
        this.fechaHoraApertura = fechaHoraApertura;
        this.estado = EstadoIncidencia.ABIERTA;
        this.estacion = estacion;
        this.responsable = responsable;
    }

    /**
     * Asignar y liberar son operaciones distintas: así no se puede vaciar el
     * responsable con un setter ni asignarlo a una incidencia ya cerrada.
     * Cambiar de responsable está permitido (el caso lo contempla).
     */
    public boolean asignarResponsable(Empleado empleado) {
        if (empleado == null || estado == EstadoIncidencia.CERRADA) {
            return false;
        }
        this.responsable = empleado;
        return true;
    }

    /**
     * Solo se libera en ABIERTA: una incidencia EN_PROCESO debe conservar
     * responsable o volver antes a ABIERTA con cambiarEstado.
     */
    public boolean liberarResponsable() {
        if (estado != EstadoIncidencia.ABIERTA || responsable == null) {
            return false;
        }
        this.responsable = null;
        return true;
    }

    /**
     * Una incidencia cerrada no se reabre. Para pasar a EN_PROCESO hace falta
     * responsable, porque es el estado que significa "alguien se ha hecho cargo".
     */
    public boolean cambiarEstado(EstadoIncidencia nuevoEstado) {
        if (nuevoEstado == null || estado == EstadoIncidencia.CERRADA) {
            return false;
        }
        if (nuevoEstado == estado) {
            return false;
        }
        if (nuevoEstado == EstadoIncidencia.EN_PROCESO && responsable == null) {
            return false;
        }
        this.estado = nuevoEstado;
        return true;
    }

    public Integer getIdIncidencia() {
        return idIncidencia;
    }

    public void setIdIncidencia(Integer idIncidencia) {
        this.idIncidencia = idIncidencia;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion.trim();
    }

    public LocalDateTime getFechaHoraApertura() {
        return fechaHoraApertura;
    }

    public void setFechaHoraApertura(LocalDateTime fechaHoraApertura) {
        this.fechaHoraApertura = fechaHoraApertura;
    }

    public EstadoIncidencia getEstado() {
        return estado;
    }

    public Estacion getEstacion() {
        return estacion;
    }

    public void setEstacion(Estacion estacion) {
        this.estacion = estacion;
    }

    public Empleado getResponsable() {
        return responsable;
    }

    // Sin setEstado y sin setResponsable: solo cambiarEstado, asignarResponsable
    // y liberarResponsable.

    @Override
    public String toString() {
        String codigoEstacion = estacion == null ? "-" : estacion.getCodigoInterno();
        String numeroResponsable = responsable == null ? "SIN ASIGNAR" : responsable.getNumeroInterno();
        return String.format("%-5s %-10s %-28s %-18s %-12s %-14s %s%n",
                idIncidencia, referencia, descripcion,
                fechaHoraApertura.format(FORMATO_FECHA_HORA), estado,
                codigoEstacion, numeroResponsable);
    }
}
