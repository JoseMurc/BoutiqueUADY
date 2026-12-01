package mx.uady.boutique.model;

/**
 * Sucursal donde el cliente recoge y paga su pedido.
 * Además del nombre guarda el campus, la dirección (con su enlace de Google Maps),
 * el horario y las formas de pago que se muestran en el carrito y en el comprobante.
 */
public class Sucursal {

    public static final String PAGOS_PREDETERMINADOS = "Pagos en efectivo y tarjetas de débito o crédito";

    private int id;
    private String nombre;
    private String campus = "";
    private String direccion = "";
    private String urlMapa = "";
    private String horario = "";
    private String pagos = PAGOS_PREDETERMINADOS;
    private boolean activa = true;

    public Sucursal() {
    }

    public Sucursal(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getUrlMapa() { return urlMapa; }
    public void setUrlMapa(String urlMapa) { this.urlMapa = urlMapa; }

    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }

    public String getPagos() { return pagos; }
    public void setPagos(String pagos) { this.pagos = pagos; }

    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
}
