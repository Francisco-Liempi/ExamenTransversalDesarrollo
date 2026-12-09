package cl.artemuro.model;

/**
 * Estados posibles de una solicitud de decoración mural.
 */
public enum EstadoOrden {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Convierte un texto proveniente de base de datos o entrada en su estado correspondiente.
     *
     * @param texto nombre del estado
     * @return valor de EstadoOrden
     */
    public static EstadoOrden fromTexto(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim();
        for (EstadoOrden estado : values()) {
            if (estado.etiqueta.equalsIgnoreCase(limpio) || estado.name().equalsIgnoreCase(limpio)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado de orden no válido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
