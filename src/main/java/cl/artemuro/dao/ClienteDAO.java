package cl.artemuro.dao;

import cl.artemuro.model.Cliente;
import cl.artemuro.model.exception.PersistenciaException;

import java.util.List;
import java.util.Optional;

/**
 * Contrato DAO para operaciones de persistencia sobre la entidad Cliente.
 */
public interface ClienteDAO {

    List<Cliente> listarTodos() throws PersistenciaException;

    Optional<Cliente> buscarPorId(int id) throws PersistenciaException;

    Optional<Cliente> buscarPorCodigo(String codigo) throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    Cliente insertar(Cliente cliente) throws PersistenciaException;
}
