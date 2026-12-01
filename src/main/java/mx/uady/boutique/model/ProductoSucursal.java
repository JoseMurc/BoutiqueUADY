package mx.uady.boutique.model;

/** Producto ofrecido por una sucursal con el total de sus existencias ahí y cuántas tallas maneja. */
public class ProductoSucursal extends Producto {

    private int existencias;
    private int tallas;

    public int getExistencias() { return existencias; }
    public void setExistencias(int existencias) { this.existencias = existencias; }

    public int getTallas() { return tallas; }
    public void setTallas(int tallas) { this.tallas = tallas; }
}
