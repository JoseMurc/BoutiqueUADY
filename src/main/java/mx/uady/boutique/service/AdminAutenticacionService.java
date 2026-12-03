package mx.uady.boutique.service;

import java.sql.SQLException;
import mx.uady.boutique.dao.AdministradorDAO;
import mx.uady.boutique.exception.CredencialesInvalidasException;
import mx.uady.boutique.model.Administrador;
import mx.uady.boutique.util.PasswordUtil;

/**
 * Acceso de administradores en dos pasos:
 * paso 1, la cuenta "llave" en el login de la tienda abre el login de administradores;
 * paso 2, el principal o el de sucursal entran con su propia cuenta.
 */
public class AdminAutenticacionService {

    /** Mensaje genérico: no revela si el correo existe. */
    public static final String MSG_CREDENCIALES = "Correo o contraseña incorrectos.";
    /** Mensaje cuando la cuenta existe pero fue dada de baja. */
    public static final String MSG_DESACTIVADA = "Esta cuenta de administrador está desactivada.";

    private final AdministradorDAO dao;

    /** Crea el servicio con los DAO reales, conectados a MySQL. */
    public AdminAutenticacionService() {
        this(new AdministradorDAO());
    }

    /**
     * Crea el servicio con el DAO indicado (las pruebas usan uno en memoria).
     *
     * @param dao acceso a la tabla {@code administradores}
     */
    public AdminAutenticacionService(AdministradorDAO dao) {
        this.dao = dao;
    }

    /**
     * Paso 1: indica si el correo y la contraseña escritos en el login de la tienda son de la
     * cuenta llave activa. Si lo son, el login lleva al login del panel.
     *
     * @param correo   correo escrito en el login de la tienda
     * @param password contraseña escrita en el login de la tienda
     * @return {@code true} si corresponden a la cuenta llave activa
     * @throws SQLException si falla la base de datos
     */
    public boolean esLlave(String correo, String password) throws SQLException {
        if (correo == null || password == null) {
            return false;
        }
        Administrador a = dao.buscarPorCorreo(correo.trim());
        return a != null && Administrador.ROL_LLAVE.equals(a.getRol()) && a.isActivo()
                && PasswordUtil.verificar(password, a.getPasswordHash());
    }

    /**
     * Paso 2: autentica al administrador principal o de sucursal en el login del panel.
     * La cuenta llave no puede entrar aquí.
     *
     * @param correo   correo de la cuenta
     * @param password contraseña de la cuenta
     * @return la cuenta autenticada, con su rol y su sucursal
     * @throws SQLException                   si falla la base de datos
     * @throws CredencialesInvalidasException si faltan datos, la cuenta no existe, es la llave,
     *                                        la contraseña es incorrecta o la cuenta está desactivada
     */
    public Administrador iniciarSesion(String correo, String password)
            throws SQLException, CredencialesInvalidasException {
        if (correo == null || password == null || correo.trim().isEmpty() || password.isEmpty()) {
            throw new CredencialesInvalidasException("Ingresa tu correo y contraseña de administrador.");
        }
        Administrador a = dao.buscarPorCorreo(correo.trim());
        if (a == null || Administrador.ROL_LLAVE.equals(a.getRol())
                || !PasswordUtil.verificar(password, a.getPasswordHash())) {
            throw new CredencialesInvalidasException(MSG_CREDENCIALES);
        }
        if (!a.isActivo()) {
            throw new CredencialesInvalidasException(MSG_DESACTIVADA);
        }
        return a;
    }
}
