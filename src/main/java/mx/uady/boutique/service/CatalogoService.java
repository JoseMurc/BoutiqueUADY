package mx.uady.boutique.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import mx.uady.boutique.dao.InventarioDAO;
import mx.uady.boutique.dao.ProductoDAO;
import mx.uady.boutique.model.Disponibilidad;
import mx.uady.boutique.model.Producto;

/** Catálogo de productos con su disponibilidad por sucursal y talla. */
public class CatalogoService {

    private final ProductoDAO productoDAO;
    private final InventarioDAO inventarioDAO;

    /** Crea el servicio con los DAO reales, conectados a MySQL. */
    public CatalogoService() {
        this(new ProductoDAO(), new InventarioDAO());
    }

    /**
     * Crea el servicio con los DAO indicados (las pruebas usan unos en memoria).
     *
     * @param productoDAO   lectura de productos activos
     * @param inventarioDAO lectura de existencias
     */
    public CatalogoService(ProductoDAO productoDAO, InventarioDAO inventarioDAO) {
        this.productoDAO = productoDAO;
        this.inventarioDAO = inventarioDAO;
    }

    /**
     * Productos filtrados por sucursal y talla. Solo aparecen los productos con al menos
     * una disponibilidad que cumpla el filtro.
     *
     * @param sucursal id de la sucursal; vacío o null = todas las sucursales
     * @param talla    talla pedida; vacío o null = cualquiera
     * @return productos con su disponibilidad filtrada
     * @throws SQLException si falla la base de datos
     */
    public List<Producto> filtrar(String sucursal, String talla) throws SQLException {
        List<Disponibilidad> inventario = inventarioDAO.listarTodas();
        List<Producto> resultado = new ArrayList<>();
        for (Producto producto : productoDAO.listarActivos()) {
            List<Disponibilidad> disponibles = new ArrayList<>();
            for (Disponibilidad d : inventario) {
                if (d.getIdProducto() == producto.getId() && coincide(d, sucursal, talla)) {
                    disponibles.add(d);
                }
            }
            if (!disponibles.isEmpty()) {
                producto.setDisponibilidad(disponibles);
                resultado.add(producto);
            }
        }
        return resultado;
    }

    /**
     * Indica si una disponibilidad cumple el filtro.
     * Sin ningún filtro se muestra todo (incluso agotado, para ver en qué sucursal existe);
     * con cualquier filtro solo cuenta lo que tiene existencias.
     */
    static boolean coincide(Disponibilidad d, String sucursal, String talla) {
        boolean sinSucursal = estaVacio(sucursal);
        boolean sinTalla = estaVacio(talla);
        if (!sinSucursal && !String.valueOf(d.getIdSucursal()).equals(sucursal)) {
            return false;
        }
        if (!sinTalla && !talla.equals(d.getTalla())) {
            return false;
        }
        if (sinSucursal && sinTalla) {
            return true;
        }
        return d.getExistencias() > 0;
    }

    private static boolean estaVacio(String texto) {
        return texto == null || texto.isEmpty();
    }

    /**
     * Un producto con su disponibilidad completa (también la agotada), para la vista de detalle.
     *
     * @param id id del producto
     * @return el producto, o {@code null} si no existe o está inactivo
     * @throws SQLException si falla la base de datos
     */
    public Producto detalle(int id) throws SQLException {
        Producto producto = productoDAO.buscarPorId(id);
        if (producto != null) {
            producto.setDisponibilidad(inventarioDAO.listarPorProducto(id));
        }
        return producto;
    }
}
