package mx.uady.boutique.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import mx.uady.boutique.controller.SesionUtil;
import mx.uady.boutique.util.JsonUtil;

/**
 * Deja pasar a las rutas privadas del cliente ({@code /api/carrito}, {@code /api/pedidos} y
 * {@code /api/comprobante}) solo a usuarios con sesión.
 * <p>
 * Gracias a este filtro los servlets de esas rutas pueden leer el usuario con
 * {@code SesionUtil.idUsuario} sin volver a comprobar la sesión.
 */
@WebFilter(urlPatterns = {"/api/carrito", "/api/pedidos", "/api/comprobante"})
public class AutenticacionFilter implements Filter {

    /**
     * Continúa hacia el servlet si hay sesión de cliente; si no, responde 401
     * con {@code {"error": "Sin sesion"}}.
     *
     * @param req   petición
     * @param res   respuesta
     * @param chain cadena de filtros que continúa hacia el servlet
     * @throws IOException      si no se puede escribir la respuesta
     * @throws ServletException si falla el servlet de destino
     */
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        if (!SesionUtil.haySesion(request)) {
            JsonUtil.enviar(response, HttpServletResponse.SC_UNAUTHORIZED, JsonUtil.error("Sin sesion"));
            return;
        }
        chain.doFilter(req, res);
    }
}
