package cl.gymflow.gimnasio.exception;

/**
 * Excepción para errores ocurridos en la capa de persistencia.
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
