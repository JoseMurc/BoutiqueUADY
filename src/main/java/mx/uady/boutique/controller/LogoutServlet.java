package mx.uady.boutique.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * /api/logout: cierra la sesión y redirige al inicio (antes logout.php).
 */
@WebServlet("/api/logout")
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /**
     * Cierra la sesión y redirige a {@code index.html} (enlace "Cerrar sesión").
     *
     * @param request  petición
     * @param response respuesta con la redirección
     * @throws IOException si no se puede redirigir
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        cerrarSesion(request, response);
    }

    /**
     * Igual que {@link #doGet}: cierra la sesión y redirige al inicio.
     *
     * @param request  petición
     * @param response respuesta con la redirección
     * @throws IOException si no se puede redirigir
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        cerrarSesion(request, response);
    }

    private void cerrarSesion(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        // Borrar la cookie del saludo
        SesionUtil.borrarCookieNombre(response);
        response.sendRedirect(request.getContextPath() + "/index.html");
    }
}
