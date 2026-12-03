package mx.uady.boutique.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mx.uady.boutique.exception.CambioEstadoException;
import mx.uady.boutique.model.DetallePedido;
import mx.uady.boutique.model.EstadoPedido;
import mx.uady.boutique.model.PedidoSucursal;

/**
 * Pedidos de una sucursal y su cambio de estado (panel del administrador de sucursal).
 * <p>
 * Todos los métodos lanzan {@link SQLException} si falla la consulta.
 */
public class PedidoAdminDAO {

    /** Mensaje cuando el pedido no existe. */
    public static final String MSG_NO_EXISTE = "El pedido no existe.";
    /** Mensaje cuando el pedido pertenece a otra sucursal. */
    public static final String MSG_OTRA_SUCURSAL = "Ese pedido es de otra sucursal.";
    /** Mensaje cuando se intenta cambiar un pedido ya entregado. */
    public static final String MSG_YA_ENTREGADO = "Un pedido entregado ya no cambia de estado.";

    /**
     * Pedidos de una sucursal con los datos del cliente y sus renglones, el más reciente primero.
     *
     * @param idSucursal sucursal a consultar
     * @param estado     solo los pedidos de este estado, o {@code null} para todos
     * @param limite     máximo de pedidos; 0 = sin límite
     * @return pedidos de la sucursal
     */
    public List<PedidoSucursal> pedidosDeSucursal(int idSucursal, EstadoPedido estado, int limite) throws SQLException {
        String sql = "SELECT p.id_pedido, p.numero_usuario, p.fecha, p.total, p.estado, "
                + "CONCAT(u.nombre, ' ', u.apellidos), u.correo, u.telefono "
                + "FROM pedidos p JOIN usuarios u ON u.id_usuario = p.id_usuario WHERE p.id_sucursal = ? "
                + (estado != null ? "AND p.estado = ? " : "") + "ORDER BY p.id_pedido DESC"
                + (limite > 0 ? " LIMIT " + limite : "");
        Map<Integer, PedidoSucursal> porId = new LinkedHashMap<>();
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        try (Connection con = ConexionBD.obtenerConexion()) {
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idSucursal);
                if (estado != null) {
                    ps.setString(2, estado.valor());
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        PedidoSucursal p = new PedidoSucursal();
                        p.setIdPedido(rs.getInt(1));
                        p.setNumeroUsuario(rs.getInt(2));
                        p.setFecha(formato.format(rs.getTimestamp(3)));
                        p.setTotal(rs.getDouble(4));
                        p.setEstado(rs.getString(5));
                        p.setCliente(rs.getString(6));
                        p.setCorreo(rs.getString(7));
                        p.setTelefono(rs.getString(8));
                        porId.put(p.getIdPedido(), p);
                    }
                }
            }
            if (!porId.isEmpty()) {
                agregarDetalles(con, porId);
            }
        }
        return new ArrayList<>(porId.values());
    }

    /** Llena los renglones de los pedidos listados con una sola consulta. */
    private void agregarDetalles(Connection con, Map<Integer, PedidoSucursal> porId) throws SQLException {
        StringBuilder ids = new StringBuilder();
        for (Integer id : porId.keySet()) {
            ids.append(ids.length() == 0 ? "" : ",").append(id);
        }
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT d.id_pedido, d.id_producto, pr.nombre, d.talla, d.cantidad, d.precio_unitario FROM detalle_pedido d "
                + "JOIN productos pr ON pr.id_producto = d.id_producto WHERE d.id_pedido IN (" + ids + ") ORDER BY pr.nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                DetallePedido d = new DetallePedido();
                d.setIdProducto(rs.getInt(2));
                d.setNombre(rs.getString(3));
                d.setTalla(rs.getString(4));
                d.setCantidad(rs.getInt(5));
                d.setPrecioUnitario(rs.getDouble(6));
                porId.get(rs.getInt(1)).getDetalles().add(d);
            }
        }
    }

    /**
     * Cambia el estado de un pedido de la sucursal en una transacción.
     * Al cancelar regresan las existencias; al reactivar un cancelado se vuelven a descontar.
     *
     * @param idPedido   ID global del pedido
     * @param idSucursal sucursal del administrador
     * @param nuevo      estado al que pasa el pedido
     * @throws SQLException          si falla la base de datos (se deshace la transacción)
     * @throws CambioEstadoException si el pedido no existe, es de otra sucursal o ya fue entregado
     */
    public void cambiarEstado(int idPedido, int idSucursal, EstadoPedido nuevo)
            throws SQLException, CambioEstadoException {
        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                EstadoPedido actual = estadoBloqueado(con, idPedido, idSucursal);
                if (actual == EstadoPedido.ENTREGADO && nuevo != EstadoPedido.ENTREGADO) {
                    throw new CambioEstadoException(MSG_YA_ENTREGADO);
                }
                ajustarExistencias(con, idPedido, idSucursal, actual, nuevo);
                try (PreparedStatement ps = con.prepareStatement("UPDATE pedidos SET estado = ? WHERE id_pedido = ?")) {
                    ps.setString(1, nuevo.valor());
                    ps.setInt(2, idPedido);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException | CambioEstadoException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Estado actual del pedido (fila bloqueada); valida que exista y sea de la sucursal. */
    private EstadoPedido estadoBloqueado(Connection con, int idPedido, int idSucursal)
            throws SQLException, CambioEstadoException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT id_sucursal, estado FROM pedidos WHERE id_pedido = ? FOR UPDATE")) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new CambioEstadoException(MSG_NO_EXISTE);
                }
                if (rs.getInt(1) != idSucursal) {
                    throw new CambioEstadoException(MSG_OTRA_SUCURSAL);
                }
                return EstadoPedido.desde(rs.getString(2));
            }
        }
    }

    /** Al cancelar regresan las piezas al inventario; al reactivar un cancelado se vuelven a descontar. */
    private void ajustarExistencias(Connection con, int idPedido, int idSucursal,
                                    EstadoPedido actual, EstadoPedido nuevo) throws SQLException {
        String ajuste = null;
        if (nuevo == EstadoPedido.CANCELADO && actual != EstadoPedido.CANCELADO) {
            ajuste = "i.existencias + d.cantidad";
        } else if (actual == EstadoPedido.CANCELADO && nuevo != EstadoPedido.CANCELADO) {
            ajuste = "GREATEST(0, i.existencias - d.cantidad)";
        }
        if (ajuste == null) {
            return;
        }
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE inventario i JOIN detalle_pedido d ON d.id_producto = i.id_producto AND d.talla = i.talla "
                + "SET i.existencias = " + ajuste + " WHERE d.id_pedido = ? AND i.id_sucursal = ?")) {
            ps.setInt(1, idPedido);
            ps.setInt(2, idSucursal);
            ps.executeUpdate();
        }
    }
}
