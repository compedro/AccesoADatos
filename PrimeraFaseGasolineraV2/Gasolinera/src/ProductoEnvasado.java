import java.math.BigDecimal;
import java.math.RoundingMode;

public class ProductoEnvasado extends Producto {

    private String formatoEnvase;

    public ProductoEnvasado(Integer idProducto, String referenciaComercial, String descripcion,
                            BigDecimal precioVenta, EstadoProducto estado, String formatoEnvase) {
        super(idProducto, referenciaComercial, descripcion, precioVenta, estado);
        this.formatoEnvase = formatoEnvase.trim();
    }

    @Override
    public boolean validarCantidad(BigDecimal cantidad) {
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        // stripTrailingZeros: 2.000 pasa a 2 (escala 0); 1.500 pasa a 1.5 (escala 1) y se rechaza.
        return cantidad.stripTrailingZeros().scale() <= 0;
    }

    @Override
    public BigDecimal calcularImporte(BigDecimal cantidad) {
        return getPrecioVenta().multiply(cantidad).setScale(2, RoundingMode.HALF_UP);
    }

    public String getFormatoEnvase() {
        return formatoEnvase;
    }

    public void setFormatoEnvase(String formatoEnvase) {
        this.formatoEnvase = formatoEnvase.trim();
    }
}
