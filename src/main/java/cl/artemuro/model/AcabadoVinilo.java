package cl.artemuro.model;

/**
 * Acabados permitidos para solicitudes de Vinilo y su recargo por sector.
 */
public enum AcabadoVinilo {
    MATE("mate", 0),
    BRILLANTE("brillante", 500);

    private final String etiqueta;
    private final int recargoPorSector;

    AcabadoVinilo(String etiqueta, int recargoPorSector) {
        this.etiqueta = etiqueta;
        this.recargoPorSector = recargoPorSector;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getRecargoPorSector() {
        return recargoPorSector;
    }

    public static AcabadoVinilo fromTexto(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim();
        for (AcabadoVinilo acabado : values()) {
            if (acabado.etiqueta.equalsIgnoreCase(limpio) || acabado.name().equalsIgnoreCase(limpio)) {
                return acabado;
            }
        }
        throw new IllegalArgumentException("Acabado de vinilo no válido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
