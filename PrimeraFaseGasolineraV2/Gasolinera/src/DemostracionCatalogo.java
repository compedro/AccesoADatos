import java.math.BigDecimal;

public class DemostracionCatalogo {

    public static void main(String[] args) {
        Producto refresco = new ProductoEnvasado(1, "PROD-001", "Refresco 33 cl",
                new BigDecimal("1.50"), EstadoProducto.EN_VENTA, "33 cl");
        Producto almendras = new ProductoGranel(2, "PROD-002", "Almendras",
                new BigDecimal("12.00"), EstadoProducto.EN_VENTA, 3);

        Proveedor norte = new Proveedor(1, "PRO-001", "B12345678",
                "Distribuidora Norte, S.L.", "600333333", "pedidos@norte.es");

        AcuerdoProveedorProducto acuerdoRefresco = new AcuerdoProveedorProducto(
                1, norte, refresco, "DN-330", new BigDecimal("0.85"), 2);
        System.out.println("Alta acuerdo refresco: " + norte.agregarAcuerdo(acuerdoRefresco));

        AcuerdoProveedorProducto duplicado = new AcuerdoProveedorProducto(
                2, norte, refresco, "DN-330B", new BigDecimal("0.80"), 3);
        System.out.println("Alta acuerdo duplicado: " + norte.agregarAcuerdo(duplicado));

        AcuerdoProveedorProducto acuerdoAlmendras = new AcuerdoProveedorProducto(
                3, norte, almendras, "DN-ALM", new BigDecimal("9.00"), 5);
        System.out.println("Alta acuerdo almendras: " + norte.agregarAcuerdo(acuerdoAlmendras));

        System.out.println("Tiene acuerdo con refresco: " + norte.tieneAcuerdoCon(refresco));
        System.out.println(norte);
        for (int i = 0; i < norte.getAcuerdos().size(); i++) {
            System.out.print(norte.getAcuerdos().get(i));
        }
    }
}
