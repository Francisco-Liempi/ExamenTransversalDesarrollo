package cl.artemuro.dao;

import cl.artemuro.model.exception.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Administra la configuración y apertura/cierre de conexiones JDBC hacia MySQL.
 */
public class DatabaseConnection {

    private static final String DEFAULT_PROPERTIES = "/db.properties";

    private final String url;
    private final String user;
    private final String password;
    private final String driver;

    public DatabaseConnection() throws PersistenciaException {
        Properties props = new Properties();
        try (InputStream is = DatabaseConnection.class.getResourceAsStream(DEFAULT_PROPERTIES)) {
            if (is == null) {
                throw new PersistenciaException("No se encontró el archivo de configuración " + DEFAULT_PROPERTIES);
            }
            props.load(is);
        } catch (IOException e) {
            throw new PersistenciaException("Error al leer la configuración de base de datos.", e);
        }

        this.url = resolverParametro("ARTEMURO_DB_URL", props.getProperty("db.url", ""));
        this.user = resolverParametro("ARTEMURO_DB_USER", props.getProperty("db.user", ""));
        this.password = resolverParametro("ARTEMURO_DB_PASSWORD", props.getProperty("db.password", ""));
        this.driver = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
        cargarDriver();
    }

    /**
     * Constructor parametrizado para pruebas o configuraciones alternativas.
     */
    public DatabaseConnection(String url, String user, String password, String driver) throws PersistenciaException {
        this.url = url;
        this.user = user;
        this.password = password;
        this.driver = driver;
        cargarDriver();
    }

    private String resolverParametro(String envVar, String fallback) {
        String env = System.getenv(envVar);
        return (env != null && !env.isBlank()) ? env : fallback;
    }

    private void cargarDriver() throws PersistenciaException {
        try {
            if (driver != null && !driver.isBlank()) {
                Class.forName(driver);
            }
        } catch (ClassNotFoundException e) {
            throw new PersistenciaException("No se pudo cargar el driver JDBC: " + driver, e);
        }
    }

    /**
     * Abre una nueva conexión JDBC.
     *
     * @return conexión activa
     * @throws PersistenciaException si falla la conexión con el motor de base de datos
     */
    public Connection abrirConexion() throws PersistenciaException {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo conectar con la base de datos. Verifique que MySQL esté activo y las credenciales en db.properties sean correctas.",
                    e);
        }
    }

    /**
     * Cierra de forma segura una conexión abierta.
     *
     * @param conexion conexión a cerrar
     */
    public void cerrarConexion(Connection conexion) {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                }
            } catch (SQLException ignored) {
                // Se ignora el error al cerrar para no ocultar la excepción principal
            }
        }
    }

    /**
     * Libera de forma segura ResultSet, PreparedStatement y Connection.
     */
    public void cerrarRecursos(ResultSet rs, PreparedStatement ps, Connection conn) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException ignored) {
            }
        }
        if (ps != null) {
            try {
                ps.close();
            } catch (SQLException ignored) {
            }
        }
        cerrarConexion(conn);
    }
}
