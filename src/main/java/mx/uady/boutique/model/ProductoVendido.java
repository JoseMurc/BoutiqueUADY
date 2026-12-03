package mx.uady.boutique.model;

/** Renglón del reporte de productos más vendidos de una sucursal. */
public class ProductoVendido {

    private String nombre;
    private int unidades;
    private double importe;

    /**
     * Crea un renglón del reporte.
     *
     * @param nombre   nombre del producto
     * @param unidades piezas vendidas (sin pedidos cancelados)
     * @param importe  dinero vendido (cantidad × precio unitario)
     */
    public ProductoVendido(String nombre, int unidades, double importe) {
        this.nombre = nombre;
        this.unidades = unidades;
        this.importe = importe;
    }

    public String getNombre() { return nombre; }
    public int getUnidades() { return unidades; }
    public double getImporte() { return importe; }
}
