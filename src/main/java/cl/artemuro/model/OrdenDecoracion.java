package cl.artemuro.model;

import cl.artemuro.model.exception.ValidacionNegocioException;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Clase abstracta base para las solicitudes de decoración mural.
 */
public abstract class OrdenDecoracion implements Resumible {

    public static final int MIN_SECTORES = 1;
    public static final int MAX_SECTORES = 100;
    private static final Pattern PATRON_CODIGO = Pattern.compile("^MUR-\\d{4}$");

    private Integer id;
    private final String codigo;
    private String descripcion;
    private int cantidadSectores;
    private EstadoOrden estado;
    private Cliente cliente;

    protected OrdenDecoracion(String codigo,
                              String descripcion,
                              int cantidadSectores,
                              EstadoOrden estado,
                              Cliente cliente) {
        this(null, codigo, descripcion, cantidadSectores, estado, cliente);
    }

    protected OrdenDecoracion(Integer id,
                              String codigo,
                              String descripcion,
                              int cantidadSectores,
                              EstadoOrden estado,
                              Cliente cliente) {
        this.id = id;
        this.codigo = codigo != null ? codigo.trim().toUpperCase() : "";
        this.descripcion = descripcion != null ? descripcion.trim() : "";
        this.cantidadSectores = cantidadSectores;
        this.estado = estado != null ? estado : EstadoOrden.PENDIENTE;
        this.cliente = cliente;
    }

    /**
     * Calcula el valor total de la solicitud en pesos chilenos.
     *
     * @return valor calculado en CLP
     */
    public abstract int calcularValor();

    /**
     * Retorna el nombre legible del tipo de solicitud ("Pintura" o "Vinilo").
     *
     * @return nombre del tipo
     */
    public abstract String getTipoNombre();

    /**
     * Valida los atributos comunes y específicos de la orden.
     *
     * @throws ValidacionNegocioException si existe algún incumplimiento de regla
     */
    public abstract void validar() throws ValidacionNegocioException;

    /**
     * Valida los atributos comunes de toda orden de decoración.
     *
     * @throws ValidacionNegocioException si algún campo común es inválido
     */
    protected void validarCamposComunes() throws ValidacionNegocioException {
        if (!PATRON_CODIGO.matcher(codigo).matches()) {
            throw new ValidacionNegocioException(
                    "El código de la solicitud debe tener el formato MUR-0001 (MUR- seguido de 4 dígitos).");
        }
        if (descripcion.isEmpty()) {
            throw new ValidacionNegocioException("La descripción de la solicitud no puede estar vacía.");
        }
        if (cantidadSectores < MIN_SECTORES || cantidadSectores > MAX_SECTORES) {
            throw new ValidacionNegocioException(
                    "La cantidad de sectores debe estar entre " + MIN_SECTORES + " y " + MAX_SECTORES + ".");
        }
        if (estado == null) {
            throw new ValidacionNegocioException("El estado de la solicitud es obligatorio.");
        }
        if (cliente == null) {
            throw new ValidacionNegocioException("Debe asociar un cliente a la solicitud.");
        }
        cliente.validar();
    }

    /**
     * Formatea un monto entero en pesos chilenos con separador de miles por punto (ej: $12.000).
     *
     * @param monto monto en CLP
     * @return texto formateado
     */
    public static String formatearMoneda(int monto) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        DecimalFormat formato = new DecimalFormat("$#,##0", simbolos);
        return formato.format(monto);
    }

    public String getValorFormateado() {
        return formatearMoneda(calcularValor());
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion != null ? descripcion.trim() : "";
    }

    public int getCantidadSectores() {
        return cantidadSectores;
    }

    public void setCantidadSectores(int cantidadSectores) {
        this.cantidadSectores = cantidadSectores;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrdenDecoracion that)) {
            return false;
        }
        return Objects.equals(codigo, that.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}
