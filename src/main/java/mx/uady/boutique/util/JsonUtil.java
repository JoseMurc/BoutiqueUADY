package mx.uady.boutique.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Utilería para responder en JSON desde los servlets.
 * <p>
 * Todas las respuestas de las APIs pasan por {@link #enviar}, que fija el código HTTP,
 * el tipo {@code application/json} en UTF-8 y desactiva la caché del navegador.
 */
public final class JsonUtil {

    /** Las fechas se envían como {@code dd/MM/yyyy HH:mm}, el formato que se muestra en Mis pedidos. */
    private static final Gson GSON = new GsonBuilder().setDateFormat("dd/MM/yyyy HH:mm").create();

    private JsonUtil() {
    }

    /**
     * Convierte un objeto a texto JSON con Gson.
     *
     * @param objeto objeto a convertir (modelo, lista o mapa)
     * @return el objeto en formato JSON
     */
    public static String aJson(Object objeto) {
        return GSON.toJson(objeto);
    }

    /**
     * Escribe un objeto como JSON en la respuesta con el código HTTP indicado.
     *
     * @param response respuesta del servlet
     * @param estado   código HTTP, por ejemplo {@code HttpServletResponse.SC_OK}
     * @param objeto   objeto que se envía como cuerpo de la respuesta
     * @throws IOException si no se puede escribir la respuesta
     */
    public static void enviar(HttpServletResponse response, int estado, Object objeto) throws IOException {
        response.setStatus(estado);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        PrintWriter out = response.getWriter();
        out.print(GSON.toJson(objeto));
        out.flush();
    }

    /**
     * Arma la respuesta estándar de login, registro y panel: {@code {"ok": ..., "mensaje": "..."}}.
     *
     * @param ok      {@code true} si la operación se realizó
     * @param mensaje texto que el navegador muestra al usuario
     * @return mapa listo para enviarse con {@link #enviar}
     */
    public static Map<String, Object> resultado(boolean ok, String mensaje) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("ok", ok);
        mapa.put("mensaje", mensaje);
        return mapa;
    }

    /**
     * Arma una respuesta de error de las APIs: {@code {"error": "..."}}.
     *
     * @param mensaje descripción del error
     * @return mapa listo para enviarse con {@link #enviar}
     */
    public static Map<String, Object> error(String mensaje) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("error", mensaje);
        return mapa;
    }
}
