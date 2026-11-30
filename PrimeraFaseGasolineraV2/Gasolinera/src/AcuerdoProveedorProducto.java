import java.math.BigDecimal;

public class AcuerdoProveedorProducto {

    private Integer idAcuerdo; // null = aún no persistido
    private Proveedor proveedor;
    private Producto producto;
    private String referenciaProveedor; // código propio del proveedor, distinto de la referencia comercial
    private BigDecimal precioCompra;
    private int plazoEntregaDias;

    public AcuerdoProveedorProducto(Integer idAcuerdo, Proveedor proveedor, Producto producto,
                                    String referenciaProveedor, BigDecimal precioCompra,
                                    int plazoEntregaDias) {
        this.idAcuerdo = idAcuerdo;
        this.proveedor = proveedor;
        this.producto = producto;
        this.referenciaProveedor = referenciaProveedor.trim();
        this.precioCompra = precioCompra;
        this.plazoEntregaDias = plazoEntregaDias;
    }

    public Integer getIdAcuerdo() {
        return idAcuerdo;
    }

    public void setIdAcuerdo(Integer idAcuerdo) {
        this.idAcuerdo = idAcuerdo;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public String getReferenciaProveedor() {
        return referenciaProveedor;
    }

    public void setReferenciaProveedor(String referenciaProveedor) {
        this.referenciaProveedor = referenciaProveedor.trim();
    }

    public BigDecimal getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(BigDecimal precioCompra) {
        this.precioCompra = precioCompra;
    }

    public int getPlazoEntregaDias() {
        return plazoEntregaDias;
    }

    public void setPlazoEntregaDias(int plazoEntregaDias) {
        this.plazoEntregaDias = plazoEntregaDias;
    }

    @Override
    public String toString() {
        String codigoProveedor = proveedor == null ? "-" : proveedor.getCodigoInterno();
        String referenciaProducto = producto == null ? "-" : producto.getReferenciaComercial();
        return String.format("%-5s %-10s %-15s %-12s %-10s %d días%n",
                idAcuerdo, codigoProveedor, referenciaProducto,
                referenciaProveedor, precioCompra, plazoEntregaDias);
    }
}
