package mx.uady.boutique.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import mx.uady.boutique.model.Administrador;

/**
 * Acceso a la tabla {@code administradores} (cuentas llave, principal y de sucursal).
 * <p>
 * Las operaciones de cambio solo afectan cuentas con rol {@code sucursal}: la cuenta llave y la
 * del administrador principal no se pueden desactivar ni cambiar desde el panel.
 * <p>
 * Todos los métodos usan {@link java.sql.PreparedStatement} y lanzan {@link java.sql.SQLException}
 * si falla la consulta.
 */
public class AdministradorDAO {

    private static final String SELECT = "SELECT a.id_admin, a.nombre, a.correo, a.password_hash, a.rol, "
            + "a.id_sucursal, a.activo, s.nombre AS sucursal "
            + "FROM administradores a LEFT JOIN sucursales s ON s.id_sucursal = a.id_sucursal ";

    /**
     * Busca una cuenta de administrador por su correo, con el nombre de su sucursal.
     *
     * @param correo correo de la cuenta
     * @return la cuenta (activa o no), o {@code null} si no existe
     */
    public Administrador buscarPorCorreo(String correo) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE a.correo = ?")) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * Cuentas principal y de sucursal, primero la principal (la llave no se administra desde el panel).
     *
     * @return lista de cuentas con el nombre de su sucursal
     */
    public List<Administrador> listar() throws SQLException {
        List<Administrador> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SELECT
                     + "WHERE a.rol IN ('principal', 'sucursal') ORDER BY a.rol = 'principal' DESC, a.id_admin");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /**
     * Crea una cuenta activa de administrador de sucursal.
     *
     * @param nombre     nombre del administrador
     * @param correo     correo con el que inicia sesión (debe ser único)
     * @param hash       hash BCrypt de la contraseña
     * @param idSucursal sucursal que va a administrar
     */
    public void crearDeSucursal(String nombre, String correo, String hash, int idSucursal) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO administradores (nombre, correo, password_hash, rol, id_sucursal) VALUES (?, ?, ?, 'sucursal', ?)")) {
            ps.setString(1, nombre);
            ps.setString(2, correo);
            ps.setString(3, hash);
            ps.setInt(4, idSucursal);
            ps.executeUpdate();
        }
    }

    /**
     * Activa o da de baja lógica una cuenta de sucursal.
     *
     * @param idAdmin cuenta a cambiar
     * @param activo  {@code true} para activar, {@code false} para desactivar
     */
    public void cambiarActivo(int idAdmin, boolean activo) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE administradores SET activo = ? WHERE id_admin = ? AND rol = 'sucursal'")) {
            ps.setInt(1, activo ? 1 : 0);
            ps.setInt(2, idAdmin);
            ps.executeUpdate();
        }
    }

    /**
     * Cambia la contraseña de una cuenta de sucursal.
     *
     * @param idAdmin cuenta a cambiar
     * @param hash    hash BCrypt de la nueva contraseña
     */
    public void cambiarPassword(int idAdmin, String hash) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE administradores SET password_hash = ? WHERE id_admin = ? AND rol = 'sucursal'")) {
            ps.setString(1, hash);
            ps.setInt(2, idAdmin);
            ps.executeUpdate();
        }
    }

    /**
     * Cuenta los administradores de sucursal activos, para el resumen del administrador principal.
     *
     * @return número de cuentas activas con rol {@code sucursal}
     */
    public int contarActivosDeSucursal() throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COUNT(*) FROM administradores WHERE rol = 'sucursal' AND activo = 1");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Nombres de los administradores activos de una sucursal.
     *
     * @param idSucursal sucursal a consultar
     * @return nombres separados por coma, o {@code null} si no tiene administradores
     */
    public String nombresDeSucursal(int idSucursal) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT GROUP_CONCAT(nombre SEPARATOR ', ') FROM administradores "
                     + "WHERE rol = 'sucursal' AND activo = 1 AND id_sucursal = ?")) {
            ps.setInt(1, idSucursal);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getString(1) != null ? rs.getString(1) : "";
            }
        }
    }

    private Administrador mapear(ResultSet rs) throws SQLException {
        Administrador a = new Administrador();
        a.setIdAdmin(rs.getInt("id_admin"));
        a.setNombre(rs.getString("nombre"));
        a.setCorreo(rs.getString("correo"));
        a.setPasswordHash(rs.getString("password_hash"));
        a.setRol(rs.getString("rol"));
        int idSuc = rs.getInt("id_sucursal");
        a.setIdSucursal(rs.wasNull() ? null : idSuc);
        a.setActivo(rs.getInt("activo") == 1);
        a.setSucursal(rs.getString("sucursal"));
        return a;
    }
}
