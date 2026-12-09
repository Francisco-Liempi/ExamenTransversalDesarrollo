package cl.artemuro.model;

/**
 * Materiales permitidos para solicitudes de Vinilo y su tarifa por sector.
 */
public enum MaterialVinilo {
    PAPEL("papel", 2000),
    PVC("PVC", 3500);

    private final String etiqueta;
    private final int tarifaPorSector;

    MaterialVinilo(String etiqueta, int tarifaPorSector) {
        this.etiqueta = etiqueta;
        this.tarifaPorSector = tarifaPorSector;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getTarifaPorSector() {
        return tarifaPorSector;
    }

    public static MaterialVinilo fromTexto(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim();
        for (MaterialVinilo mat : values()) {
            if (mat.etiqueta.equalsIgnoreCase(limpio) || mat.name().equalsIgnoreCase(limpio)) {
                return mat;
            }
        }
        throw new IllegalArgumentException("Material de vinilo no válido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
