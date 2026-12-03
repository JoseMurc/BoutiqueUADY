package mx.uady.boutique.model;

import java.util.LinkedHashMap;
import java.util.Map;

/** Pedidos por estado y total vendido (sin cancelados) de una sucursal o de todas. */
public class ResumenVentas {

    /** Textos de los estados, en el orden en que se muestran en el panel. */
    public static final String[] ESTADOS = EstadoPedido.valores();

    private int pedidos;
    private double ventas;
    private Map<String, Integer> porEstado = new LinkedHashMap<>();

    /**
     * Crea un resumen con todos los estados en cero, para que el panel siempre muestre las cuatro columnas.
     */
    public ResumenVentas() {
        for (String e : ESTADOS) {
            porEstado.put(e, 0);
        }
    }

    public int getPedidos() { return pedidos; }
    public void setPedidos(int pedidos) { this.pedidos = pedidos; }

    /**
     * Total vendido sin contar los pedidos cancelados.
     *
     * @return monto en pesos
     */
    public double getVentas() { return ventas; }
    public void setVentas(double ventas) { this.ventas = ventas; }

    /**
     * Cantidad de pedidos por estado; el mapa se puede modificar.
     *
     * @return mapa texto del estado → número de pedidos
     */
    public Map<String, Integer> getPorEstado() { return porEstado; }

    /**
     * Pedidos que todavía están pendientes.
     *
     * @return número de pedidos con estado {@code pendiente}
     */
    public int pendientes() { return porEstado.getOrDefault(EstadoPedido.PENDIENTE.valor(), 0); }

    /**
     * Indica si un texto es un estado de pedido válido.
     *
     * @param estado texto a revisar
     * @return {@code true} si es uno de {@link #ESTADOS}
     * @see EstadoPedido#esValido(String)
     */
    public static boolean esEstadoValido(String estado) {
        return EstadoPedido.esValido(estado);
    }
}
