package mx.uady.boutique.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Atributos de sesión y cookie del saludo (los mismos nombres que usaba PHP).
 * <p>
 * Las páginas .html no pueden leer la sesión del servidor, así que al iniciar sesión se crea
 * la cookie {@code usuario_nombre} (visible para JavaScript, vive hasta cerrar el navegador).
 * script.js la lee para mostrar «Hola, nombre» y carrito.js para saber si hay sesión.
 */
public final class SesionUtil {

    /** Atributo de sesión con el id del cliente. */
    public static final String USUARIO_ID = "usuario_id";
    /** Atributo de sesión con el nombre del cliente. */
    public static final String USUARIO_NOMBRE = "usuario_nombre";
    /** Cookie con el nombre para el saludo de las páginas .html; no da acceso a nada. */
    public static final String COOKIE_NOMBRE = "usuario_nombre";

    private SesionUtil() {
    }

    /**
     * Indica si hay un cliente con sesión iniciada.
     *
     * @param request petición
     * @return {@code true} si la sesión tiene {@value #USUARIO_ID}
     */
    public static boolean haySesion(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        return sesion != null && sesion.getAttribute(USUARIO_ID) != null;
    }

    /**
     * Id del usuario con sesión. Las rutas privadas ya pasaron por AutenticacionFilter,
     * así que la sesión existe (refactorización 9: antes cada servlet repetía este cast).
     *
     * @param request petición de una ruta privada
     * @return id del usuario guardado en la sesión
     */
    public static int idUsuario(HttpServletRequest request) {
        return ((Number) request.getSession(false).getAttribute(USUARIO_ID)).intValue();
    }

    /** Indica si el navegador ya envió la cookie del saludo. */
    static boolean hayCookieNombre(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return false;
        }
        for (Cookie c : cookies) {
            if (COOKIE_NOMBRE.equals(c.getName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Crea la cookie del saludo. El valor se codifica como {@code rawurlencode} de PHP
     * (espacios como %20) para que {@code decodeURIComponent} lo lea bien.
     */
    static void crearCookieNombre(HttpServletResponse response, String nombre) {
        String valor = URLEncoder.encode(nombre, StandardCharsets.UTF_8).replace("+", "%20");
        Cookie cookie = new Cookie(COOKIE_NOMBRE, valor);
        cookie.setPath("/");
        cookie.setMaxAge(-1);          // cookie de sesión: se borra al cerrar el navegador
        cookie.setHttpOnly(false);     // JavaScript necesita leerla
        cookie.setAttribute("SameSite", "Lax");
        response.addCookie(cookie);
    }

    /** Borra la cookie del saludo. */
    static void borrarCookieNombre(HttpServletResponse response) {
        Cookie cookie = new Cookie(COOKIE_NOMBRE, "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
}
