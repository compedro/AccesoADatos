import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DemostracionDevoluciones {

    public static void main(String[] args) {
        FichaFacturacion ficha = new FichaFacturacion(1, "CFG-001", "A", 1, "Gracias");
        Estacion estacion = new Estacion(1, "EST-001", "Gasolinera Centro", "Calle Mayor 1",
                "600111111", LocalDate.of(2020, 1, 1), ficha);
        Empleado cajera = new Empleado(1, "EMP-001", "1111AAA", "Laura", "600222222",
                "laura@correo.es", LocalDate.of(2021, 3, 1), estacion, null);

        Producto almendras = new ProductoGranel(2, "PROD-002", "Almendras",
                new BigDecimal("12.00"), EstadoProducto.EN_VENTA, 3);
        Producto refresco = new ProductoEnvasado(1, "PROD-001", "Refresco 33 cl",
                new BigDecimal("1.50"), EstadoProducto.EN_VENTA, "33 cl");

        Venta venta = new Venta(1, "A-0001", LocalDateTime.of(2026, 6, 15, 10, 30),
                estacion, cajera, null);
        venta.agregarLinea(1, almendras, new BigDecimal("1.500"), almendras.getPrecioVenta());
        venta.agregarLinea(2, refresco, new BigDecimal("2"), refresco.getPrecioVenta());

        LineaVenta lineaGranel = venta.getLineas().get(0);
        LineaVenta lineaEnvasado = venta.getLineas().get(1);
        LocalDateTime ahora = LocalDateTime.of(2026, 6, 15, 11, 0);

        System.out.println("Devolución 0,500: " + lineaGranel.registrarDevolucion(
                new BigDecimal("0.500"), "Peso incorrecto", ahora, cajera, false));
        System.out.println("Devolución 0,500: " + lineaGranel.registrarDevolucion(
                new BigDecimal("0.500"), "Producto dañado", ahora, cajera, false));
        System.out.println("Devolución 0,600 (excede): " + lineaGranel.registrarDevolucion(
                new BigDecimal("0.600"), "Error de pesada", ahora, cajera, false));
        System.out.println("Devolución 1,500 en envasado (modalidad): " + lineaEnvasado.registrarDevolucion(
                new BigDecimal("1.500"), "No es lo pedido", ahora, cajera, true));

        System.out.println("Cantidad devuelta: " + lineaGranel.calcularCantidadDevuelta());
        System.out.println("Importe devuelto: " + lineaGranel.calcularImporteDevuelto());
        System.out.println("Importe original de la línea: " + lineaGranel.getImporte());
        System.out.println(lineaGranel);
        for (int i = 0; i < lineaGranel.getDevoluciones().size(); i++) {
            System.out.print(lineaGranel.getDevoluciones().get(i));
        }
    }
}
