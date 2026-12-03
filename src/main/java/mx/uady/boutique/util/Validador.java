package mx.uady.boutique.util;

import mx.uady.boutique.exception.ValidacionException;

/**
 * Validaciones de los formularios de registro e inicio de sesión.
 * Los mensajes son los mismos que mostraba la Beta 1.0.
 */
public final class Validador {

    /** Mensaje cuando falta nombre, apellidos, correo o contraseña en el registro. */
    public static final String MSG_CAMPOS_OBLIGATORIOS =
            "Por favor, llena todos los campos obligatorios.";
    /** Mensaje cuando la contraseña y su confirmación no coinciden. */
    public static final String MSG_PASSWORDS_DISTINTAS = "Las contraseñas no coinciden.";
    /** Mensaje cuando falta el correo o la contraseña al iniciar sesión. */
    public static final String MSG_LOGIN_VACIO = "Por favor, ingresa tu correo y contraseña.";
    /** Longitud mínima de la contraseña (la misma que revisa validacion.js en el navegador). */
    public static final int PASSWORD_MINIMA = 8;
    /** Mensaje cuando la contraseña tiene menos de {@value #PASSWORD_MINIMA} caracteres. */
    public static final String MSG_PASSWORD_CORTA =
            "La contraseña debe tener al menos " + PASSWORD_MINIMA + " caracteres.";

    private Validador() {
    }

    /**
     * Indica si un texto no tiene contenido.
     *
     * @param texto texto a revisar
     * @return {@code true} si el texto es nulo o está vacío
     */
    public static boolean estaVacio(String texto) {
        return texto == null || texto.isEmpty();
    }

    /**
     * Comprobación sencilla de formato de correo (la misma expresión que {@code validacion.js}).
     *
     * @param correo correo a revisar
     * @return {@code true} si tiene la forma {@code usuario@dominio.ext}
     */
    public static boolean esCorreoValido(String correo) {
        return correo != null && correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    /**
     * Revisa la longitud mínima de la contraseña en el servidor (no basta con {@code validacion.js},
     * que el usuario puede saltarse).
     *
     * @param password contraseña en texto plano
     * @return {@code true} si tiene al menos {@value #PASSWORD_MINIMA} caracteres
     */
    public static boolean esPasswordValida(String password) {
        return password != null && password.length() >= PASSWORD_MINIMA;
    }

    /**
     * Elimina espacios al inicio y al final de un dato del formulario.
     *
     * @param texto dato recibido, puede ser nulo
     * @return el texto sin espacios en los extremos, o cadena vacía si era nulo
     */
    public static String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }

    /**
     * Valida los datos del formulario de registro. Las reglas se revisan en este orden:
     * campos obligatorios, longitud mínima de la contraseña y coincidencia de contraseñas.
     *
     * @param nombre    nombre del cliente
     * @param apellidos apellidos del cliente
     * @param correo    correo del cliente
     * @param password  contraseña
     * @param password2 confirmación de la contraseña
     * @throws ValidacionException si falta algún campo obligatorio, la contraseña tiene menos de
     *                             {@value #PASSWORD_MINIMA} caracteres o las contraseñas no coinciden
     */
    public static void validarRegistro(String nombre, String apellidos, String correo,
                                       String password, String password2) throws ValidacionException {
        if (estaVacio(nombre) || estaVacio(apellidos) || estaVacio(correo) || estaVacio(password)) {
            throw new ValidacionException(MSG_CAMPOS_OBLIGATORIOS);
        }
        if (!esPasswordValida(password)) {
            throw new ValidacionException(MSG_PASSWORD_CORTA);
        }
        if (!password.equals(password2)) {
            throw new ValidacionException(MSG_PASSWORDS_DISTINTAS);
        }
    }

    /**
     * Valida los datos del formulario de inicio de sesión.
     *
     * @param correo   correo escrito por el usuario
     * @param password contraseña escrita por el usuario
     * @throws ValidacionException si falta el correo o la contraseña
     */
    public static void validarLogin(String correo, String password) throws ValidacionException {
        if (estaVacio(correo) || estaVacio(password)) {
            throw new ValidacionException(MSG_LOGIN_VACIO);
        }
    }
}
