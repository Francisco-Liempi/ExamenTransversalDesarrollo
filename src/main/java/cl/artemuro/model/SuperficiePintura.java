package cl.artemuro.model;

/**
 * Tipos de superficie permitidos para solicitudes de Pintura y su tarifa por m2.
 */
public enum SuperficiePintura {
    LISA("lisa", 50),
    RUGOSA("rugosa", 150);

    private final String etiqueta;
    private final int tarifaPorMetro;

    SuperficiePintura(String etiqueta, int tarifaPorMetro) {
        this.etiqueta = etiqueta;
        this.tarifaPorMetro = tarifaPorMetro;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getTarifaPorMetro() {
        return tarifaPorMetro;
    }

    public static SuperficiePintura fromTexto(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim();
        for (SuperficiePintura sup : values()) {
            if (sup.etiqueta.equalsIgnoreCase(limpio) || sup.name().equalsIgnoreCase(limpio)) {
                return sup;
            }
        }
        throw new IllegalArgumentException("Superficie de pintura no válida: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
