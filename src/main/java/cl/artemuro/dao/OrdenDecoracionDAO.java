package cl.artemuro.dao;

import cl.artemuro.model.OrdenDecoracion;
import cl.artemuro.model.exception.PersistenciaException;

import java.util.List;
import java.util.Optional;

/**
 * Contrato DAO para operaciones CRUD sobre solicitudes de decoración mural.
 */
public interface OrdenDecoracionDAO {

    List<OrdenDecoracion> listarTodas() throws PersistenciaException;

    Optional<OrdenDecoracion> buscarPorCodigo(String codigo) throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    int contarPorClienteId(int clienteId) throws PersistenciaException;

    OrdenDecoracion insertar(OrdenDecoracion orden) throws PersistenciaException;

    void actualizar(OrdenDecoracion orden) throws PersistenciaException;

    void eliminar(int ordenId) throws PersistenciaException;
}
