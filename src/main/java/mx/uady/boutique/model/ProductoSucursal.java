package mx.uady.boutique.model;

/** Producto ofrecido por una sucursal con el total de sus existencias ahí y cuántas tallas maneja. */
public class ProductoSucursal extends Producto {

    private int existencias;
    private int tallas;

    /**
     * Piezas del producto en la sucursal, sumando todas sus tallas.
     *
     * @return total de existencias
     */
    public int getExistencias() { return existencias; }
    public void setExistencias(int existencias) { this.existencias = existencias; }

    /**
     * Cuántas tallas maneja el producto en la sucursal (no la lista de tallas).
     *
     * @return número de filas de inventario del producto en la sucursal
     */
    public int getTallas() { return tallas; }
    public void setTallas(int tallas) { this.tallas = tallas; }
}
