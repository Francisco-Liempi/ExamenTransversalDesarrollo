package cl.artemuro.model.exception;

/**
 * Excepción lanzada cuando se intenta registrar un código de solicitud o cliente ya existente.
 */
public class CodigoDuplicadoException extends ValidacionNegocioException {

    public CodigoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
