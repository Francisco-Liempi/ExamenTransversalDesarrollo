package cl.artemuro.model.exception;

/**
 * Excepción lanzada ante fallos de conexión o ejecución en la base de datos.
 */
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
