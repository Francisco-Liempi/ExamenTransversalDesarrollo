package cl.artemuro.repository;

import cl.artemuro.dao.ClienteDAO;
import cl.artemuro.dao.OrdenDecoracionDAO;
import cl.artemuro.model.Cliente;
import cl.artemuro.model.EstadoOrden;
import cl.artemuro.model.OrdenDecoracion;
import cl.artemuro.model.exception.CodigoDuplicadoException;
import cl.artemuro.model.exception.LimiteSolicitudesException;
import cl.artemuro.model.exception.PersistenciaException;
import cl.artemuro.model.exception.ValidacionNegocioException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Repositorio central que coordina reglas de negocio, colección observable y persistencia vía interfaces DAO.
 */
public class ArteMuroRepository {

    public static final int MAX_SOLICITUDES_POR_CLIENTE = 5;

    private final ClienteDAO clienteDAO;
    private final OrdenDecoracionDAO ordenDecoracionDAO;
    private final ObservableList<OrdenDecoracion> ordenesObservable;
    private final ObservableList<Cliente> clientesObservable;

    public ArteMuroRepository(ClienteDAO clienteDAO, OrdenDecoracionDAO ordenDecoracionDAO) {
        this.clienteDAO = clienteDAO;
        this.ordenDecoracionDAO = ordenDecoracionDAO;
        this.ordenesObservable = FXCollections.observableArrayList();
        this.clientesObservable = FXCollections.observableArrayList();
    }

    public ObservableList<OrdenDecoracion> getOrdenesObservable() {
        return ordenesObservable;
    }

    public ObservableList<Cliente> getClientesObservable() {
        return clientesObservable;
    }

    /**
     * Recupera clientes y solicitudes desde la base de datos y actualiza las colecciones observables.
     *
     * @throws PersistenciaException si falla la comunicación con la base de datos
     */
    public void cargarDatos() throws PersistenciaException {
        List<Cliente> clientes = clienteDAO.listarTodos();
        List<OrdenDecoracion> ordenes = ordenDecoracionDAO.listarTodas();
        clientesObservable.setAll(clientes);
        ordenesObservable.setAll(ordenes);
    }

    /**
     * Registra un nuevo cliente tras validar sus datos y unicidad de código.
     *
     * @param cliente cliente a registrar
     * @return cliente persistido con su ID
     */
    public Cliente registrarCliente(Cliente cliente)
            throws ValidacionNegocioException, PersistenciaException {
        if (cliente == null) {
            throw new ValidacionNegocioException("Debe ingresar los datos del cliente.");
        }
        cliente.validar();
        if (clienteDAO.existeCodigo(cliente.getCodigo())) {
            throw new CodigoDuplicadoException("Ya existe un cliente con el código " + cliente.getCodigo() + ".");
        }
        Cliente guardado = clienteDAO.insertar(cliente);
        clientesObservable.add(guardado);
        return guardado;
    }

    /**
     * Registra una nueva solicitud para un cliente existente o recién creado.
     *
     * @param orden nueva solicitud de decoración
     * @return solicitud persistida
     */
    public OrdenDecoracion registrarOrden(OrdenDecoracion orden)
            throws ValidacionNegocioException, PersistenciaException {
        if (orden == null) {
            throw new ValidacionNegocioException("La solicitud no puede ser nula.");
        }
        // Toda solicitud nueva inicia en estado Pendiente
        orden.setEstado(EstadoOrden.PENDIENTE);
        orden.validar();

        if (ordenDecoracionDAO.existeCodigo(orden.getCodigo())) {
            throw new CodigoDuplicadoException("Ya existe una solicitud con el código " + orden.getCodigo() + ".");
        }

        Cliente cliente = orden.getCliente();
        boolean clienteNuevo = (cliente.getId() == null);
        if (clienteNuevo) {
            // Valida unicidad del nuevo cliente antes de persistir para evitar registros parciales
            if (clienteDAO.existeCodigo(cliente.getCodigo())) {
                throw new CodigoDuplicadoException("Ya existe un cliente con el código " + cliente.getCodigo() + ".");
            }
            cliente = clienteDAO.insertar(cliente);
            orden.setCliente(cliente);
        } else {
            validarLimiteCliente(cliente);
        }

        OrdenDecoracion guardada = ordenDecoracionDAO.insertar(orden);
        if (clienteNuevo) {
            clientesObservable.add(cliente);
        }
        ordenesObservable.add(guardada);
        return guardada;
    }

    /**
     * Actualiza una solicitud existente manteniendo su código inmutable y validando el límite por cliente ante reasignación.
     *
     * @param ordenEditada solicitud modificada
     * @param clienteAnteriorId identificador del cliente previo a la edición
     */
    public void actualizarOrden(OrdenDecoracion ordenEditada, Integer clienteAnteriorId)
            throws ValidacionNegocioException, PersistenciaException {
        if (ordenEditada == null || ordenEditada.getId() == null) {
            throw new ValidacionNegocioException("Debe seleccionar una solicitud válida para actualizar.");
        }
        ordenEditada.validar();

        Cliente clienteDestino = ordenEditada.getCliente();
        boolean clienteNuevo = (clienteDestino.getId() == null);
        if (clienteNuevo) {
            if (clienteDAO.existeCodigo(clienteDestino.getCodigo())) {
                throw new CodigoDuplicadoException("Ya existe un cliente con el código " + clienteDestino.getCodigo() + ".");
            }
            clienteDestino = clienteDAO.insertar(clienteDestino);
            ordenEditada.setCliente(clienteDestino);
        } else if (clienteAnteriorId == null || !clienteDestino.getId().equals(clienteAnteriorId)) {
            validarLimiteCliente(clienteDestino);
        }

        ordenDecoracionDAO.actualizar(ordenEditada);
        if (clienteNuevo) {
            clientesObservable.add(clienteDestino);
        }
        reemplazarEnColeccion(ordenEditada);
    }

    /**
     * Elimina una solicitud existente previa confirmación en la interfaz.
     *
     * @param orden solicitud a eliminar
     */
    public void eliminarOrden(OrdenDecoracion orden)
            throws ValidacionNegocioException, PersistenciaException {
        if (orden == null || orden.getId() == null) {
            throw new ValidacionNegocioException("Debe seleccionar una solicitud válida para eliminar.");
        }
        ordenDecoracionDAO.eliminar(orden.getId());
        ordenesObservable.remove(orden);
    }

    private void reemplazarEnColeccion(OrdenDecoracion ordenEditada) {
        for (int i = 0; i < ordenesObservable.size(); i++) {
            if (ordenesObservable.get(i).getId().equals(ordenEditada.getId())) {
                ordenesObservable.set(i, ordenEditada);
                return;
            }
        }
        ordenesObservable.add(ordenEditada);
    }

    /**
     * Evalúa si una solicitud coincide con el criterio de búsqueda por código o nombre de cliente.
     */
    public boolean coincideCriterio(OrdenDecoracion orden, String criterio) {
        if (criterio == null || criterio.trim().isEmpty()) {
            return true;
        }
        String filtro = criterio.trim().toLowerCase(Locale.ROOT);
        String codigo = orden.getCodigo().toLowerCase(Locale.ROOT);
        String nombreCliente = orden.getCliente().getNombre().toLowerCase(Locale.ROOT);
        return codigo.contains(filtro) || nombreCliente.contains(filtro);
    }

    /**
     * Verifica que el cliente no supere el máximo de 5 solicitudes considerando todos los estados.
     */
    private void validarLimiteCliente(Cliente cliente)
            throws LimiteSolicitudesException, PersistenciaException {
        int actuales = ordenDecoracionDAO.contarPorClienteId(cliente.getId());
        if (actuales >= MAX_SOLICITUDES_POR_CLIENTE) {
            throw new LimiteSolicitudesException(
                    "El cliente " + cliente.getNombre() + " (" + cliente.getCodigo()
                            + ") ya alcanzó el máximo de " + MAX_SOLICITUDES_POR_CLIENTE
                            + " solicitudes registradas.");
        }
    }

    /**
     * Calcula la suma total de valores de todas las solicitudes registradas.
     *
     * @return suma total en CLP
     */
    public int calcularValorTotal() {
        int total = 0;
        for (OrdenDecoracion orden : ordenesObservable) {
            total += orden.calcularValor();
        }
        return total;
    }

    /**
     * Retorna la cantidad total de solicitudes registradas.
     *
     * @return total de solicitudes
     */
    public int contarTotalSolicitudes() {
        return ordenesObservable.size();
    }

    /**
     * Búsqueda por texto libre en código de solicitud o nombre de cliente.
     *
     * @param criterio texto de búsqueda
     * @return lista de coincidencias
     */
    public List<OrdenDecoracion> buscar(String criterio) {
        if (criterio == null || criterio.trim().isEmpty()) {
            return new ArrayList<>(ordenesObservable);
        }
        String filtro = criterio.trim().toLowerCase(Locale.ROOT);
        List<OrdenDecoracion> resultado = new ArrayList<>();
        for (OrdenDecoracion orden : ordenesObservable) {
            String codigo = orden.getCodigo().toLowerCase(Locale.ROOT);
            String nombreCliente = orden.getCliente().getNombre().toLowerCase(Locale.ROOT);
            if (codigo.contains(filtro) || nombreCliente.contains(filtro)) {
                resultado.add(orden);
            }
        }
        return resultado;
    }

    /**
     * Sobrecarga de búsqueda por entidad Cliente relacionada.
     *
     * @param cliente cliente a filtrar
     * @return solicitudes asociadas al cliente
     */
    public List<OrdenDecoracion> buscar(Cliente cliente) {
        if (cliente == null) {
            return new ArrayList<>(ordenesObservable);
        }
        List<OrdenDecoracion> resultado = new ArrayList<>();
        for (OrdenDecoracion orden : ordenesObservable) {
            if (cliente.equals(orden.getCliente())) {
                resultado.add(orden);
            }
        }
        return resultado;
    }

    /**
     * Sobrecarga de búsqueda por estado de la orden.
     *
     * @param estado estado a filtrar
     * @return solicitudes en dicho estado
     */
    public List<OrdenDecoracion> buscar(EstadoOrden estado) {
        if (estado == null) {
            return new ArrayList<>(ordenesObservable);
        }
        List<OrdenDecoracion> resultado = new ArrayList<>();
        for (OrdenDecoracion orden : ordenesObservable) {
            if (estado == orden.getEstado()) {
                resultado.add(orden);
            }
        }
        return resultado;
    }
}
