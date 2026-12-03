package mx.uady.boutique.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import mx.uady.boutique.model.Administrador;
import mx.uady.boutique.util.JsonUtil;

/**
 * Base de los servlets de {@code /api/admin/*}: lectura del JSON recibido, respuestas
 * {@code {ok, mensaje}} y {@code {error}}, y revisión del rol del administrador.
 * <p>
 * Que haya sesión de administrador ya lo garantiza {@code AdminFilter}; aquí solo se revisa el rol.
 */
public abstract class AdminServletBase extends HttpServlet {

    private static final long serialVersionUID = 1L;
    /** Convertidor JSON compartido; Gson es seguro para usarse desde varios hilos. */
    protected static final Gson GSON = new Gson();

    /**
     * Lee el cuerpo JSON de la petición.
     *
     * @param request petición con cuerpo JSON
     * @return el objeto leído, o un objeto vacío si no hay cuerpo o no es JSON válido
     * @throws IOException si no se puede leer el cuerpo
     */
    protected JsonObject leerJson(HttpServletRequest request) throws IOException {
        request.setCharacterEncoding("UTF-8");
        try {
            JsonObject o = GSON.fromJson(request.getReader(), JsonObject.class);
            return o == null ? new JsonObject() : o;
        } catch (JsonParseException e) {
            return new JsonObject();
        }
    }

    /**
     * Lee un texto del JSON recibido.
     *
     * @param o     objeto JSON de la petición
     * @param clave nombre del campo
     * @return el texto sin espacios en los extremos, o cadena vacía si no viene
     */
    protected static String texto(JsonObject o, String clave) {
        return o.has(clave) && !o.get(clave).isJsonNull() ? o.get(clave).getAsString().trim() : "";
    }

    /**
     * Lee un número entero del JSON recibido.
     *
     * @param o     objeto JSON de la petición
     * @param clave nombre del campo
     * @return el número, o 0 si no viene o no es un número
     */
    protected static int entero(JsonObject o, String clave) {
        try {
            return o.has(clave) && !o.get(clave).isJsonNull() ? o.get(clave).getAsInt() : 0;
        } catch (NumberFormatException | UnsupportedOperationException e) {
            return 0;
        }
    }

    /**
     * Responde 200 con {@code {ok: true, mensaje}}; el panel muestra el mensaje con {@code alert()}.
     *
     * @param response respuesta del servlet
     * @param mensaje  aviso para el administrador
     * @throws IOException si no se puede escribir la respuesta
     */
    protected void ok(HttpServletResponse response, String mensaje) throws IOException {
        JsonUtil.enviar(response, HttpServletResponse.SC_OK, JsonUtil.resultado(true, mensaje));
    }

    /**
     * Responde con un código de error y {@code {error: mensaje}}.
     *
     * @param response respuesta del servlet
     * @param estado   código HTTP (400, 403, 404, 500...)
     * @param mensaje  descripción del error para el administrador
     * @throws IOException si no se puede escribir la respuesta
     */
    protected void error(HttpServletResponse response, int estado, String mensaje) throws IOException {
        JsonUtil.enviar(response, estado, JsonUtil.error(mensaje));
    }

    /**
     * Revisa que el administrador con sesión tenga el rol requerido; si no, responde 403.
     *
     * @param request  petición
     * @param response respuesta, donde se escribe el 403 si no tiene el rol
     * @param rol      rol requerido, una constante de {@code Administrador}
     * @return {@code true} si puede continuar; {@code false} si ya se respondió 403
     * @throws IOException si no se puede escribir la respuesta
     */
    protected boolean exigirRol(HttpServletRequest request, HttpServletResponse response, String rol) throws IOException {
        if (rol.equals(AdminSesion.rol(request))) {
            return true;
        }
        error(response, HttpServletResponse.SC_FORBIDDEN, "No tienes permiso para esa sección.");
        return false;
    }

    /**
     * Igual que {@link #exigirRol} para el administrador principal.
     *
     * @param request  petición
     * @param response respuesta
     * @return {@code true} si es el administrador principal
     * @throws IOException si no se puede escribir la respuesta
     */
    protected boolean exigirPrincipal(HttpServletRequest request, HttpServletResponse response) throws IOException {
        return exigirRol(request, response, Administrador.ROL_PRINCIPAL);
    }

    /**
     * Igual que {@link #exigirRol} para el administrador de sucursal.
     *
     * @param request  petición
     * @param response respuesta
     * @return {@code true} si es administrador de sucursal
     * @throws IOException si no se puede escribir la respuesta
     */
    protected boolean exigirSucursal(HttpServletRequest request, HttpServletResponse response) throws IOException {
        return exigirRol(request, response, Administrador.ROL_SUCURSAL);
    }

    /**
     * Crea un mapa que conserva el orden de inserción, para que el JSON salga en el orden escrito.
     *
     * @return mapa vacío
     */
    protected static Map<String, Object> mapa() {
        return new LinkedHashMap<>();
    }
}
