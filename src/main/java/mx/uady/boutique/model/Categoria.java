package mx.uady.boutique.model;

/** Categoría de productos (tabla {@code categorias}): playeras, sudaderas, gorras, accesorios. */
public class Categoria {

    private int id;
    private String nombre;

    public Categoria() {
    }

    /**
     * Crea una categoría con sus datos.
     *
     * @param id     identificador de la categoría
     * @param nombre nombre que se muestra en el catálogo
     */
    public Categoria(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
