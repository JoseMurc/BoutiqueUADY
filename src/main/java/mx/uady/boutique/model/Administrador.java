package mx.uady.boutique.model;

/** Cuenta del panel de administración (tabla administradores): llave, principal o sucursal. */
public class Administrador {

    /** Cuenta llave: desde el login de la tienda da acceso al login del panel. */
    public static final String ROL_LLAVE = "llave";
    /** Administrador principal: gestiona sucursales y cuentas de sucursal. */
    public static final String ROL_PRINCIPAL = "principal";
    /** Administrador de sucursal: gestiona productos, inventario y pedidos de su sucursal. */
    public static final String ROL_SUCURSAL = "sucursal";

    private int idAdmin;
    private String nombre;
    private String correo;
    /** {@code transient}: el hash nunca se incluye en el JSON que recibe el navegador. */
    private transient String passwordHash;
    private String rol;
    /** Sucursal asignada; {@code null} para la cuenta llave y el administrador principal. */
    private Integer idSucursal;
    private String sucursal;
    private boolean activo;

    public Administrador() {
    }

    public int getIdAdmin() { return idAdmin; }
    public void setIdAdmin(int idAdmin) { this.idAdmin = idAdmin; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public Integer getIdSucursal() { return idSucursal; }
    public void setIdSucursal(Integer idSucursal) { this.idSucursal = idSucursal; }

    public String getSucursal() { return sucursal; }
    public void setSucursal(String sucursal) { this.sucursal = sucursal; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    /**
     * Indica si la cuenta es del administrador principal.
     *
     * @return {@code true} si el rol es {@value #ROL_PRINCIPAL}
     */
    public boolean esPrincipal() { return ROL_PRINCIPAL.equals(rol); }
}
