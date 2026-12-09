package cl.artemuro.model;

import cl.artemuro.model.exception.ValidacionNegocioException;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Entidad relacionada que representa a un cliente de ArteMuro.
 */
public class Cliente {

    private static final Pattern PATRON_CODIGO = Pattern.compile("^ENT-\\d{4}$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Integer id;
    private final String codigo;
    private String nombre;
    private String correo;

    public Cliente(String codigo, String nombre, String correo) {
        this(null, codigo, nombre, correo);
    }

    public Cliente(Integer id, String codigo, String nombre, String correo) {
        this.id = id;
        this.codigo = codigo != null ? codigo.trim().toUpperCase() : "";
        this.nombre = nombre != null ? nombre.trim() : "";
        this.correo = correo != null ? correo.trim() : "";
    }

    /**
     * Valida los atributos obligatorios y formatos del cliente.
     *
     * @throws ValidacionNegocioException si algún dato es inválido o está vacío
     */
    public void validar() throws ValidacionNegocioException {
        if (!PATRON_CODIGO.matcher(codigo).matches()) {
            throw new ValidacionNegocioException(
                    "El código del cliente debe tener el formato ENT-0001 (ENT- seguido de 4 dígitos).");
        }
        if (nombre.isEmpty()) {
            throw new ValidacionNegocioException("El nombre del cliente es obligatorio.");
        }
        if (correo.isEmpty() || !PATRON_CORREO.matcher(correo).matches()) {
            throw new ValidacionNegocioException(
                    "El correo del cliente es obligatorio y debe tener un formato válido (ejemplo@dominio.cl).");
        }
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

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre != null ? nombre.trim() : "";
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo != null ? correo.trim() : "";
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cliente cliente)) {
            return false;
        }
        return Objects.equals(codigo, cliente.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}
