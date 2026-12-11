package cl.duoc.dao;

import cl.duoc.model.Equipo;

import java.util.List;
import java.util.Optional;

public interface EquipoDao {

    List<Equipo> listarTodos() throws PersistenciaException;
    List<Equipo> buscarPorTipo(String tipo) throws PersistenciaException;
    Optional<Equipo> buscarPorCodigo(String codigo) throws PersistenciaException;
    boolean insertar(Equipo equipo) throws PersistenciaException;
    boolean actualizar(Equipo equipo) throws PersistenciaException;
    boolean eliminar(int id) throws PersistenciaException;

}
