package mx.uady.boutique.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import mx.uady.boutique.dao.SucursalDAO;
import mx.uady.boutique.util.JsonUtil;

/**
 * GET /api/sucursales : sucursales activas con dirección, enlace de Google Maps, horario y pagos
 * (el carrito los muestra al elegir dónde recoger el pedido).
 */
@WebServlet("/api/sucursales")
public class SucursalServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final SucursalDAO dao = new SucursalDAO();

    /** Devuelve las sucursales activas; responde 500 si falla la base de datos. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            JsonUtil.enviar(response, HttpServletResponse.SC_OK, dao.listarActivas());
        } catch (SQLException e) {
            log("Error al leer las sucursales", e);
            JsonUtil.enviar(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, JsonUtil.error("No se pudieron cargar las sucursales"));
        }
    }
}
