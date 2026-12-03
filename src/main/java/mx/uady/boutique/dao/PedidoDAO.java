package mx.uady.boutique.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import mx.uady.boutique.model.DetallePedido;
import mx.uady.boutique.model.Pedido;
import mx.uady.boutique.model.Sucursal;

/**
 * Acceso a las tablas {@code pedidos} y {@code detalle_pedido}.
 * Los métodos que reciben una {@link Connection} trabajan dentro de la transacción
 * que abre {@code PedidoService} al confirmar un pedido.
 * Todos lanzan {@link SQLException} si falla la consulta.
 */
public class PedidoDAO {

    /**
     * Pedido con sus renglones y los datos de su sucursal, solo si pertenece al usuario.
     * Así un usuario no puede ver el pedido de otro cambiando el id en la URL.
     *
     * @param idPedido  ID global del pedido
     * @param idUsuario usuario con sesión
     * @return el pedido, o {@code null} si no existe o es de otro usuario
     */
    public Pedido buscarDeUsuario(int idPedido, int idUsuario) throws SQLException {
        String sql = "SELECT p.id_pedido, p.numero_usuario, p.id_usuario, CONCAT(u.nombre, ' ', u.apellidos) AS cliente, "
                + "p.fecha, p.total, p.estado, s.id_sucursal, s.nombre, s.campus, s.direccion, s.url_mapa, "
                + "s.horario, s.pagos, s.activa "
                + "FROM pedidos p JOIN usuarios u ON u.id_usuario = p.id_usuario "
                + "JOIN sucursales s ON s.id_sucursal = p.id_sucursal "
                + "WHERE p.id_pedido = ? AND p.id_usuario = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Sucursal sucursal = SucursalDAO.mapear(rs);
                Pedido pedido = new Pedido();
                pedido.setIdPedido(rs.getInt("id_pedido"));
                pedido.setNumeroUsuario(rs.getInt("numero_usuario"));
                pedido.setIdUsuario(rs.getInt("id_usuario"));
                pedido.setCliente(rs.getString("cliente"));
                pedido.setIdSucursal(sucursal.getId());
                pedido.setSucursal(sucursal.getNombre());
                pedido.setDatosSucursal(sucursal);
                pedido.setFecha(rs.getTimestamp("fecha"));
                pedido.setTotal(rs.getDouble("total"));
                pedido.setEstado(rs.getString("estado"));
                pedido.setDetalles(detallesDe(con, idPedido));
                return pedido;
            }
        }
    }

    /**
     * Pedidos del usuario, el más reciente primero (sin renglones), para Mis pedidos.
     *
     * @param idUsuario usuario con sesión
     * @return historial de pedidos
     */
    public List<Pedido> listarDeUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT p.id_pedido, p.numero_usuario, p.id_sucursal, s.nombre, p.fecha, p.total, p.estado "
                + "FROM pedidos p JOIN sucursales s ON s.id_sucursal = p.id_sucursal "
                + "WHERE p.id_usuario = ? ORDER BY p.id_pedido DESC";
        List<Pedido> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pedido p = new Pedido();
                    p.setIdPedido(rs.getInt(1));
                    p.setNumeroUsuario(rs.getInt(2));
                    p.setIdUsuario(idUsuario);
                    p.setIdSucursal(rs.getInt(3));
                    p.setSucursal(rs.getString(4));
                    p.setFecha(rs.getTimestamp(5));
                    p.setTotal(rs.getDouble(6));
                    p.setEstado(rs.getString(7));
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    /**
     * Siguiente número de pedido personal del usuario (1 si es su primer pedido).
     * Bloquea los pedidos del usuario hasta el fin de la transacción para no repetir el número.
     *
     * @param con       conexión de la transacción del pedido
     * @param idUsuario usuario que confirma el pedido
     * @return {@code MAX(numero_usuario) + 1} de sus pedidos
     */
    public int siguienteNumeroDeUsuario(Connection con, int idUsuario) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COALESCE(MAX(numero_usuario), 0) + 1 FROM pedidos WHERE id_usuario = ? FOR UPDATE")) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 1;
            }
        }
    }

    /**
     * Inserta el pedido y sus renglones dentro de la transacción del pedido.
     *
     * @param con    conexión de la transacción del pedido
     * @param pedido pedido con usuario, número personal, sucursal, total, estado y renglones
     * @return el ID global generado por {@code AUTO_INCREMENT}
     */
    public int insertar(Connection con, Pedido pedido) throws SQLException {
        int idPedido;
        try (PreparedStatement ps = con.prepareStatement("INSERT INTO pedidos "
                + "(id_usuario, numero_usuario, id_sucursal, total, estado) VALUES (?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pedido.getIdUsuario());
            ps.setInt(2, pedido.getNumeroUsuario());
            ps.setInt(3, pedido.getIdSucursal());
            ps.setDouble(4, pedido.getTotal());
            ps.setString(5, pedido.getEstado());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                idPedido = rs.getInt(1);
            }
        }
        try (PreparedStatement ps = con.prepareStatement("INSERT INTO detalle_pedido "
                + "(id_pedido, id_producto, talla, cantidad, precio_unitario) VALUES (?, ?, ?, ?, ?)")) {
            for (DetallePedido d : pedido.getDetalles()) {
                ps.setInt(1, idPedido);
                ps.setInt(2, d.getIdProducto());
                ps.setString(3, d.getTalla());
                ps.setInt(4, d.getCantidad());
                ps.setDouble(5, d.getPrecioUnitario());
                ps.executeUpdate();
            }
        }
        return idPedido;
    }

    private List<DetallePedido> detallesDe(Connection con, int idPedido) throws SQLException {
        String sql = "SELECT d.id_producto, pr.nombre, d.talla, d.cantidad, d.precio_unitario "
                + "FROM detalle_pedido d JOIN productos pr ON pr.id_producto = d.id_producto "
                + "WHERE d.id_pedido = ? ORDER BY pr.nombre, d.talla";
        List<DetallePedido> lista = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetallePedido d = new DetallePedido();
                    d.setIdProducto(rs.getInt(1));
                    d.setNombre(rs.getString(2));
                    d.setTalla(rs.getString(3));
                    d.setCantidad(rs.getInt(4));
                    d.setPrecioUnitario(rs.getDouble(5));
                    lista.add(d);
                }
            }
        }
        return lista;
    }
}
