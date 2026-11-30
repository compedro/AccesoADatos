import java.time.LocalDate;

public class GestorCampanas {

    /**
     * La validación va aquí, no en el constructor: Campana no lanza
     * RuntimeException y una fecha fin anterior a la de inicio es inválida.
     * Devuelve null como señal de fallo, igual que GestorVentas.procesarPago.
     */
    public Campana crearCampana(Integer idCampana, String codigoCampana, String nombre,
                                String descripcion, LocalDate fechaInicio, LocalDate fechaFin) {
        if (codigoCampana == null || codigoCampana.trim().isEmpty()) {
            System.out.println("El código de campaña no puede estar vacío");
            return null;
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            System.out.println("El nombre de la campaña no puede estar vacío");
            return null;
        }
        if (descripcion == null) {
            System.out.println("La descripción no puede ser nula");
            return null;
        }
        if (fechaInicio == null || fechaFin == null) {
            System.out.println("Las fechas de inicio y fin son obligatorias");
            return null;
        }
        if (fechaFin.isBefore(fechaInicio)) {
            System.out.println("La fecha de fin no puede ser anterior a la de inicio");
            return null;
        }
        return new Campana(idCampana, codigoCampana, nombre, descripcion, fechaInicio, fechaFin);
    }
}
