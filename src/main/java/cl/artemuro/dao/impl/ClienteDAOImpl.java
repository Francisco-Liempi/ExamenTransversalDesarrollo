package cl.artemuro.dao.impl;

import cl.artemuro.dao.ClienteDAO;
import cl.artemuro.dao.DatabaseConnection;
import cl.artemuro.model.Cliente;
import cl.artemuro.model.exception.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC para el acceso a datos de Cliente en MySQL.
 */
public class ClienteDAOImpl implements ClienteDAO {

    private static final String SQL_LISTAR_TODOS =
            "SELECT id, codigo, nombre, correo FROM clientes ORDER BY codigo ASC";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id, codigo, nombre, correo FROM clientes WHERE id = ?";
    private static final String SQL_BUSCAR_POR_CODIGO =
            "SELECT id, codigo, nombre, correo FROM clientes WHERE codigo = ?";
    private static final String SQL_EXISTE_CODIGO =
            "SELECT 1 FROM clientes WHERE codigo = ? LIMIT 1";
    private static final String SQL_INSERTAR =
            "INSERT INTO clientes (codigo, nombre, correo) VALUES (?, ?, ?)";

    private final DatabaseConnection databaseConnection;

    public ClienteDAOImpl(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conn = databaseConnection.abrirConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapearCliente(rs));
            }
            return clientes;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los clientes desde la base de datos.", e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorId(int id) throws PersistenciaException {
        return buscarUnico(SQL_BUSCAR_POR_ID, ps -> ps.setInt(1, id), "Error al buscar cliente por ID.");
    }

    @Override
    public Optional<Cliente> buscarPorCodigo(String codigo) throws PersistenciaException {
        return buscarUnico(SQL_BUSCAR_POR_CODIGO, ps -> ps.setString(1, codigo), "Error al buscar cliente por código.");
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        try (Connection conn = databaseConnection.abrirConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTE_CODIGO)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar existencia del código de cliente.", e);
        }
    }

    @Override
    public Cliente insertar(Cliente cliente) throws PersistenciaException {
        try (Connection conn = databaseConnection.abrirConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se pudo registrar el cliente (0 filas afectadas).");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cliente.setId(keys.getInt(1));
                } else {
                    throw new PersistenciaException("No se obtuvo el identificador generado para el cliente.");
                }
            }
            return cliente;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el cliente en la base de datos: " + e.getMessage(), e);
        }
    }

    private Optional<Cliente> buscarUnico(String sql, ParametroSetter setter, String mensajeError)
            throws PersistenciaException {
        try (Connection conn = databaseConnection.abrirConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.apply(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearCliente(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException(mensajeError, e);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("id"),
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("correo"));
    }

    @FunctionalInterface
    private interface ParametroSetter {
        void apply(PreparedStatement ps) throws SQLException;
    }
}
