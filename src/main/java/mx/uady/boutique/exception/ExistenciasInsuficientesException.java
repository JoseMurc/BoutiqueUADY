package mx.uady.boutique.exception;

/**
 * No hay existencias suficientes en la sucursal para confirmar un pedido.
 * <p>
 * La lanza {@code PedidoService} dentro de la transacción del pedido; el servlet responde
 * 409 (Conflict) y el mensaje, que nombra el producto, la talla y las piezas disponibles,
 * se muestra tal cual al usuario.
 */
public class ExistenciasInsuficientesException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con el mensaje para el usuario.
     *
     * @param mensaje producto, talla, sucursal y piezas disponibles
     */
    public ExistenciasInsuficientesException(String mensaje) {
        super(mensaje);
    }
}
