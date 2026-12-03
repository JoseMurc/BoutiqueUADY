package mx.uady.boutique.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Pedido de un cliente (tabla {@code pedidos}) con sus renglones.
 * <p>
 * Tiene dos números: {@code idPedido}, el ID global de la tienda, y {@code numeroUsuario},
 * el número de pedido personal del cliente. Se usa en Mis pedidos, en la confirmación y en el comprobante.
 */
public class Pedido {

    /** ID global del pedido (único en toda la tienda). */
    private int idPedido;
    /** Número de pedido personal del cliente: su primer pedido es el 1, el segundo el 2... */
    private int numeroUsuario;
    private int idUsuario;
    private String cliente;
    private int idSucursal;
    /** Nombre de la sucursal donde se recoge y se paga. */
    private String sucursal;
    /** Dirección, horario y pagos de la sucursal (solo se llena para el comprobante). */
    private Sucursal datosSucursal;
    private Date fecha;
    private double total;
    /** Texto de un {@link EstadoPedido}, por ejemplo {@code "pendiente"}. */
    private String estado;
    private List<DetallePedido> detalles = new ArrayList<>();

    public Pedido() {
    }

    public int getIdPedido() { return idPedido; }
    public void setIdPedido(int idPedido) { this.idPedido = idPedido; }

    public int getNumeroUsuario() { return numeroUsuario; }
    public void setNumeroUsuario(int numeroUsuario) { this.numeroUsuario = numeroUsuario; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public int getIdSucursal() { return idSucursal; }
    public void setIdSucursal(int idSucursal) { this.idSucursal = idSucursal; }

    public String getSucursal() { return sucursal; }
    public void setSucursal(String sucursal) { this.sucursal = sucursal; }

    public Sucursal getDatosSucursal() { return datosSucursal; }
    public void setDatosSucursal(Sucursal datosSucursal) { this.datosSucursal = datosSucursal; }

    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public List<DetallePedido> getDetalles() { return detalles; }
    public void setDetalles(List<DetallePedido> detalles) { this.detalles = detalles; }
}
