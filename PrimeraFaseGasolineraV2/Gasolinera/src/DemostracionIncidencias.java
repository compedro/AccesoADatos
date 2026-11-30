import java.time.LocalDate;
import java.time.LocalDateTime;

public class DemostracionIncidencias {

    public static void main(String[] args) {
        FichaFacturacion ficha = new FichaFacturacion(1, "CFG-001", "A", 1, "Gracias");
        Estacion estacion = new Estacion(1, "EST-001", "Gasolinera Centro", "Calle Mayor 1",
                "600111111", LocalDate.of(2020, 1, 1), ficha);
        Empleado ana = new Empleado(7, "EMP-007", "7777AAA", "Ana", "600222222",
                "ana@correo.es", LocalDate.of(2021, 3, 1), estacion, null);
        Empleado luis = new Empleado(9, "EMP-009", "9999BBB", "Luis", "600333333",
                "luis@correo.es", LocalDate.of(2022, 9, 15), estacion, null);
        Empleado marta = new Empleado(3, "EMP-003", "3333CCC", "Marta", "600444444",
                "marta@correo.es", LocalDate.of(2023, 1, 10), estacion, null);

        Incidencia inc014 = new Incidencia(14, "INC-014", "Fuga en manguera 3",
                LocalDateTime.of(2026, 11, 30, 9, 15), estacion, null);
        Incidencia inc015 = new Incidencia(15, "INC-015", "Caja sin cambio",
                LocalDateTime.of(2026, 11, 30, 10, 0), estacion, luis);
        Incidencia inc016 = new Incidencia(16, "INC-016", "Puerta trasera atascada",
                LocalDateTime.of(2026, 11, 30, 11, 30), estacion, null);

        System.out.println("INC-014 al abrir:");
        System.out.print(inc014);
        System.out.println("Pasar a EN_PROCESO sin responsable: "
                + inc014.cambiarEstado(EstadoIncidencia.EN_PROCESO));
        System.out.println("Asignar responsable nulo: " + inc014.asignarResponsable(null));
        System.out.println("Asignar a EMP-007: " + inc014.asignarResponsable(ana));
        System.out.println("Pasar a EN_PROCESO: "
                + inc014.cambiarEstado(EstadoIncidencia.EN_PROCESO));
        System.out.println("Liberar en EN_PROCESO: " + inc014.liberarResponsable());
        System.out.println("Reasignar a EMP-009: " + inc014.asignarResponsable(luis));

        System.out.println("Cerrar INC-016 directamente desde ABIERTA: "
                + inc016.cambiarEstado(EstadoIncidencia.CERRADA));

        Incidencia[] incidencias = { inc014, inc015, inc016 };
        Empleado[] empleados = { ana, luis, marta };
        for (int i = 0; i < empleados.length; i++) {
            int total = 0;
            for (int j = 0; j < incidencias.length; j++) {
                if (incidencias[j].getResponsable() == empleados[i]) {
                    total++;
                }
            }
            System.out.println(empleados[i].getNumeroInterno()
                    + " es responsable de " + total + " incidencia(s)");
        }

        System.out.println("Volver a ABIERTA: "
                + inc014.cambiarEstado(EstadoIncidencia.ABIERTA));
        System.out.println("Liberar en ABIERTA: " + inc014.liberarResponsable());
        System.out.println("Cerrar INC-014: " + inc014.cambiarEstado(EstadoIncidencia.CERRADA));
        System.out.println("Reabrir INC-014: " + inc014.cambiarEstado(EstadoIncidencia.ABIERTA));
        System.out.println("Asignar tras cerrar: " + inc014.asignarResponsable(ana));

        System.out.println();
        for (int i = 0; i < incidencias.length; i++) {
            System.out.print(incidencias[i]);
        }
    }
}
