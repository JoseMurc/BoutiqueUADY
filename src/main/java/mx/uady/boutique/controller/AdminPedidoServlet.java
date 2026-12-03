package mx.uady.boutique.controller;

import com.google.gson.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import mx.uady.boutique.dao.PedidoAdminDAO;
import mx.uady.boutique.dao.ReporteDAO;
import mx.uady.boutique.exception.CambioEstadoException;
import mx.uady.boutique.model.EstadoPedido;
import mx.uady.boutique.util.JsonUtil;

/**
 * Solo administrador de sucursal (RF-11): pedidos y ventas DE SU SUCURSAL.
 * GET  ?estado= : {sucursal, resumen, pedidos:[...]}
 * POST {idPedido, estado} : cambia el estado (al cancelar regresan las existencias)
 */
@WebServlet("/api/admin/pedidos")
public class AdminPedidoServlet extends AdminServletBase {

    private static final long serialVersionUID = 1L;
    private final PedidoAdminDAO pedidoDAO = new PedidoAdminDAO();
    private final ReporteDAO reporteDAO = new ReporteDAO();

    /**
     * Devuelve el resumen de ventas y los pedidos de la sucursal; el parámetro opcional
     * {@code estado} filtra por estado (si no es válido se ignora).
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!exigirSucursal(request, response)) {
            return;
        }
        int idSuc = AdminSesion.sucursal(request);
        EstadoPedido estado = EstadoPedido.desde(request.getParameter("estado"));
        try {
            Map<String, Object> m = mapa();
            m.put("sucursal", AdminSesion.sucursalNombre(request));
            m.put("resumen", reporteDAO.resumenVentas(idSuc));
            m.put("pedidos", pedidoDAO.pedidosDeSucursal(idSuc, estado, 0));
            JsonUtil.enviar(response, HttpServletResponse.SC_OK, m);
        } catch (SQLException e) {
            log("Error al leer pedidos", e);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No se pudieron cargar los pedidos.");
        }
    }

    /**
     * Cambia el estado de un pedido de la sucursal. Responde 400 si el estado no es válido
     * o si el pedido no se puede cambiar (no existe, es de otra sucursal o ya fue entregado).
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!exigirSucursal(request, response)) {
            return;
        }
        JsonObject json = leerJson(request);
        int idPedido = entero(json, "idPedido");
        EstadoPedido estado = EstadoPedido.desde(texto(json, "estado"));
        if (estado == null) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "Estado no válido.");
            return;
        }
        try {
            pedidoDAO.cambiarEstado(idPedido, AdminSesion.sucursal(request), estado);
            ok(response, "Pedido con ID " + idPedido + " ahora está: " + estado.valor() + ".");
        } catch (CambioEstadoException e) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (SQLException e) {
            log("Error al cambiar estado", e);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No se pudo cambiar el estado.");
        }
    }
}
