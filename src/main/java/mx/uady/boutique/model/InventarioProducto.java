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
    public List<Disponibilidad> getTallas() { return tallas; }

    /** Valor del inventario de este producto: existencias de todas sus tallas × precio. */
    public double valor() {
        double valor = 0;
        for (Disponibilidad t : tallas) {
            valor += t.getExistencias() * precio;
        }
        return valor;
    }
}
