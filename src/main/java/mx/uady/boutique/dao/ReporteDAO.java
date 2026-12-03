package mx.uady.boutique.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import mx.uady.boutique.model.EstadoPedido;
import mx.uady.boutique.model.ProductoVendido;
import mx.uady.boutique.model.ResumenVentas;

/**
 * Reportes del panel de administración: ventas por estado, agotados y más vendidos.
 * <p>
 * Todos los métodos lanzan {@link SQLException} si falla la consulta.
 */
public class ReporteDAO {

    /**
     * Pedidos por estado y total vendido (sin cancelados).
     *
     * @param idSucursal sucursal a consultar; 0 = todas las sucursales
     * @return resumen con todos los estados, aunque tengan 0 pedidos
     */
    public ResumenVentas resumenVentas(int idSucursal) throws SQLException {
        ResumenVentas resumen = new ResumenVentas();
        String sql = "SELECT estado, COUNT(*), SUM(total) FROM pedidos "
                + (idSucursal > 0 ? "WHERE id_sucursal = ? " : "") + "GROUP BY estado";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (idSucursal > 0) {
                ps.setInt(1, idSucursal);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String estado = rs.getString(1);
                    int cantidad = rs.getInt(2);
                    resumen.getPorEstado().put(estado, cantidad);
                    resumen.setPedidos(resumen.getPedidos() + cantidad);
                    if (!EstadoPedido.CANCELADO.valor().equals(estado)) {
                        resumen.setVentas(resumen.getVentas() + rs.getDouble(3));
                    }
                }
            }
        }
        return resumen;
    }

    /**
     * Cuenta las filas de inventario agotadas (existencias en 0) de una sucursal.
     *
     * @param idSucursal sucursal a consultar
     * @return número de combinaciones producto/talla agotadas
     */
    public int contarAgotados(int idSucursal) throws SQLException {
        return contar("SELECT COUNT(*) FROM inventario WHERE id_sucursal = ? AND existencias = 0", idSucursal);
    }

    /**
     * Cuenta los productos activos que ofrece una sucursal.
     *
     * @param idSucursal sucursal a consultar
     * @return número de productos distintos con inventario en la sucursal
     */
    public int contarProductosDeSucursal(int idSucursal) throws SQLException {
        return contar("SELECT COUNT(DISTINCT i.id_producto) FROM inventario i JOIN productos p ON p.id_producto = i.id_producto "
                + "WHERE i.id_sucursal = ? AND p.activo = 1", idSucursal);
    }

    private int contar(String sql, int idSucursal) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSucursal);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Diez productos más vendidos de una sucursal (sin pedidos cancelados).
     *
     * @param idSucursal sucursal a consultar
     * @return productos ordenados por unidades vendidas, de mayor a menor
     */
    public List<ProductoVendido> masVendidos(int idSucursal) throws SQLException {
        List<ProductoVendido> lista = new ArrayList<>();
        String sql = "SELECT pr.nombre, SUM(d.cantidad), SUM(d.cantidad * d.precio_unitario) "
                + "FROM detalle_pedido d JOIN pedidos p ON p.id_pedido = d.id_pedido "
                + "JOIN productos pr ON pr.id_producto = d.id_producto "
                + "WHERE p.id_sucursal = ? AND p.estado <> ? GROUP BY pr.id_producto ORDER BY 2 DESC LIMIT 10";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSucursal);
            ps.setString(2, EstadoPedido.CANCELADO.valor());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ProductoVendido(rs.getString(1), rs.getInt(2), rs.getDouble(3)));
                }
            }
        }
        return lista;
    }
}
