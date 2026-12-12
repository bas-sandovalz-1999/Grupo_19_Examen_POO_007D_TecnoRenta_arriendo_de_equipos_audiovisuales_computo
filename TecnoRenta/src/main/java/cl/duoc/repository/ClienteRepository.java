package cl.duoc.repository;

import cl.duoc.dao.ClienteDao;
import cl.duoc.dao.ClienteDaoBD;
import cl.duoc.dao.EquipoDao;
import cl.duoc.dao.EquipoDaoBD;
import cl.duoc.dao.PersistenciaException;
import cl.duoc.model.Cliente;
import cl.duoc.model.Equipo;
import cl.duoc.model.EstadoEquipo;

import java.util.List;
import java.util.Optional;

public class ClienteRepository {
    public static final int MAX_EQUIPOS_POR_CLIENTE = 3;
    public static final int MIN_ITEMS_DESCUENTO = 3;

    private final ClienteDao clienteDao;
    private final EquipoDao equipoDao;

    public ClienteRepository() {
        this(new ClienteDaoBD(), new EquipoDaoBD());
    }

    public ClienteRepository(ClienteDao clienteDao, EquipoDao equipoDao) {
        this.clienteDao = clienteDao;
        this.equipoDao = equipoDao;
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDao.listarTodos();
    }

    public List<Equipo> listarEquipos() throws PersistenciaException {
        return equipoDao.listarTodos();
    }

    public List<Equipo> equiposDeCliente(List<Equipo> equipos, int idCliente) {
        return equipos.stream()
                .filter(e -> e.getCliente() != null && e.getCliente().getIdCliente() == idCliente)
                .toList();
    }

    public long contarArrendadosDeCliente(List<Equipo> equipos, int idCliente) {
        return equipos.stream()
                .filter(e -> e.getEstado() == EstadoEquipo.ARRENDADO)
                .filter(e -> e.getCliente() != null && e.getCliente().getIdCliente() == idCliente)
                .count();
    }

    public boolean aplicaDescuento(List<Equipo> equipos, int idCliente) {
        return contarArrendadosDeCliente(equipos, idCliente) >= MIN_ITEMS_DESCUENTO;
    }

    public void validarGuardado(Cliente cliente, Cliente enEdicion) throws PersistenciaException {
        Optional<Cliente> existentePorRut = clienteDao.buscarPorRut(cliente.getRut());
        if (existentePorRut.isPresent()) {
            int idEncontrado = existentePorRut.get().getIdCliente();
            if (enEdicion == null || idEncontrado != enEdicion.getIdCliente()) {
                throw new IllegalArgumentException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
            }
        }
    }

    public void guardar(Cliente cliente, Cliente enEdicion) throws PersistenciaException {
        validarGuardado(cliente, enEdicion);
        if (enEdicion == null) {
            clienteDao.insertar(cliente);
        } else {
            cliente.setIdCliente(enEdicion.getIdCliente());
            clienteDao.actualizar(cliente);
        }
    }

    public void eliminar(int idCliente) throws PersistenciaException {
        List<Equipo> asociados = equiposDeCliente(equipoDao.listarTodos(), idCliente);
        if (!asociados.isEmpty()) {
            throw new IllegalArgumentException("No se puede eliminar el cliente porque tiene equipos asociados.");
        }
        clienteDao.eliminar(idCliente);
    }
}