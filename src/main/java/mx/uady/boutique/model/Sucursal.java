package mx.uady.boutique.model;

/**
 * Sucursal donde el cliente recoge y paga su pedido.
 * Además del nombre guarda el campus, la dirección (con su enlace de Google Maps),
 * el horario y las formas de pago que se muestran en el carrito y en el comprobante.
 */
public class Sucursal {

    /** Formas de pago que aceptan todas las sucursales, salvo que se capture otra. */
    public static final String PAGOS_PREDETERMINADOS = "Pagos en efectivo y tarjetas de débito o crédito";

    private int id;
    private String nombre;
    private String campus = "";
    private String direccion = "";
    /** Enlace de Google Maps a la dirección; el carrito lo muestra como enlace, sin mapa incrustado. */
    private String urlMapa = "";
    private String horario = "";
    private String pagos = PAGOS_PREDETERMINADOS;
    /** {@code false} = baja lógica: la sucursal ya no aparece en la tienda, pero sus pedidos se conservan. */
    private boolean activa = true;

    public Sucursal() {
    }

    /**
     * Crea una sucursal con su id y nombre; los demás datos quedan vacíos.
     *
     * @param id     identificador de la sucursal
     * @param nombre nombre que ve el cliente, por ejemplo {@code "Principal CDU"}
     */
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
