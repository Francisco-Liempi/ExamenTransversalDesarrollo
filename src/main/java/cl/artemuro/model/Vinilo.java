package cl.artemuro.model;

import cl.artemuro.model.exception.ValidacionNegocioException;

/**
 * Solicitud de decoración mural de tipo Vinilo.
 */
public class Vinilo extends OrdenDecoracion implements Resumible {

    private MaterialVinilo material;
    private AcabadoVinilo acabado;

    public Vinilo(String codigo,
                  String descripcion,
                  int cantidadSectores,
                  EstadoOrden estado,
                  Cliente cliente,
                  MaterialVinilo material,
                  AcabadoVinilo acabado) {
        this(null, codigo, descripcion, cantidadSectores, estado, cliente, material, acabado);
    }

    public Vinilo(Integer id,
                  String codigo,
                  String descripcion,
                  int cantidadSectores,
                  EstadoOrden estado,
                  Cliente cliente,
                  MaterialVinilo material,
                  AcabadoVinilo acabado) {
        super(id, codigo, descripcion, cantidadSectores, estado, cliente);
        this.material = material;
        this.acabado = acabado;
    }

    @Override
    public int calcularValor() {
        return getCantidadSectores() * (material.getTarifaPorSector() + acabado.getRecargoPorSector());
    }

    @Override
    public String getTipoNombre() {
        return "Vinilo";
    }

    @Override
    public void validar() throws ValidacionNegocioException {
        validarCamposComunes();
        if (material == null) {
            throw new ValidacionNegocioException("Debe seleccionar un material válido (papel o PVC).");
        }
        if (acabado == null) {
            throw new ValidacionNegocioException("Debe seleccionar un acabado válido (mate o brillante).");
        }
    }

    @Override
    public String obtenerResumen() {
        return String.format(
                "Vinilo [%s] | Cliente: %s (%s) | %s | %d sector(es), material %s, acabado %s | Estado: %s | Valor: %s",
                getCodigo(),
                getCliente().getNombre(),
                getCliente().getCodigo(),
                getDescripcion(),
                getCantidadSectores(),
                material.getEtiqueta(),
                acabado.getEtiqueta(),
                getEstado().getEtiqueta(),
                getValorFormateado());
    }

    public MaterialVinilo getMaterial() {
        return material;
    }

    public void setMaterial(MaterialVinilo material) {
        this.material = material;
    }

    public AcabadoVinilo getAcabado() {
        return acabado;
    }

    public void setAcabado(AcabadoVinilo acabado) {
        this.acabado = acabado;
    }
}
