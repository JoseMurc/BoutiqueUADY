package mx.uady.boutique.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import mx.uady.boutique.model.Producto;

/**
 * Lectura de productos activos para el catálogo público (tabla {@code productos}
 * con el nombre de su categoría).
 * <p>
 * Todos los métodos lanzan {@link SQLException} si falla la consulta.
 */
public class ProductoDAO {

    private static final String SELECT = "SELECT p.id_producto, p.nombre, p.descripcion, p.precio, p.imagen, "
            + "p.id_categoria, c.nombre AS categoria "
            + "FROM productos p JOIN categorias c ON c.id_categoria = p.id_categoria "
            + "WHERE p.activo = 1";

    /**
     * Productos activos del catálogo, en orden de id y sin disponibilidad.
     *
     * @return productos activos
     */
    public List<Producto> listarActivos() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY p.id_producto");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productos.add(mapear(rs));
            }
        }
        return productos;
    }

    /**
     * Un producto activo por su id.
     *
     * @param id id del producto
     * @return el producto, o {@code null} si no existe o está inactivo
     */
    public Producto buscarPorId(int id) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SELECT + " AND p.id_producto = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Convierte la fila actual del ResultSet (columnas de {@link #SELECT}) en un Producto. */
    private static Producto mapear(ResultSet rs) throws SQLException {
        Producto producto = new Producto();
        producto.setId(rs.getInt(1));
        producto.setNombre(rs.getString(2));
        producto.setDescripcion(rs.getString(3));
        producto.setPrecio(rs.getDouble(4));
        producto.setImagen(rs.getString(5));
        producto.setIdCategoria(rs.getInt(6));
        producto.setCategoria(rs.getString(7));
        return producto;
    }
}
