package mx.uady.boutique.model;

/**
 * Estados por los que pasa un pedido. El texto de cada estado es el que se guarda
 * en la columna {@code pedidos.estado} y el que recibe el navegador.
 */
public enum EstadoPedido {

    /** Recién confirmado por el cliente; las piezas ya se descontaron del inventario. */
    PENDIENTE("pendiente"),
    /** La sucursal ya preparó el pedido y el cliente puede pasar a pagarlo y recogerlo. */
    LISTO_PARA_RECOGER("listo para recoger"),
    /** El cliente pagó y recogió el pedido; ya no puede cambiar de estado. */
    ENTREGADO("entregado"),
    /** Pedido cancelado: sus piezas regresan al inventario y no cuenta en las ventas. */
    CANCELADO("cancelado");

    private final String valor;

    EstadoPedido(String valor) {
        this.valor = valor;
    }

    /**
     * Texto del estado tal como se guarda en la base de datos.
     *
     * @return por ejemplo {@code "listo para recoger"}
     */
    public String valor() {
        return valor;
    }

    /**
     * Convierte el texto de la base de datos o del navegador en un estado.
     *
     * @param texto texto del estado, por ejemplo {@code "pendiente"}
     * @return el estado que corresponde, o {@code null} si el texto no es un estado válido
     */
    public static EstadoPedido desde(String texto) {
        for (EstadoPedido e : values()) {
            if (e.valor.equals(texto)) {
                return e;
            }
        }
        return null;
    }

    /**
     * Indica si un texto es uno de los estados permitidos.
     *
     * @param texto texto a revisar
     * @return {@code true} si corresponde a algún estado
     */
    public static boolean esValido(String texto) {
        return desde(texto) != null;
    }

    /**
     * Textos de todos los estados, en el orden en que avanza un pedido.
     *
     * @return arreglo con los textos de los cuatro estados
     */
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
