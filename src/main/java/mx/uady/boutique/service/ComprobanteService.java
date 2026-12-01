package mx.uady.boutique.service;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Locale;
import mx.uady.boutique.dao.PedidoDAO;
import mx.uady.boutique.model.DetallePedido;
import mx.uady.boutique.model.Pedido;
import mx.uady.boutique.model.Sucursal;

/** Genera el comprobante de compra en texto plano (.txt). */
public class ComprobanteService {

    private static final String DOBLE = "==========================================";
    private static final String SENCILLA = "------------------------------------------";

    private final PedidoDAO pedidoDAO;

    public ComprobanteService() {
        this(new PedidoDAO());
    }

    public ComprobanteService(PedidoDAO pedidoDAO) {
        this.pedidoDAO = pedidoDAO;
    }

    /** Comprobante de un pedido del usuario, o null si el pedido no existe o no es suyo. */
    public String generarDePedido(int idPedido, int idUsuario) throws SQLException {
        Pedido pedido = pedidoDAO.buscarDeUsuario(idPedido, idUsuario);
        return pedido == null ? null : generarTexto(pedido);
    }

    /**
     * Texto del comprobante: datos del pedido (número personal e ID), renglones, total
     * y la dirección, enlace de Google Maps, horario y pagos de la sucursal elegida.
     */
    public String generarTexto(Pedido pedido) {
        StringBuilder t = new StringBuilder();
        linea(t, DOBLE);
        linea(t, "      BOUTIQUE UADY EN LINEA");
        linea(t, "      Comprobante de compra");
        linea(t, DOBLE);
        linea(t, "Pedido No.:    " + pedido.getNumeroUsuario());
        linea(t, "ID de pedido:  " + pedido.getIdPedido());
        linea(t, "Cliente:       " + texto(pedido.getCliente()));
        linea(t, "Sucursal:      " + texto(pedido.getSucursal()));
        linea(t, "Fecha:         " + (pedido.getFecha() == null ? ""
                : new SimpleDateFormat("dd/MM/yyyy HH:mm").format(pedido.getFecha())));
        linea(t, "Estado:        " + texto(pedido.getEstado()));
        linea(t, SENCILLA);
        for (DetallePedido d : pedido.getDetalles()) {
            agregarRenglon(t, d);
        }
        linea(t, SENCILLA);
        linea(t, "TOTAL: $" + formatearMonto(pedido.getTotal()) + " MXN");
        linea(t, DOBLE);
        agregarDatosSucursal(t, pedido.getDatosSucursal());
        linea(t, "El pago y la entrega se realizan en la sucursal " + texto(pedido.getSucursal()) + ".");
        linea(t, "Gracias por tu compra.");
        return t.toString();
    }

    private static void agregarRenglon(StringBuilder t, DetallePedido d) {
        String talla = d.getTalla() == null || d.getTalla().isEmpty() ? "" : " (talla " + d.getTalla() + ")";
        linea(t, d.getNombre() + talla);
        linea(t, "   " + d.getCantidad() + " x $" + formatearMonto(d.getPrecioUnitario())
                + " = $" + formatearMonto(d.getCantidad() * d.getPrecioUnitario()));
    }

    /** Dónde recoger y pagar: solo se imprimen los datos que la sucursal tenga capturados. */
    private static void agregarDatosSucursal(StringBuilder t, Sucursal s) {
        if (s == null) {
            return;
        }
        linea(t, "DONDE RECOGER Y PAGAR");
        lineaOpcional(t, "Sucursal:      ", s.getNombre()
                + (s.getCampus() == null || s.getCampus().isEmpty() ? "" : " - " + s.getCampus()));
        lineaOpcional(t, "Direccion:     ", s.getDireccion());
        lineaOpcional(t, "Ubicacion:     ", s.getUrlMapa());
        lineaOpcional(t, "Horario:       ", s.getHorario());
        lineaOpcional(t, "Pagos:         ", s.getPagos());
        linea(t, DOBLE);
    }

    /** Monto con dos decimales y punto decimal (no depende del idioma del equipo). */
    static String formatearMonto(double monto) {
        return String.format(Locale.US, "%.2f", monto);
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }

    private static void linea(StringBuilder t, String texto) {
        t.append(texto).append('\n');
    }

    private static void lineaOpcional(StringBuilder t, String etiqueta, String valor) {
        if (valor != null && !valor.isEmpty()) {
            linea(t, etiqueta + valor);
        }
    }
}
