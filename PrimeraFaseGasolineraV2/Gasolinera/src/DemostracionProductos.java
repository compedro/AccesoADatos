import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class DemostracionProductos {

    public static void main(String[] args) {
        Producto refresco = new ProductoEnvasado(1, "PROD-001", "Refresco 33 cl",
                new BigDecimal("1.50"), EstadoProducto.EN_VENTA, "33 cl");
        Producto almendras = new ProductoGranel(2, "PROD-002", "Almendras",
                new BigDecimal("12.00"), EstadoProducto.EN_VENTA, 3);

        List<Producto> productos = new ArrayList<>();
        productos.add(refresco);
        productos.add(almendras);

        BigDecimal[] cantidades = {
                new BigDecimal("2"),
                new BigDecimal("1.500"),
                new BigDecimal("1.00001")
        };

        for (Producto producto : productos) {
            for (BigDecimal cantidad : cantidades) {
                boolean valida = producto.validarCantidad(cantidad);
                System.out.printf("%-15s %-18s %-10s ", producto.getReferenciaComercial(),
                        producto.getDescripcion(), cantidad);
                if (valida) {
                    System.out.println("válida    importe " + producto.calcularImporte(cantidad));
                } else {
                    System.out.println("rechazada");
                }
            }
        }
    }
}
