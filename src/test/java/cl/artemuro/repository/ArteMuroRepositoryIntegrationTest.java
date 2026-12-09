package cl.artemuro.repository;

import cl.artemuro.dao.ClienteDAO;
import cl.artemuro.dao.DatabaseConnection;
import cl.artemuro.dao.OrdenDecoracionDAO;
import cl.artemuro.dao.impl.ClienteDAOImpl;
import cl.artemuro.dao.impl.OrdenDecoracionDAOImpl;
import cl.artemuro.model.AcabadoVinilo;
import cl.artemuro.model.Cliente;
import cl.artemuro.model.EstadoOrden;
import cl.artemuro.model.MaterialVinilo;
import cl.artemuro.model.OrdenDecoracion;
import cl.artemuro.model.Pintura;
import cl.artemuro.model.SuperficiePintura;
import cl.artemuro.model.Vinilo;
import cl.artemuro.model.exception.CodigoDuplicadoException;
import cl.artemuro.model.exception.LimiteSolicitudesException;
import cl.artemuro.model.exception.PersistenciaException;
import cl.artemuro.model.exception.ValidacionNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArteMuroRepositoryIntegrationTest {

    private DatabaseConnection dbConnection;
    private ArteMuroRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        dbConnection = new DatabaseConnection(
                "jdbc:h2:mem:artemuro_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
                "sa",
                "",
                "org.h2.Driver");

        try (Connection conn = dbConnection.abrirConexion();
             Statement st = conn.createStatement()) {
            st.execute("DROP TABLE IF EXISTS ordenes_vinilo");
            st.execute("DROP TABLE IF EXISTS ordenes_pintura");
            st.execute("DROP TABLE IF EXISTS ordenes_decoracion");
            st.execute("DROP TABLE IF EXISTS clientes");

            st.execute("""
                    CREATE TABLE clientes (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        codigo VARCHAR(10) NOT NULL UNIQUE,
                        nombre VARCHAR(120) NOT NULL,
                        correo VARCHAR(120) NOT NULL
                    )
                    """);
            st.execute("""
                    CREATE TABLE ordenes_decoracion (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        codigo VARCHAR(10) NOT NULL UNIQUE,
                        tipo VARCHAR(20) NOT NULL,
                        descripcion VARCHAR(255) NOT NULL,
                        cantidad_sectores INT NOT NULL,
                        estado VARCHAR(30) NOT NULL,
                        cliente_id INT NOT NULL,
                        FOREIGN KEY (cliente_id) REFERENCES clientes(id)
                    )
                    """);
            st.execute("""
                    CREATE TABLE ordenes_pintura (
                        orden_id INT PRIMARY KEY,
                        metros_cuadrados INT NOT NULL,
                        superficie VARCHAR(20) NOT NULL,
                        FOREIGN KEY (orden_id) REFERENCES ordenes_decoracion(id) ON DELETE CASCADE
                    )
                    """);
            st.execute("""
                    CREATE TABLE ordenes_vinilo (
                        orden_id INT PRIMARY KEY,
                        material VARCHAR(20) NOT NULL,
                        acabado VARCHAR(20) NOT NULL,
                        FOREIGN KEY (orden_id) REFERENCES ordenes_decoracion(id) ON DELETE CASCADE
                    )
                    """);
        }

        ClienteDAO clienteDAO = new ClienteDAOImpl(dbConnection);
        OrdenDecoracionDAO ordenDAO = new OrdenDecoracionDAOImpl(dbConnection);
        repository = new ArteMuroRepository(clienteDAO, ordenDAO);
        repository.cargarDatos();
    }

    @Test
    void registrarEditarEliminarYTotales() throws ValidacionNegocioException, PersistenciaException {
        Cliente clienteNuevo = new Cliente("ENT-0001", "Galería Horizonte", "hola@horizonte.cl");

        Pintura p1 = new Pintura("MUR-0001", "Mural acceso", 2, EstadoOrden.FINALIZADA,
                clienteNuevo, 10, SuperficiePintura.RUGOSA);
        repository.registrarOrden(p1);

        // Toda solicitud nueva debe iniciar en Pendiente
        assertEquals(1, repository.contarTotalSolicitudes());
        assertEquals(EstadoOrden.PENDIENTE, repository.getOrdenesObservable().get(0).getEstado());
        assertEquals(3000, repository.calcularValorTotal());

        Cliente clientePersistido = repository.getClientesObservable().get(0);
        Vinilo v1 = new Vinilo("MUR-0002", "Vitrina central", 3, EstadoOrden.PENDIENTE,
                clientePersistido, MaterialVinilo.PVC, AcabadoVinilo.BRILLANTE);
        repository.registrarOrden(v1);

        assertEquals(2, repository.contarTotalSolicitudes());
        assertEquals(15000, repository.calcularValorTotal());

        // Editar estado y cambiar atributos
        OrdenDecoracion registrada = repository.getOrdenesObservable().get(0);
        registrada.setEstado(EstadoOrden.EN_PROCESO);
        registrada.setDescripcion("Mural acceso renovado");
        repository.actualizarOrden(registrada, registrada.getCliente().getId());

        assertEquals(EstadoOrden.EN_PROCESO, repository.getOrdenesObservable().get(0).getEstado());
        assertEquals("Mural acceso renovado", repository.getOrdenesObservable().get(0).getDescripcion());

        // Búsquedas sobrecargadas
        assertEquals(1, repository.buscar("MUR-0002").size());
        assertEquals(2, repository.buscar("horizonte").size());
        assertEquals(2, repository.buscar(clientePersistido).size());
        assertEquals(1, repository.buscar(EstadoOrden.EN_PROCESO).size());

        // Eliminar
        repository.eliminarOrden(repository.getOrdenesObservable().get(0));
        assertEquals(1, repository.contarTotalSolicitudes());
        assertEquals(12000, repository.calcularValorTotal());
    }

    @Test
    void rechazaCodigoDuplicadoYLimitePorCliente() throws ValidacionNegocioException, PersistenciaException {
        Cliente cliente = repository.registrarCliente(
                new Cliente("ENT-0010", "Café Norte", "contacto@cafenorte.cl"));

        for (int i = 1; i <= 5; i++) {
            Pintura orden = new Pintura(
                    String.format("MUR-000%d", i),
                    "Mural " + i,
                    1,
                    EstadoOrden.PENDIENTE,
                    cliente,
                    10,
                    SuperficiePintura.LISA);
            repository.registrarOrden(orden);
        }

        // Duplicado
        Pintura duplicada = new Pintura("MUR-0001", "Duplicada", 1, EstadoOrden.PENDIENTE,
                cliente, 10, SuperficiePintura.LISA);
        assertThrows(CodigoDuplicadoException.class, () -> repository.registrarOrden(duplicada));

        // Sexta orden para el mismo cliente
        Pintura sexta = new Pintura("MUR-0006", "Exceso limite", 1, EstadoOrden.PENDIENTE,
                cliente, 10, SuperficiePintura.LISA);
        assertThrows(LimiteSolicitudesException.class, () -> repository.registrarOrden(sexta));

        // También rechaza reasignación hacia un cliente que ya tiene 5 solicitudes
        Cliente otroCliente = repository.registrarCliente(
                new Cliente("ENT-0011", "Estudio Sur", "contacto@estudiosur.cl"));
        OrdenDecoracion ordenOtro = repository.registrarOrden(new Vinilo(
                "MUR-0007", "Vinilo sur", 1, EstadoOrden.PENDIENTE,
                otroCliente, MaterialVinilo.PAPEL, AcabadoVinilo.MATE));
        ordenOtro.setCliente(cliente);
        assertThrows(LimiteSolicitudesException.class,
                () -> repository.actualizarOrden(ordenOtro, otroCliente.getId()));
    }

    @Test
    void fallaConexionLanzaPersistenciaException() throws PersistenciaException {
        DatabaseConnection malaConexion = new DatabaseConnection(
                "jdbc:mysql://127.0.0.1:33999/inexistente?connectTimeout=500",
                "usuario_invalido",
                "clave",
                "com.mysql.cj.jdbc.Driver");
        ArteMuroRepository repoConError = new ArteMuroRepository(
                new ClienteDAOImpl(malaConexion),
                new OrdenDecoracionDAOImpl(malaConexion));

        PersistenciaException ex = assertThrows(PersistenciaException.class, repoConError::cargarDatos);
        assertTrue(ex.getMessage().contains("No se pudo conectar con la base de datos"));
    }
}
