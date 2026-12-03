package mx.uady.boutique.model;

import java.util.ArrayList;
import java.util.List;

/** Inventario de un producto en una sucursal: sus existencias por talla. */
public class InventarioProducto {

    private int id;
    private String nombre;
    private double precio;
    private boolean activo;
    private List<Disponibilidad> tallas = new ArrayList<>();

    /**
     * Crea el inventario de un producto, todavía sin tallas.
     *
     * @param id     identificador del producto
     * @param nombre nombre del producto
     * @param precio precio actual
     * @param activo si el producto sigue activo en el catálogo
     */
    public InventarioProducto(int id, String nombre, double precio, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.activo = activo;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public boolean isActivo() { return activo; }
    /**
     * Existencias del producto por talla en la sucursal; la lista se puede modificar para agregar tallas.
     *
     * @return lista de existencias por talla, en orden XS a 2XL
     */
    public List<Disponibilidad> getTallas() { return tallas; }

    /**
     * Valor del inventario de este producto en la sucursal.
     *
     * @return suma de existencias de todas sus tallas multiplicada por el precio
     */
    public double valor() {
        double valor = 0;
        for (Disponibilidad t : tallas) {
            valor += t.getExistencias() * precio;
        }
        return valor;
    }
}
