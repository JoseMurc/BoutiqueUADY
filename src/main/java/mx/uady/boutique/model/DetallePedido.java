package mx.uady.boutique.model;

/**
 * Renglón de un pedido (tabla {@code detalle_pedido}).
 * <p>
 * Guarda el precio unitario del momento de la compra, para que el historial y el comprobante
 * no cambien si después cambia el precio del producto.
 */
public class DetallePedido {

    private int idProducto;
    private String nombre;
    /** Talla comprada; cadena vacía en accesorios y gorras, que no tienen talla. */
    private String talla;
    private int cantidad;
    private double precioUnitario;

    public DetallePedido() {
    }

    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTalla() { return talla; }
    public void setTalla(String talla) { this.talla = talla; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }
}
