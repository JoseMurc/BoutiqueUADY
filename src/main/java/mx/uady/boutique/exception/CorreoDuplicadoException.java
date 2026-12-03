package mx.uady.boutique.exception;

/**
 * Se intentó registrar un correo que ya existe.
 * El mensaje se muestra tal cual al usuario.
 */
public class CorreoDuplicadoException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con el mensaje para el usuario.
     *
     * @param mensaje texto que se muestra al usuario
     */
    public CorreoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
