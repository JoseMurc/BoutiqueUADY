package mx.uady.boutique.controller;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import mx.uady.boutique.service.CarritoService;
import mx.uady.boutique.util.JsonUtil;

/**
 * API del carrito por usuario (antes carrito_api.php).
 * <ul>
 *   <li>GET  /api/carrito: devuelve en JSON el carrito del usuario con sesión.</li>
 *   <li>POST /api/carrito: reemplaza el carrito del usuario con el JSON recibido.</li>
 * </ul>
 * La ruta está protegida por {@code filter/AutenticacionFilter} (401 sin sesión).
 * Al confirmar el pedido los precios se vuelven a leer de la tabla de productos.
 */
@WebServlet("/api/carrito")
public class CarritoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CarritoService servicio = new CarritoService();
    private final Gson gson = new Gson();

    /** GET: carrito del usuario. La sesión ya la verificó AutenticacionFilter (refactorización 8). */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        leer(response, SesionUtil.idUsuario(request));
    }

    /**
     * POST: reemplaza el carrito del usuario con el JSON recibido (una lista de líneas).
     * Responde {@code {ok: true}}, o 400 si el cuerpo no es una lista JSON.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        guardar(request, response, SesionUtil.idUsuario(request));
    }

    private void leer(HttpServletResponse response, int idUsuario) throws IOException {
        try {
            JsonUtil.enviar(response, HttpServletResponse.SC_OK, servicio.obtener(idUsuario));
        } catch (SQLException e) {
            log("Error al leer el carrito", e);
            JsonUtil.enviar(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    JsonUtil.error("No se pudo cargar el carrito"));
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response, int idUsuario)
            throws IOException {
        List<Object> datos;
        try {
            datos = gson.fromJson(request.getReader(), new TypeToken<List<Object>>() { }.getType());
        } catch (JsonParseException e) {
            datos = null;
        }
        if (datos == null) {
            JsonUtil.enviar(response, HttpServletResponse.SC_BAD_REQUEST, JsonUtil.error("Datos invalidos"));
            return;
        }

        try {
            servicio.guardar(idUsuario, datos);
            JsonUtil.enviar(response, HttpServletResponse.SC_OK, java.util.Map.of("ok", true));
        } catch (SQLException e) {
            log("Error al guardar el carrito", e);
            JsonUtil.enviar(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    JsonUtil.error("No se pudo guardar el carrito"));
        }
    }
}
