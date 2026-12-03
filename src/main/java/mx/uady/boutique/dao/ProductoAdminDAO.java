package mx.uady.boutique.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import mx.uady.boutique.model.Producto;
import mx.uady.boutique.model.ProductoSucursal;

/**
 * Alta y edición de productos desde el panel del administrador de sucursal (tabla {@code productos}).
 * <p>
 * Todos los métodos lanzan {@link SQLException} si falla la consulta.
 */
public class ProductoAdminDAO {

    /**
     * Productos presentes en la sucursal con el total de sus existencias ahí.
     *
     * @param idSucursal sucursal del administrador
     * @return productos ordenados por nombre
     */
    public List<ProductoSucursal> productosDeSucursal(int idSucursal) throws SQLException {
        List<ProductoSucursal> lista = new ArrayList<>();
        String sql = "SELECT p.id_producto, p.nombre, p.descripcion, p.precio, p.imagen, p.id_categoria, c.nombre, "
                + "SUM(i.existencias), COUNT(i.talla) "
                + "FROM inventario i JOIN productos p ON p.id_producto = i.id_producto "
                + "JOIN categorias c ON c.id_categoria = p.id_categoria "
                + "WHERE i.id_sucursal = ? GROUP BY p.id_producto ORDER BY p.nombre";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSucursal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductoSucursal p = new ProductoSucursal();
                    p.setId(rs.getInt(1));
                    p.setNombre(rs.getString(2));
                    p.setDescripcion(rs.getString(3));
                    p.setPrecio(rs.getDouble(4));
                    p.setImagen(rs.getString(5));
                    p.setIdCategoria(rs.getInt(6));
                    p.setCategoria(rs.getString(7));
                    p.setExistencias(rs.getInt(8));
                    p.setTallas(rs.getInt(9));
                    p.setDisponibilidad(null);
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    /**
     * Productos activos del catálogo que la sucursal aún no ofrece (solo id y nombre),
     * para la opción "Agregar producto existente".
     *
     * @param idSucursal sucursal del administrador
     * @return productos ordenados por nombre
     */
    public List<Producto> productosFueraDeSucursal(int idSucursal) throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.id_producto, p.nombre FROM productos p WHERE p.activo = 1 AND NOT EXISTS "
                + "(SELECT 1 FROM inventario i WHERE i.id_producto = p.id_producto AND i.id_sucursal = ?) ORDER BY p.nombre";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSucursal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Producto p = new Producto();
                    p.setId(rs.getInt(1));
                    p.setNombre(rs.getString(2));
                    p.setDisponibilidad(null);
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    /**
     * Inserta el producto como activo.
     *
     * @param producto nombre, descripción, precio, imagen y categoría ya validados
     * @return id generado del producto
     */
    public int crear(Producto producto) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO productos (nombre, descripcion, precio, imagen, id_categoria, activo) VALUES (?, ?, ?, ?, ?, 1)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getDescripcion());
            ps.setDouble(3, producto.getPrecio());
            ps.setString(4, producto.getImagen());
            ps.setInt(5, producto.getIdCategoria());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * Guarda los cambios de nombre, descripción, precio, imagen y categoría de un producto.
     *
     * @param producto producto con su id y los datos nuevos
     */
    public void actualizar(Producto producto) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE productos SET nombre = ?, descripcion = ?, precio = ?, imagen = ?, id_categoria = ? WHERE id_producto = ?")) {
            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getDescripcion());
            ps.setDouble(3, producto.getPrecio());
            ps.setString(4, producto.getImagen());
            ps.setInt(5, producto.getIdCategoria());
            ps.setInt(6, producto.getId());
            ps.executeUpdate();
        }
    }
}
