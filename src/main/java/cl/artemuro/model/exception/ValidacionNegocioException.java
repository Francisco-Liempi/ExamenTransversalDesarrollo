package cl.artemuro.model.exception;

/**
 * Excepción lanzada cuando los datos o reglas de negocio de ArteMuro no se cumplen.
 */
public class ValidacionNegocioException extends Exception {

    public ValidacionNegocioException(String mensaje) {
        super(mensaje);
    }
}
