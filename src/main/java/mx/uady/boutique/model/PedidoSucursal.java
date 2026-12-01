package mx.uady.boutique.model;

import java.util.ArrayList;
import java.util.List;

/** Pedido tal como lo ve el administrador de la sucursal: con los datos de contacto del cliente. */
public class PedidoSucursal {

    /** ID global del pedido. */
    private int idPedido;
    /** Número de pedido personal del cliente. */
    private int numeroUsuario;
    /** Fecha ya formateada (dd/MM/yyyy HH:mm) para mostrarla tal cual en el panel. */
    private String fecha;
    private double total;
    private String estado;
    private String cliente;
    private String correo;
    private String telefono;
    private List<DetallePedido> detalles = new ArrayList<>();

    public int getIdPedido() { return idPedido; }
    public void setIdPedido(int idPedido) { this.idPedido = idPedido; }

    public int getNumeroUsuario() { return numeroUsuario; }
    public void setNumeroUsuario(int numeroUsuario) { this.numeroUsuario = numeroUsuario; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public List<DetallePedido> getDetalles() { return detalles; }
}
