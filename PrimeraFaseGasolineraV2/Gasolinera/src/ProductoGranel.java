import java.math.BigDecimal;
import java.math.RoundingMode;

public class ProductoGranel extends Producto {

    private int precisionPesada; // número de decimales admitidos al pesar

    public ProductoGranel(Integer idProducto, String referenciaComercial, String descripcion,
                          BigDecimal precioVenta, EstadoProducto estado, int precisionPesada) {
        super(idProducto, referenciaComercial, descripcion, precioVenta, estado);
        this.precisionPesada = precisionPesada;
    }

    @Override
    public boolean validarCantidad(BigDecimal cantidad) {
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        return cantidad.stripTrailingZeros().scale() <= precisionPesada;
    }

    @Override
    public BigDecimal calcularImporte(BigDecimal cantidad) {
        return getPrecioVenta().multiply(cantidad).setScale(2, RoundingMode.HALF_UP);
    }

    public int getPrecisionPesada() {
        return precisionPesada;
    }

    public void setPrecisionPesada(int precisionPesada) {
        this.precisionPesada = precisionPesada;
    }
}
