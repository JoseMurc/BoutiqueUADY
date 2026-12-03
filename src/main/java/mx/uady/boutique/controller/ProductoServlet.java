package mx.uady.boutique.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import mx.uady.boutique.model.Producto;
import mx.uady.boutique.service.CatalogoService;
import mx.uady.boutique.util.JsonUtil;

/**
 * Catálogo público.
 * <ul>
 *   <li>GET /api/productos?sucursal=1&amp;talla=M : lista filtrada (sin parámetros: todo).</li>
 *   <li>GET /api/productos?id=3 : detalle de un producto con su disponibilidad.</li>
 * </ul>
 */
@WebServlet("/api/productos")
public class ProductoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final CatalogoService servicio = new CatalogoService();

    /**
     * Con el parámetro {@code id} envía el detalle del producto; sin él, la lista filtrada
     * por {@code sucursal} y {@code talla}.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String id = request.getParameter("id");
            if (id != null && !id.isEmpty()) {
                enviarDetalle(id, response);
            } else {
                enviarLista(request, response);
            }
        } catch (SQLException e) {
            log("Error al leer el catalogo", e);
            JsonUtil.enviar(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    JsonUtil.error("No se pudo cargar el catalogo"));
        }
    }

    /** Lista filtrada por los parámetros sucursal y talla. */
    private void enviarLista(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        JsonUtil.enviar(response, HttpServletResponse.SC_OK,
                servicio.filtrar(request.getParameter("sucursal"), request.getParameter("talla")));
    }

    /** Detalle de un producto: 400 si el id no es número, 404 si no existe. */
    private void enviarDetalle(String id, HttpServletResponse response) throws SQLException, IOException {
        Integer numero = aEntero(id);
        if (numero == null) {
            JsonUtil.enviar(response, HttpServletResponse.SC_BAD_REQUEST, JsonUtil.error("Producto invalido"));
            return;
        }
        Producto producto = servicio.detalle(numero);
        if (producto == null) {
            JsonUtil.enviar(response, HttpServletResponse.SC_NOT_FOUND, JsonUtil.error("Producto no encontrado"));
        } else {
            JsonUtil.enviar(response, HttpServletResponse.SC_OK, producto);
        }
    }

    private static Integer aEntero(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
