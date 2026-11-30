import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DemostracionVentas {

    public static void main(String[] args) {
        FichaFacturacion ficha = new FichaFacturacion(1, "CFG-001", "A", 1, "Gracias");
        Estacion estacion = new Estacion(1, "EST-001", "Gasolinera Centro", "Calle Mayor 1",
                "600111111", LocalDate.of(2020, 1, 1), ficha);
        Empleado cajera = new Empleado(1, "EMP-001", "1111AAA", "Laura", "600222222",
                "laura@correo.es", LocalDate.of(2021, 3, 1), estacion, null);
        Cliente ana = new Cliente(1, "CLI-001", "Ana", "600333333", "1111AAA");

        Producto refresco = new ProductoEnvasado(1, "PROD-001", "Refresco 33 cl",
                new BigDecimal("1.50"), EstadoProducto.EN_VENTA, "33 cl");
        Producto almendras = new ProductoGranel(2, "PROD-002", "Almendras",
                new BigDecimal("12.00"), EstadoProducto.EN_VENTA, 3);

        Venta venta = new Venta(1, ficha.generarNumeroTicket(),
                LocalDateTime.of(2026, 6, 15, 10, 30), estacion, cajera, ana);

        System.out.println("Línea 1: " + venta.agregarLinea(1, refresco,
                new BigDecimal("2"), refresco.getPrecioVenta()));
        System.out.println("Línea 2: " + venta.agregarLinea(2, almendras,
                new BigDecimal("1.500"), almendras.getPrecioVenta()));
        System.out.println("Orden repetido: " + venta.agregarLinea(2, refresco,
                new BigDecimal("1"), refresco.getPrecioVenta()));
        System.out.println("Cantidad inválida: " + venta.agregarLinea(3, refresco,
                new BigDecimal("1.500"), refresco.getPrecioVenta()));
        System.out.println("Total: " + venta.calcularTotal());

        System.out.println("Pago 10,00: " + venta.agregarPago(new Pagos(1,
                new BigDecimal("10.00"), LocalDateTime.of(2026, 6, 15, 10, 31), MedioPago.EFECTIVO)));
        System.out.println("Confirmar con 10,00: " + venta.confirmarPago());

        System.out.println("Pago 11,00: " + venta.agregarPago(new Pagos(2,
                new BigDecimal("11.00"), LocalDateTime.of(2026, 6, 15, 10, 32), MedioPago.TARJETA)));
        System.out.println("Pagado calculado: " + venta.calcularImportePagado());
        System.out.println("Confirmar con 21,00: " + venta.confirmarPago());
        System.out.println("Estado final: " + venta.getEstado());
        System.out.println(venta);
        for (int i = 0; i < venta.getLineas().size(); i++) {
            System.out.print(venta.getLineas().get(i));
        }
        for (int i = 0; i < venta.getPagos().size(); i++) {
            System.out.print(venta.getPagos().get(i));
        }
    }
}
