import java.util.ArrayList;
import java.util.List;

public class Proveedor {

    private Integer idProveedor; // null = aún no persistido
    private String codigoInterno; // referencia de negocio, única
    private String identificacionFiscal;
    private String razonSocial;
    private String telefono;
    private String email;
    private List<AcuerdoProveedorProducto> acuerdos;

    public Proveedor(Integer idProveedor, String codigoInterno, String identificacionFiscal,
                     String razonSocial, String telefono, String email) {
        this.idProveedor = idProveedor;
        this.codigoInterno = codigoInterno.trim();
        this.identificacionFiscal = identificacionFiscal.trim();
        this.razonSocial = razonSocial.trim();
        this.telefono = telefono.trim();
        this.email = email.trim();
        this.acuerdos = new ArrayList<AcuerdoProveedorProducto>();
    }

    /**
     * El duplicado se decide por la referencia comercial del producto, no por
     * referenciaProveedor: cada proveedor puede usar un código distinto para el mismo producto.
     * Devuelve false sin lanzar excepciones, igual que Campana.inscribir.
     */
    public boolean agregarAcuerdo(AcuerdoProveedorProducto acuerdo) {
        if (acuerdo == null || acuerdo.getProducto() == null) {
            return false;
        }
        if (tieneAcuerdoCon(acuerdo.getProducto())) {
            return false;
        }
        acuerdo.setProveedor(this);
        acuerdos.add(acuerdo);
        return true;
    }

    public boolean tieneAcuerdoCon(Producto producto) {
        if (producto == null || producto.getReferenciaComercial() == null) {
            return false;
        }
        for (int i = 0; i < acuerdos.size(); i++) {
            Producto existente = acuerdos.get(i).getProducto();
            if (existente != null
                    && producto.getReferenciaComercial().equals(existente.getReferenciaComercial())) {
                return true;
            }
        }
        return false;
    }

    public Integer getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(Integer idProveedor) {
        this.idProveedor = idProveedor;
    }

    public String getCodigoInterno() {
        return codigoInterno;
    }

    public void setCodigoInterno(String codigoInterno) {
        this.codigoInterno = codigoInterno.trim();
    }

    public String getIdentificacionFiscal() {
        return identificacionFiscal;
    }

    public void setIdentificacionFiscal(String identificacionFiscal) {
        this.identificacionFiscal = identificacionFiscal.trim();
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email.trim();
    }

    public List<AcuerdoProveedorProducto> getAcuerdos() {
        return acuerdos;
    }

    @Override
    public String toString() {
        return String.format("%-5s %-10s %-12s %-28s %-15s %s%n",
                idProveedor, codigoInterno, identificacionFiscal, razonSocial, telefono, email);
    }
}
