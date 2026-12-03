package mx.uady.boutique.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import mx.uady.boutique.model.Sucursal;

/**
 * Acceso a la tabla {@code sucursales}: nombre, campus, dirección, enlace de Google Maps,
 * horario, formas de pago y si está activa.
 * <p>
 * Todos los métodos lanzan {@link SQLException} si falla la consulta.
 */
public class SucursalDAO {

    private static final String COLUMNAS =
            "SELECT id_sucursal, nombre, campus, direccion, url_mapa, horario, pagos, activa FROM sucursales ";

    /**
     * Sucursales activas, las que puede escoger el cliente en el catálogo y el carrito.
     *
     * @return sucursales activas en orden de id
     */
    public List<Sucursal> listarActivas() throws SQLException {
        return listar(true);
    }

    /**
     * Todas las sucursales (activas e inactivas) para el administrador principal.
     *
     * @return sucursales en orden de id
     */
    public List<Sucursal> listarTodas() throws SQLException {
        return listar(false);
    }

    private List<Sucursal> listar(boolean soloActivas) throws SQLException {
        List<Sucursal> lista = new ArrayList<>();
        String sql = COLUMNAS + (soloActivas ? "WHERE activa = 1 " : "") + "ORDER BY id_sucursal";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /**
     * Sucursal activa leída dentro de la transacción del pedido.
     *
     * @param con        conexión de la transacción del pedido
     * @param idSucursal sucursal escogida por el cliente
     * @return la sucursal, o {@code null} si no existe o está inactiva
     */
    public Sucursal buscarActiva(Connection con, int idSucursal) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(COLUMNAS + "WHERE id_sucursal = ? AND activa = 1")) {
            ps.setInt(1, idSucursal);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Convierte la fila actual del ResultSet en una Sucursal. */
    static Sucursal mapear(ResultSet rs) throws SQLException {
        Sucursal s = new Sucursal(rs.getInt("id_sucursal"), rs.getString("nombre"));
        s.setCampus(rs.getString("campus"));
        s.setDireccion(rs.getString("direccion"));
        s.setUrlMapa(rs.getString("url_mapa"));
        s.setHorario(rs.getString("horario"));
        s.setPagos(rs.getString("pagos"));
        s.setActiva(rs.getInt("activa") == 1);
        return s;
    }

    /**
     * Nombre de una sucursal, activa o no.
     *
     * @param idSucursal sucursal a consultar
     * @return el nombre, o {@code null} si no existe
     */
    public String nombreDe(int idSucursal) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement("SELECT nombre FROM sucursales WHERE id_sucursal = ?")) {
            ps.setInt(1, idSucursal);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    /**
     * Indica si ya hay una sucursal con ese nombre, para no crear duplicados.
     *
     * @param nombre nombre a revisar
     * @return {@code true} si ya existe
     */
    public boolean existeNombre(String nombre) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM sucursales WHERE nombre = ?")) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Da de alta una sucursal activa con su dirección, enlace de mapa, horario y pagos.
     *
     * @param sucursal datos de la sucursal; el id se ignora porque lo genera la base
     */
    public void crear(Sucursal sucursal) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement("INSERT INTO sucursales "
                     + "(nombre, campus, direccion, url_mapa, horario, pagos, activa) VALUES (?, ?, ?, ?, ?, ?, 1)")) {
            ps.setString(1, sucursal.getNombre());
            ps.setString(2, sucursal.getCampus());
            ps.setString(3, sucursal.getDireccion());
            ps.setString(4, sucursal.getUrlMapa());
            ps.setString(5, sucursal.getHorario());
            ps.setString(6, sucursal.getPagos());
            ps.executeUpdate();
        }
    }

    /**
     * Activa o da de baja lógica una sucursal. Inactiva, deja de aparecer en la tienda
     * pero conserva sus pedidos e inventario.
     *
     * @param idSucursal sucursal a cambiar
     * @param activa     {@code true} para activar, {@code false} para desactivar
     */
    public void cambiarActiva(int idSucursal, boolean activa) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement("UPDATE sucursales SET activa = ? WHERE id_sucursal = ?")) {
            ps.setInt(1, activa ? 1 : 0);
            ps.setInt(2, idSucursal);
            ps.executeUpdate();
        }
    }
}
