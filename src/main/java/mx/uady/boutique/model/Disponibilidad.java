package mx.uady.boutique.model;

/**
 * Existencias de un producto en una sucursal y talla (una fila de la tabla {@code inventario}).
 * <p>
 * El catálogo la usa para filtrar por sucursal y talla, y el panel para capturar existencias.
 */
public class Disponibilidad {

    /** {@code transient}: no se envía en el JSON porque ya va dentro de su producto. */
    private transient int idProducto;
    private int idSucursal;
    private String sucursal;
    /** Talla (XS a 2XL); cadena vacía si el producto no maneja tallas. */
    private String talla;
    private int existencias;

    public Disponibilidad() {
    }

    /**
     * Crea una disponibilidad con todos sus datos.
     *
     * @param idProducto  producto al que pertenece
     * @param idSucursal  sucursal donde están las existencias
     * @param sucursal    nombre de la sucursal (puede ser {@code null} si no se necesita mostrar)
     * @param talla       talla, o cadena vacía si el producto no maneja tallas
     * @param existencias piezas disponibles
     */
    public Disponibilidad(int idProducto, int idSucursal, String sucursal, String talla, int existencias) {
        this.idProducto = idProducto;
        this.idSucursal = idSucursal;
        this.sucursal = sucursal;
        this.talla = talla;
        this.existencias = existencias;
    }

    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }

    public int getIdSucursal() { return idSucursal; }
    public void setIdSucursal(int idSucursal) { this.idSucursal = idSucursal; }

    public String getSucursal() { return sucursal; }
    public void setSucursal(String sucursal) { this.sucursal = sucursal; }

    public String getTalla() { return talla; }
    public void setTalla(String talla) { this.talla = talla; }

    public int getExistencias() { return existencias; }
    public void setExistencias(int existencias) { this.existencias = existencias; }
}
