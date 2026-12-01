package mx.uady.boutique.model;

/**
 * Estados por los que pasa un pedido. El texto de cada estado es el que se guarda
 * en la columna {@code pedidos.estado} y el que recibe el navegador.
 */
public enum EstadoPedido {

    PENDIENTE("pendiente"),
    LISTO_PARA_RECOGER("listo para recoger"),
    ENTREGADO("entregado"),
    CANCELADO("cancelado");

    private final String valor;

    EstadoPedido(String valor) {
        this.valor = valor;
    }

    /** Texto que se guarda en la base de datos. */
    public String valor() {
        return valor;
    }

    /** Estado que corresponde al texto, o {@code null} si no es un estado válido. */
    public static EstadoPedido desde(String texto) {
        for (EstadoPedido e : values()) {
            if (e.valor.equals(texto)) {
                return e;
            }
        }
        return null;
    }

    public static boolean esValido(String texto) {
        return desde(texto) != null;
    }

    /** Textos de todos los estados, en orden. */
    public static String[] valores() {
        EstadoPedido[] todos = values();
        String[] textos = new String[todos.length];
        for (int i = 0; i < todos.length; i++) {
            textos[i] = todos[i].valor;
        }
        return textos;
    }

    @Override
    public String toString() {
        return valor;
    }
}
