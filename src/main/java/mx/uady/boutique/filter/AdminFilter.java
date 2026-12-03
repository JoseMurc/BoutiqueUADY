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
import mx.uady.boutique.controller.AdminSesion;
import mx.uady.boutique.util.JsonUtil;

/**
 * Protege las APIs del panel ({@code /api/admin/*}): requieren sesión de administrador.
 * <p>
 * La única ruta libre es {@code /api/admin/sesion}, que atiende la llave y el login del panel.
 * El filtro solo revisa que haya sesión; el rol (principal o de sucursal) lo revisa cada
 * servlet con {@code AdminServletBase.exigirPrincipal} y {@code exigirSucursal}.
 */
@WebFilter(urlPatterns = {"/api/admin/*"})
public class AdminFilter implements Filter {

    /**
     * Deja pasar la petición si va a {@code /api/admin/sesion} o si hay sesión de administrador;
     * si no, responde 401 con {@code {"error": "Sin sesion de administrador"}}.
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
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        if (ruta.equals("/api/admin/sesion") || AdminSesion.haySesion(request)) {
            chain.doFilter(req, res);
            return;
        }
        JsonUtil.enviar(response, HttpServletResponse.SC_UNAUTHORIZED, JsonUtil.error("Sin sesion de administrador"));
    }
}
