package mx.uady.boutique.controller;

import com.google.gson.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import mx.uady.boutique.dao.AdministradorDAO;
import mx.uady.boutique.dao.InventarioAdminDAO;
import mx.uady.boutique.dao.PedidoAdminDAO;
import mx.uady.boutique.dao.ReporteDAO;
import mx.uady.boutique.dao.SucursalDAO;
import mx.uady.boutique.model.InventarioProducto;
import mx.uady.boutique.model.ResumenVentas;
import mx.uady.boutique.model.Sucursal;
import mx.uady.boutique.util.JsonUtil;

/**
 * Solo principal.
 * GET  /api/admin/sucursales            : lista con resumen por sucursal
 * GET  /api/admin/sucursales?id=N       : detalle de consulta (inventario, ventas, más vendidos, pedidos)
 * POST /api/admin/sucursales {accion: crear|activar|desactivar, nombre|id}
 *      (crear acepta además campus, direccion, urlMapa y horario, opcionales)
 */
@WebServlet("/api/admin/sucursales")
public class AdminSucursalServlet extends AdminServletBase {

    private static final long serialVersionUID = 1L;
    private final SucursalDAO sucursalDAO = new SucursalDAO();
    private final ReporteDAO reporteDAO = new ReporteDAO();
    private final InventarioAdminDAO inventarioDAO = new InventarioAdminDAO();
    private final PedidoAdminDAO pedidoDAO = new PedidoAdminDAO();
    private final AdministradorDAO administradorDAO = new AdministradorDAO();

    /**
     * Sin parámetros, lista las sucursales con su resumen; con {@code id}, devuelve el detalle de
     * consulta de una sucursal. Responde 400 si el id no es número y 404 si la sucursal no existe.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!exigirPrincipal(request, response)) {
            return;
        }
        try {
            String id = request.getParameter("id");
            if (id != null && !id.isEmpty()) {
                detalle(Integer.parseInt(id), response);
                return;
            }
            List<Map<String, Object>> lista = new ArrayList<>();
            for (Sucursal s : sucursalDAO.listarTodas()) {
                ResumenVentas r = reporteDAO.resumenVentas(s.getId());
                Map<String, Object> m = mapa();
                m.put("id", s.getId());
                m.put("nombre", s.getNombre());
                m.put("activa", s.isActiva());
                m.put("direccion", s.getDireccion());
                m.put("urlMapa", s.getUrlMapa());
                m.put("horario", s.getHorario());
                m.put("admins", administradorDAO.nombresDeSucursal(s.getId()));
                m.put("productos", inventarioDAO.inventarioDe(s.getId()).size());
                m.put("pedidos", r.getPedidos());
                m.put("pendientes", r.pendientes());
                m.put("ventas", r.getVentas());
                lista.add(m);
            }
            JsonUtil.enviar(response, HttpServletResponse.SC_OK, lista);
        } catch (NumberFormatException e) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "Sucursal inválida.");
        } catch (SQLException e) {
            log("Error al leer sucursales", e);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No se pudieron cargar las sucursales.");
        }
    }

    private void detalle(int id, HttpServletResponse response) throws SQLException, IOException {
        String nombre = sucursalDAO.nombreDe(id);
        if (nombre == null) {
            error(response, HttpServletResponse.SC_NOT_FOUND, "Esa sucursal no existe.");
            return;
        }
        List<InventarioProducto> inventario = inventarioDAO.inventarioDe(id);
        double valor = 0;
        for (InventarioProducto p : inventario) {
            valor += p.valor();
        }
        Map<String, Object> m = mapa();
        m.put("id", id);
        m.put("nombre", nombre);
        m.put("resumen", reporteDAO.resumenVentas(id));
        m.put("valorInventario", valor);
        m.put("inventario", inventario);
        m.put("masVendidos", reporteDAO.masVendidos(id));
        m.put("pedidos", pedidoDAO.pedidosDeSucursal(id, null, 100));
        JsonUtil.enviar(response, HttpServletResponse.SC_OK, m);
    }

    /**
     * Crea, activa o desactiva una sucursal según {@code accion}. Responde 400 si falta el nombre,
     * el enlace no empieza con {@code https://} o el nombre ya existe.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!exigirPrincipal(request, response)) {
            return;
        }
        JsonObject json = leerJson(request);
        String accion = texto(json, "accion");
        try {
            if ("crear".equals(accion)) {
                String nombre = texto(json, "nombre");
                String urlMapa = texto(json, "urlMapa");
                if (nombre.isEmpty()) {
                    error(response, HttpServletResponse.SC_BAD_REQUEST, "Escribe el nombre de la sucursal.");
                } else if (!urlMapa.isEmpty() && !urlMapa.startsWith("https://")) {
                    error(response, HttpServletResponse.SC_BAD_REQUEST, "El enlace de la ubicación debe empezar con https://");
                } else if (sucursalDAO.existeNombre(nombre)) {
                    error(response, HttpServletResponse.SC_BAD_REQUEST, "Ya existe una sucursal con ese nombre.");
                } else {
                    Sucursal nueva = new Sucursal(0, nombre);
                    nueva.setCampus(texto(json, "campus"));
                    nueva.setDireccion(texto(json, "direccion"));
                    nueva.setUrlMapa(texto(json, "urlMapa"));
                    nueva.setHorario(texto(json, "horario"));
                    sucursalDAO.crear(nueva);
                    ok(response, "Sucursal \"" + nombre + "\" agregada. Ahora crea su administrador en Administradores.");
                }
            } else if ("activar".equals(accion) || "desactivar".equals(accion)) {
                boolean activa = "activar".equals(accion);
                sucursalDAO.cambiarActiva(entero(json, "id"), activa);
                ok(response, activa ? "Sucursal activada: vuelve a aparecer en la tienda."
                        : "Sucursal desactivada: deja de aparecer en la tienda (su inventario y pedidos se conservan).");
            } else {
                error(response, HttpServletResponse.SC_BAD_REQUEST, "Acción no válida.");
            }
        } catch (SQLException e) {
            log("Error al guardar sucursal", e);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No se pudo guardar la sucursal.");
        }
    }
}
