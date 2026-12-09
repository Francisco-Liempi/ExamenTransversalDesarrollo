package cl.artemuro.model.exception;

/**
 * Excepción lanzada cuando se supera el máximo permitido de 5 solicitudes por cliente.
 */
public class LimiteSolicitudesException extends ValidacionNegocioException {

    public LimiteSolicitudesException(String mensaje) {
        super(mensaje);
    }
}
