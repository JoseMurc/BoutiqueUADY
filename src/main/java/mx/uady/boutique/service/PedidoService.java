package mx.uady.boutique.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import mx.uady.boutique.dao.CarritoDAO;
import mx.uady.boutique.dao.ConexionBD;
import mx.uady.boutique.dao.InventarioDAO;
import mx.uady.boutique.dao.PedidoDAO;
import mx.uady.boutique.dao.SucursalDAO;
import mx.uady.boutique.exception.ExistenciasInsuficientesException;
import mx.uady.boutique.exception.ValidacionException;
import mx.uady.boutique.model.DetallePedido;
import mx.uady.boutique.model.EstadoPedido;
import mx.uady.boutique.model.Pedido;
import mx.uady.boutique.model.Sucursal;

/**
 * Confirmación de pedidos: convierte el carrito del usuario en un pedido y descuenta el inventario.
 * El servicio solo coordina los pasos; el SQL vive en los DAO (refactorizaciones 1, 2 y 3).
 */
public class PedidoService {

    /** Mensaje cuando la sucursal no existe o está inactiva. */
    public static final String MSG_SUCURSAL_INVALIDA = "Selecciona una sucursal válida.";
    /** Mensaje cuando el usuario confirma con el carrito vacío. */
    public static final String MSG_CARRITO_VACIO = "Tu carrito está vacío.";

    private final SucursalDAO sucursalDAO;
    private final CarritoDAO carritoDAO;
    private final InventarioDAO inventarioDAO;
    private final PedidoDAO pedidoDAO;

    /** Crea el servicio con los DAO reales, conectados a MySQL. */
    public PedidoService() {
        this(new SucursalDAO(), new CarritoDAO(), new InventarioDAO(), new PedidoDAO());
    }

    /**
     * Crea el servicio con los DAO indicados.
     *
     * @param sucursalDAO   lectura de la sucursal escogida
     * @param carritoDAO    lectura y vaciado del carrito
     * @param inventarioDAO revisión y descuento de existencias
     * @param pedidoDAO     inserción del pedido
     */
    public PedidoService(SucursalDAO sucursalDAO, CarritoDAO carritoDAO,
                         InventarioDAO inventarioDAO, PedidoDAO pedidoDAO) {
        this.sucursalDAO = sucursalDAO;
        this.carritoDAO = carritoDAO;
        this.inventarioDAO = inventarioDAO;
        this.pedidoDAO = pedidoDAO;
    }

    /**
     * Confirma el pedido del usuario en la sucursal indicada. Todo ocurre en una sola transacción:
     * si falta existencia de cualquier producto no se descuenta nada ni se crea el pedido.
     *
     * @param idUsuario  usuario con sesión
     * @param idSucursal sucursal donde recogerá y pagará
     * @return el pedido creado con su ID global y su número de pedido personal
     * @throws SQLException                       si falla la base de datos
     * @throws ValidacionException                si la sucursal no es válida o el carrito está vacío
     * @throws ExistenciasInsuficientesException si no alcanzan las piezas de algún renglón
     */
    public Pedido confirmarPedido(int idUsuario, int idSucursal)
            throws SQLException, ValidacionException, ExistenciasInsuficientesException {
        Connection con = ConexionBD.obtenerConexion();
        try {
            con.setAutoCommit(false);
            Sucursal sucursal = validarSucursal(con, idSucursal);
            List<DetallePedido> detalles = leerCarrito(con, idUsuario);
            descontarExistencias(con, sucursal, detalles);
            Pedido pedido = insertarPedido(con, idUsuario, sucursal, detalles);
            vaciarCarrito(con, idUsuario);
            con.commit();
            return pedido;
        } catch (SQLException | ValidacionException | ExistenciasInsuficientesException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.close();
        }
    }

    /** Paso 1: la sucursal debe existir y estar activa. */
    private Sucursal validarSucursal(Connection con, int idSucursal) throws SQLException, ValidacionException {
        Sucursal sucursal = sucursalDAO.buscarActiva(con, idSucursal);
        if (sucursal == null) {
            throw new ValidacionException(MSG_SUCURSAL_INVALIDA);
        }
        return sucursal;
    }

    /** Paso 2: el carrito con los precios actuales de la base; no puede estar vacío. */
    private List<DetallePedido> leerCarrito(Connection con, int idUsuario) throws SQLException, ValidacionException {
        List<DetallePedido> detalles = carritoDAO.leerParaPedido(con, idUsuario);
        if (detalles.isEmpty()) {
            throw new ValidacionException(MSG_CARRITO_VACIO);
        }
        return detalles;
    }

    /** Paso 3: revisa y descuenta las existencias de cada renglón (filas bloqueadas). */
    private void descontarExistencias(Connection con, Sucursal sucursal, List<DetallePedido> detalles)
            throws SQLException, ExistenciasInsuficientesException {
        for (DetallePedido d : detalles) {
            int existencias = inventarioDAO.existenciasBloqueadas(con, d.getIdProducto(), sucursal.getId(), d.getTalla());
            if (existencias < d.getCantidad()) {
                throw new ExistenciasInsuficientesException(mensajeSinExistencias(d, sucursal.getNombre(), existencias));
            }
            inventarioDAO.descontar(con, d.getIdProducto(), sucursal.getId(), d.getTalla(), d.getCantidad());
        }
    }

    /** Paso 4: crea el pedido (estado pendiente) con el siguiente número personal del usuario. */
    private Pedido insertarPedido(Connection con, int idUsuario, Sucursal sucursal, List<DetallePedido> detalles)
            throws SQLException {
        Pedido pedido = new Pedido();
        pedido.setIdUsuario(idUsuario);
        pedido.setNumeroUsuario(pedidoDAO.siguienteNumeroDeUsuario(con, idUsuario));
        pedido.setIdSucursal(sucursal.getId());
        pedido.setSucursal(sucursal.getNombre());
        pedido.setDatosSucursal(sucursal);
        pedido.setFecha(new Date());
        pedido.setTotal(calcularTotal(detalles));
        pedido.setEstado(EstadoPedido.PENDIENTE.valor());
        pedido.setDetalles(detalles);
        pedido.setIdPedido(pedidoDAO.insertar(con, pedido));
        return pedido;
    }

    /** Paso 5: el carrito queda vacío después de comprar. */
    private void vaciarCarrito(Connection con, int idUsuario) throws SQLException {
        carritoDAO.vaciar(con, idUsuario);
    }

    /** Suma de cantidad × precio unitario de todos los renglones. */
    static double calcularTotal(List<DetallePedido> detalles) {
        double total = 0;
        for (DetallePedido d : detalles) {
            total += d.getPrecioUnitario() * d.getCantidad();
        }
        return total;
    }

    /** Mensaje cuando no alcanzan las existencias de un renglón. */
    static String mensajeSinExistencias(DetallePedido d, String sucursal, int existencias) {
        String talla = d.getTalla() == null || d.getTalla().isEmpty() ? "" : " talla " + d.getTalla();
        return "No hay existencias suficientes de " + d.getNombre() + talla + " en la sucursal " + sucursal
                + " (disponibles: " + existencias + ").";
    }
}
