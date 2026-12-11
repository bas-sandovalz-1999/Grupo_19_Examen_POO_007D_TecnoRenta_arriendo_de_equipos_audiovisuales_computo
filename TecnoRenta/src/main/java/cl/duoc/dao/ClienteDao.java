package cl.duoc.dao;

import cl.duoc.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteDao {

    List<Cliente> listarTodos() throws PersistenciaException;
    Optional<Cliente> buscarPorId(int idCliente) throws PersistenciaException;
    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException;
    boolean insertar(Cliente cliente) throws PersistenciaException;
    boolean actualizar(Cliente cliente) throws PersistenciaException;
    boolean eliminar(int idCliente) throws PersistenciaException;

}
