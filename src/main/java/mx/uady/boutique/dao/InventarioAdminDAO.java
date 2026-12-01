package mx.uady.boutique.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mx.uady.boutique.model.Disponibilidad;
import mx.uady.boutique.model.InventarioProducto;

/** Existencias por talla que captura el administrador de cada sucursal. */
public class InventarioAdminDAO {

    public static final String[] TALLAS = {"XS", "S", "M", "L", "XL", "2XL"};

    /** Inventario de una sucursal agrupado por producto, con sus tallas en orden XS a 2XL. */
    public List<InventarioProducto> inventarioDe(int idSucursal) throws SQLException {
        Map<Integer, InventarioProducto> porProducto = new LinkedHashMap<>();
        String sql = "SELECT p.id_producto, p.nombre, p.precio, p.activo, i.talla, i.existencias "
                + "FROM inventario i JOIN productos p ON p.id_producto = i.id_producto "
                + "WHERE i.id_sucursal = ? ORDER BY p.nombre, FIELD(i.talla, '', 'XS', 'S', 'M', 'L', 'XL', '2XL')";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSucursal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt(1);
                    InventarioProducto producto = porProducto.get(id);
                    if (producto == null) {
                        producto = new InventarioProducto(id, rs.getString(2), rs.getDouble(3), rs.getInt(4) == 1);
                        porProducto.put(id, producto);
                    }
                    producto.getTallas().add(new Disponibilidad(id, idSucursal, null, rs.getString(5), rs.getInt(6)));
                }
            }
        }
        return new ArrayList<>(porProducto.values());
    }

    /** Guarda varias existencias (producto, talla, cantidad) de una sucursal en una sola transacción. */
    public void guardarExistencias(int idSucursal, List<Disponibilidad> filas) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE inventario SET existencias = ? WHERE id_producto = ? AND id_sucursal = ? AND talla = ?")) {
                for (Disponibilidad fila : filas) {
                    ps.setInt(1, Math.max(0, fila.getExistencias()));
                    ps.setInt(2, fila.getIdProducto());
                    ps.setInt(3, idSucursal);
                    ps.setString(4, fila.getTalla());
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Crea o actualiza una fila de inventario. */
    public void guardarFila(int idProducto, int idSucursal, String talla, int existencias) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO inventario (id_producto, id_sucursal, talla, existencias) VALUES (?, ?, ?, ?) "
                     + "ON DUPLICATE KEY UPDATE existencias = VALUES(existencias)")) {
            ps.setInt(1, idProducto);
            ps.setInt(2, idSucursal);
            ps.setString(3, talla);
            ps.setInt(4, Math.max(0, existencias));
            ps.executeUpdate();
        }
    }

    /** Crea en cero (si no existen) las filas de inventario de un producto en una sucursal. */
    public void crearFilasEnCero(int idProducto, int idSucursal, boolean conTallas) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT IGNORE INTO inventario (id_producto, id_sucursal, talla, existencias) VALUES (?, ?, ?, 0)")) {
            for (String talla : conTallas ? TALLAS : new String[]{""}) {
                ps.setInt(1, idProducto);
                ps.setInt(2, idSucursal);
                ps.setString(3, talla);
                ps.executeUpdate();
            }
        }
    }

    public boolean productoEnSucursal(int idProducto, int idSucursal) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT 1 FROM inventario WHERE id_producto = ? AND id_sucursal = ? LIMIT 1")) {
            ps.setInt(1, idProducto);
            ps.setInt(2, idSucursal);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Baja en la sucursal: quita el inventario del producto solo en esa sucursal. */
    public void quitarProductoDeSucursal(int idProducto, int idSucursal) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM inventario WHERE id_producto = ? AND id_sucursal = ?")) {
            ps.setInt(1, idProducto);
            ps.setInt(2, idSucursal);
            ps.executeUpdate();
        }
    }
}
