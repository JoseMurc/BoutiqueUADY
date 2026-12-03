package mx.uady.boutique.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import mx.uady.boutique.model.Administrador;

/**
 * Sesión del panel de administración. Usa atributos propios (admin_*) que NUNCA se
 * mezclan con la sesión de cliente (usuario_id) ni con la cookie del saludo.
 */
public final class AdminSesion {

    /** Marca del paso 1: la cuenta llave entró en el login de la tienda. */
    public static final String LLAVE = "llave_admin";
    /** Id de la cuenta de administrador con sesión. */
    public static final String ID = "admin_id";
    /** Nombre del administrador con sesión. */
    public static final String NOMBRE = "admin_nombre";
    /** Rol del administrador con sesión. */
    public static final String ROL = "admin_rol";
    /** Id de la sucursal asignada (0 si es principal). */
    public static final String SUCURSAL = "admin_sucursal";
    /** Nombre de la sucursal asignada. */
    public static final String SUCURSAL_NOMBRE = "admin_sucursal_nombre";

    private AdminSesion() {
    }

    /**
     * Indica si ya se pasó el paso 1 (la cuenta llave), requisito para el login del panel.
     *
     * @param request petición
     * @return {@code true} si la sesión tiene la marca de la llave
     */
    public static boolean hayLlave(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        return s != null && Boolean.TRUE.equals(s.getAttribute(LLAVE));
    }

    /**
     * Indica si hay un administrador con sesión iniciada en el panel.
     *
     * @param request petición
     * @return {@code true} si hay sesión de administrador
     */
    public static boolean haySesion(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        return s != null && s.getAttribute(ID) != null;
    }

    /**
     * Indica si el administrador con sesión es el principal.
     *
     * @param request petición
     * @return {@code true} si su rol es principal
     */
    public static boolean esPrincipal(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        return s != null && Administrador.ROL_PRINCIPAL.equals(s.getAttribute(ROL));
    }

    /**
     * Rol del administrador con sesión.
     *
     * @param request petición
     * @return {@code "principal"}, {@code "sucursal"} o {@code null} si no hay sesión
     */
    public static String rol(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        return s == null ? null : (String) s.getAttribute(ROL);
    }

    /**
     * Nombre del administrador con sesión. Solo se usa en rutas que ya pasaron por
     * {@code AdminFilter}, así que la sesión existe.
     *
     * @param request petición del panel
     * @return el nombre del administrador
     */
    public static String nombre(HttpServletRequest request) {
        return (String) request.getSession(false).getAttribute(NOMBRE);
    }

    /**
     * Sucursal asignada al administrador de sucursal. Solo se usa en rutas que ya pasaron
     * por {@code AdminFilter}, así que la sesión existe.
     *
     * @param request petición del panel
     * @return id de la sucursal, o 0 si es el administrador principal
     */
    public static int sucursal(HttpServletRequest request) {
        Object v = request.getSession(false).getAttribute(SUCURSAL);
        return v == null ? 0 : ((Number) v).intValue();
    }

    /**
     * Nombre de la sucursal del administrador con sesión.
     *
     * @param request petición del panel
     * @return el nombre, o cadena vacía si es el administrador principal
     */
    public static String sucursalNombre(HttpServletRequest request) {
        Object v = request.getSession(false).getAttribute(SUCURSAL_NOMBRE);
        return v == null ? "" : (String) v;
    }

    /**
     * Inicia la sesión del panel con un identificador de sesión nuevo (evita fijación de sesión)
     * y quita la marca de la llave, que ya no se necesita.
     *
     * @param request petición
     * @param a       cuenta autenticada por {@code AdminAutenticacionService}
     */
    public static void iniciar(HttpServletRequest request, Administrador a) {
        HttpSession s = request.getSession(true);
        request.changeSessionId();
        s.setAttribute(ID, a.getIdAdmin());
        s.setAttribute(NOMBRE, a.getNombre());
        s.setAttribute(ROL, a.getRol());
        s.setAttribute(SUCURSAL, a.getIdSucursal());
        s.setAttribute(SUCURSAL_NOMBRE, a.getSucursal());
        s.removeAttribute(LLAVE);
    }

    /**
     * Quita los datos del panel de la sesión sin tocar una posible sesión de cliente.
     *
     * @param request petición
     */
    public static void cerrar(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        if (s == null) {
            return;
        }
        for (String k : new String[]{LLAVE, ID, NOMBRE, ROL, SUCURSAL, SUCURSAL_NOMBRE}) {
            s.removeAttribute(k);
        }
    }
}
