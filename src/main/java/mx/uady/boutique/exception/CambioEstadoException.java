package mx.uady.boutique.exception;

/**
 * El estado de un pedido no se puede cambiar (no existe, es de otra sucursal
 * o ya fue entregado). Sustituye al antiguo "mensaje de error o null" (refactorización 13).
 */
public class CambioEstadoException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con el mensaje para el usuario.
     *
     * @param mensaje por qué no se pudo cambiar el estado
     */
    public CambioEstadoException(String mensaje) {
        super(mensaje);
    }
}
