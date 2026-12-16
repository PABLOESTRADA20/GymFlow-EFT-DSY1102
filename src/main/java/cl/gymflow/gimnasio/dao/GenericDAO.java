package cl.gymflow.gimnasio.dao;

import cl.gymflow.gimnasio.exception.PersistenciaException;

import java.util.List;
import java.util.Optional;

/**
 * Contrato genérico de acceso a datos (patrón DAO).
 */
public interface GenericDAO<T> {

    List<T> listar() throws PersistenciaException;

    Optional<T> buscarPorId(int id) throws PersistenciaException;

    T insertar(T entidad) throws PersistenciaException;

    boolean actualizar(T entidad) throws PersistenciaException;

    boolean eliminar(int id) throws PersistenciaException;
}
