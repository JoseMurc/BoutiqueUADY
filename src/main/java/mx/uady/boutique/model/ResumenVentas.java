package mx.uady.boutique.model;

import java.util.LinkedHashMap;
import java.util.Map;

/** Pedidos por estado y total vendido (sin cancelados) de una sucursal o de todas. */
public class ResumenVentas {

    public static final String[] ESTADOS = EstadoPedido.valores();

    private int pedidos;
    private double ventas;
    private Map<String, Integer> porEstado = new LinkedHashMap<>();

    public ResumenVentas() {
        for (String e : ESTADOS) {
            porEstado.put(e, 0);
        }
    }

    public int getPedidos() { return pedidos; }
    public void setPedidos(int pedidos) { this.pedidos = pedidos; }

    public double getVentas() { return ventas; }
    public void setVentas(double ventas) { this.ventas = ventas; }

    public Map<String, Integer> getPorEstado() { return porEstado; }

    public int pendientes() { return porEstado.getOrDefault(EstadoPedido.PENDIENTE.valor(), 0); }

    public static boolean esEstadoValido(String estado) {
        return EstadoPedido.esValido(estado);
    }
}
