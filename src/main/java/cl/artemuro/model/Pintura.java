package cl.artemuro.model;

import cl.artemuro.model.exception.ValidacionNegocioException;

/**
 * Solicitud de decoración mural de tipo Pintura.
 */
public class Pintura extends OrdenDecoracion implements Resumible {

    public static final int MIN_METROS_CUADRADOS = 1;
    public static final int MAX_METROS_CUADRADOS = 500;

    private int metrosCuadrados;
    private SuperficiePintura superficie;

    public Pintura(String codigo,
                   String descripcion,
                   int cantidadSectores,
                   EstadoOrden estado,
                   Cliente cliente,
                   int metrosCuadrados,
                   SuperficiePintura superficie) {
        this(null, codigo, descripcion, cantidadSectores, estado, cliente, metrosCuadrados, superficie);
    }

    public Pintura(Integer id,
                   String codigo,
                   String descripcion,
                   int cantidadSectores,
                   EstadoOrden estado,
                   Cliente cliente,
                   int metrosCuadrados,
                   SuperficiePintura superficie) {
        super(id, codigo, descripcion, cantidadSectores, estado, cliente);
        this.metrosCuadrados = metrosCuadrados;
        this.superficie = superficie;
    }

    @Override
    public int calcularValor() {
        return getCantidadSectores() * metrosCuadrados * superficie.getTarifaPorMetro();
    }

    @Override
    public String getTipoNombre() {
        return "Pintura";
    }

    @Override
    public void validar() throws ValidacionNegocioException {
        validarCamposComunes();
        if (metrosCuadrados < MIN_METROS_CUADRADOS || metrosCuadrados > MAX_METROS_CUADRADOS) {
            throw new ValidacionNegocioException(
                    "Los metros cuadrados deben estar entre " + MIN_METROS_CUADRADOS + " y " + MAX_METROS_CUADRADOS + ".");
        }
        if (superficie == null) {
            throw new ValidacionNegocioException("Debe seleccionar una superficie válida (lisa o rugosa).");
        }
    }

    @Override
    public String obtenerResumen() {
        return String.format(
                "Pintura [%s] | Cliente: %s (%s) | %s | %d sector(es), %d m², superficie %s | Estado: %s | Valor: %s",
                getCodigo(),
                getCliente().getNombre(),
                getCliente().getCodigo(),
                getDescripcion(),
                getCantidadSectores(),
                metrosCuadrados,
                superficie.getEtiqueta(),
                getEstado().getEtiqueta(),
                getValorFormateado());
    }

    public int getMetrosCuadrados() {
        return metrosCuadrados;
    }

    public void setMetrosCuadrados(int metrosCuadrados) {
        this.metrosCuadrados = metrosCuadrados;
    }

    public SuperficiePintura getSuperficie() {
        return superficie;
    }

    public void setSuperficie(SuperficiePintura superficie) {
        this.superficie = superficie;
    }
}
