package cl.gymflow.gimnasio.exception;

/**
 * Excepción para errores de validación de datos ingresados por el usuario.
 */
public class ValidacionException extends Exception {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
