package cl.artemuro.model;

/**
 * Contrato de negocio para obtener un resumen legible de una solicitud de decoración.
 */
public interface Resumible {

    /**
     * Entrega una descripción resumida de la solicitud incluyendo sus datos específicos.
     *
     * @return texto descriptivo de la solicitud
     */
    String obtenerResumen();
}
