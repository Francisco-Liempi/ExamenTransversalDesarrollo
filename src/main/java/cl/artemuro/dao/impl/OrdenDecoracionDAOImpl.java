package cl.artemuro.dao.impl;

import cl.artemuro.dao.DatabaseConnection;
import cl.artemuro.dao.OrdenDecoracionDAO;
import cl.artemuro.model.AcabadoVinilo;
import cl.artemuro.model.Cliente;
import cl.artemuro.model.EstadoOrden;
import cl.artemuro.model.MaterialVinilo;
import cl.artemuro.model.OrdenDecoracion;
import cl.artemuro.model.Pintura;
import cl.artemuro.model.SuperficiePintura;
import cl.artemuro.model.Vinilo;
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
 * Implementación JDBC para la persistencia de OrdenDecoracion (Pintura y Vinilo) en MySQL.
 */
public class OrdenDecoracionDAOImpl implements OrdenDecoracionDAO {

    private static final String SQL_BASE_SELECT = """
            SELECT o.id AS orden_id, o.codigo AS orden_codigo, o.tipo, o.descripcion,
                   o.cantidad_sectores, o.estado,
                   c.id AS cliente_id, c.codigo AS cliente_codigo, c.nombre AS cliente_nombre, c.correo AS cliente_correo,
                   p.metros_cuadrados, p.superficie,
                   v.material, v.acabado
            FROM ordenes_decoracion o
            INNER JOIN clientes c ON o.cliente_id = c.id
            LEFT JOIN ordenes_pintura p ON o.id = p.orden_id
            LEFT JOIN ordenes_vinilo v ON o.id = v.orden_id
            """;

    private static final String SQL_LISTAR_TODAS = SQL_BASE_SELECT + " ORDER BY o.codigo ASC";
    private static final String SQL_BUSCAR_POR_CODIGO = SQL_BASE_SELECT + " WHERE o.codigo = ?";
    private static final String SQL_EXISTE_CODIGO = "SELECT 1 FROM ordenes_decoracion WHERE codigo = ? LIMIT 1";
    private static final String SQL_CONTAR_POR_CLIENTE = "SELECT COUNT(*) FROM ordenes_decoracion WHERE cliente_id = ?";

    private static final String SQL_INSERT_ORDEN =
            "INSERT INTO ordenes_decoracion (codigo, tipo, descripcion, cantidad_sectores, estado, cliente_id) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_PINTURA =
            "INSERT INTO ordenes_pintura (orden_id, metros_cuadrados, superficie) VALUES (?, ?, ?)";
    private static final String SQL_INSERT_VINILO =
            "INSERT INTO ordenes_vinilo (orden_id, material, acabado) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE_ORDEN =
            "UPDATE ordenes_decoracion SET tipo = ?, descripcion = ?, cantidad_sectores = ?, estado = ?, cliente_id = ? WHERE id = ?";
    private static final String SQL_DELETE_PINTURA = "DELETE FROM ordenes_pintura WHERE orden_id = ?";
    private static final String SQL_DELETE_VINILO = "DELETE FROM ordenes_vinilo WHERE orden_id = ?";
    private static final String SQL_DELETE_ORDEN = "DELETE FROM ordenes_decoracion WHERE id = ?";

    private final DatabaseConnection databaseConnection;

    public OrdenDecoracionDAOImpl(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    @Override
    public List<OrdenDecoracion> listarTodas() throws PersistenciaException {
        List<OrdenDecoracion> ordenes = new ArrayList<>();
        try (Connection conn = databaseConnection.abrirConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR_TODAS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ordenes.add(mapearOrden(rs));
            }
            return ordenes;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las solicitudes desde la base de datos.", e);
        }
    }

    @Override
    public Optional<OrdenDecoracion> buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection conn = databaseConnection.abrirConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_POR_CODIGO)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearOrden(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la solicitud por código.", e);
        }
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
            throw new PersistenciaException("Error al verificar existencia del código de solicitud.", e);
        }
    }

    @Override
    public int contarPorClienteId(int clienteId) throws PersistenciaException {
        try (Connection conn = databaseConnection.abrirConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_CONTAR_POR_CLIENTE)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar las solicitudes asociadas al cliente.", e);
        }
    }

    @Override
    public OrdenDecoracion insertar(OrdenDecoracion orden) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = databaseConnection.abrirConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement psOrden = conn.prepareStatement(SQL_INSERT_ORDEN, Statement.RETURN_GENERATED_KEYS)) {
                psOrden.setString(1, orden.getCodigo());
                psOrden.setString(2, obtenerTipoBD(orden));
                psOrden.setString(3, orden.getDescripcion());
                psOrden.setInt(4, orden.getCantidadSectores());
                psOrden.setString(5, orden.getEstado().getEtiqueta());
                psOrden.setInt(6, orden.getCliente().getId());

                int filas = psOrden.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se pudo insertar la solicitud (0 filas afectadas).");
                }
                try (ResultSet keys = psOrden.getGeneratedKeys()) {
                    if (keys.next()) {
                        orden.setId(keys.getInt(1));
                    } else {
                        throw new PersistenciaException("No se generó el identificador de la solicitud.");
                    }
                }
            }

            insertarSubtipo(conn, orden);
            conn.commit();
            return orden;
        } catch (SQLException | PersistenciaException e) {
            revertirTransaccion(conn);
            if (e instanceof PersistenciaException pe) {
                throw pe;
            }
            throw new PersistenciaException("Error al registrar la solicitud en la base de datos: " + e.getMessage(), e);
        } finally {
            restaurarAutoCommitYCerrar(conn);
        }
    }

    @Override
    public void actualizar(OrdenDecoracion orden) throws PersistenciaException {
        if (orden.getId() == null) {
            throw new PersistenciaException("No es posible actualizar una solicitud sin identificador.");
        }
        Connection conn = null;
        try {
            conn = databaseConnection.abrirConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement psOrden = conn.prepareStatement(SQL_UPDATE_ORDEN)) {
                psOrden.setString(1, obtenerTipoBD(orden));
                psOrden.setString(2, orden.getDescripcion());
                psOrden.setInt(3, orden.getCantidadSectores());
                psOrden.setString(4, orden.getEstado().getEtiqueta());
                psOrden.setInt(5, orden.getCliente().getId());
                psOrden.setInt(6, orden.getId());

                int filas = psOrden.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se encontró la solicitud a actualizar en la base de datos.");
                }
            }

            // Limpia registros previos de subtipo para soportar edición consistente incluso si cambia de Pintura a Vinilo
            ejecutarDeleteSubtipo(conn, SQL_DELETE_PINTURA, orden.getId());
            ejecutarDeleteSubtipo(conn, SQL_DELETE_VINILO, orden.getId());
            insertarSubtipo(conn, orden);

            conn.commit();
        } catch (SQLException | PersistenciaException e) {
            revertirTransaccion(conn);
            if (e instanceof PersistenciaException pe) {
                throw pe;
            }
            throw new PersistenciaException("Error al actualizar la solicitud en la base de datos: " + e.getMessage(), e);
        } finally {
            restaurarAutoCommitYCerrar(conn);
        }
    }

    @Override
    public void eliminar(int ordenId) throws PersistenciaException {
        try (Connection conn = databaseConnection.abrirConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE_ORDEN)) {
            ps.setInt(1, ordenId);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("La solicitud seleccionada ya no existe en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la solicitud de la base de datos.", e);
        }
    }

    private void insertarSubtipo(Connection conn, OrdenDecoracion orden) throws SQLException, PersistenciaException {
        if (orden instanceof Pintura pintura) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_PINTURA)) {
                ps.setInt(1, pintura.getId());
                ps.setInt(2, pintura.getMetrosCuadrados());
                ps.setString(3, pintura.getSuperficie().getEtiqueta());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo registrar el detalle de Pintura.");
                }
            }
        } else if (orden instanceof Vinilo vinilo) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_VINILO)) {
                ps.setInt(1, vinilo.getId());
                ps.setString(2, vinilo.getMaterial().getEtiqueta());
                ps.setString(3, vinilo.getAcabado().getEtiqueta());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo registrar el detalle de Vinilo.");
                }
            }
        } else {
            throw new PersistenciaException("Subtipo de orden no soportado para persistencia.");
        }
    }

    private void ejecutarDeleteSubtipo(Connection conn, String sql, int ordenId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ordenId);
            ps.executeUpdate();
        }
    }

    private String obtenerTipoBD(OrdenDecoracion orden) throws PersistenciaException {
        if (orden instanceof Pintura) {
            return "PINTURA";
        }
        if (orden instanceof Vinilo) {
            return "VINILO";
        }
        throw new PersistenciaException("Tipo de orden desconocido.");
    }

    private OrdenDecoracion mapearOrden(ResultSet rs) throws SQLException, PersistenciaException {
        Cliente cliente = new Cliente(
                rs.getInt("cliente_id"),
                rs.getString("cliente_codigo"),
                rs.getString("cliente_nombre"),
                rs.getString("cliente_correo"));

        int ordenId = rs.getInt("orden_id");
        String codigo = rs.getString("orden_codigo");
        String tipo = rs.getString("tipo");
        String descripcion = rs.getString("descripcion");
        int sectores = rs.getInt("cantidad_sectores");
        try {
            EstadoOrden estado = EstadoOrden.fromTexto(rs.getString("estado"));

            if ("PINTURA".equalsIgnoreCase(tipo)) {
                int metros = rs.getInt("metros_cuadrados");
                SuperficiePintura superficie = SuperficiePintura.fromTexto(rs.getString("superficie"));
                return new Pintura(ordenId, codigo, descripcion, sectores, estado, cliente, metros, superficie);
            } else if ("VINILO".equalsIgnoreCase(tipo)) {
                MaterialVinilo material = MaterialVinilo.fromTexto(rs.getString("material"));
                AcabadoVinilo acabado = AcabadoVinilo.fromTexto(rs.getString("acabado"));
                return new Vinilo(ordenId, codigo, descripcion, sectores, estado, cliente, material, acabado);
            }
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Registro inconsistente en base de datos: " + e.getMessage(), e);
        }
        throw new PersistenciaException("Registro inconsistente: tipo de orden desconocido '" + tipo + "'.");
    }

    private void revertirTransaccion(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void restaurarAutoCommitYCerrar(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
            databaseConnection.cerrarConexion(conn);
        }
    }
}
