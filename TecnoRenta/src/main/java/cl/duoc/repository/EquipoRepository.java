package cl.duoc.repository;

import cl.duoc.dao.ClienteDao;
import cl.duoc.dao.ClienteDaoBD;
import cl.duoc.dao.EquipoDao;
import cl.duoc.dao.EquipoDaoBD;
import cl.duoc.dao.PersistenciaException;
import cl.duoc.model.Cliente;
import cl.duoc.model.Equipo;
import cl.duoc.model.EquipoAudiovisual;
import cl.duoc.model.EquipoComputo;
import cl.duoc.model.EstadoEquipo;

import java.util.List;

public class EquipoRepository {

    public static final int MAX_AUDIOVISUAL = 25;
    public static final int MAX_COMPUTO = 40;
    public static final int MAX_EQUIPOS_POR_CLIENTE = 3;
    public static final int MIN_ITEMS_DESCUENTO_R4 = 3;

    private final EquipoDao equipoDao;
    private final ClienteDao clienteDao;

    public EquipoRepository() {
        this(new EquipoDaoBD(), new ClienteDaoBD());
    }

    public EquipoRepository(EquipoDao equipoDao, ClienteDao clienteDao) {
        if (equipoDao == null || clienteDao == null) {
            throw new IllegalArgumentException("Los DAOs no pueden ser nulos.");
        }
        this.equipoDao = equipoDao;
        this.clienteDao = clienteDao;
    }

    public List<Equipo> listarEquipos() throws PersistenciaException {
        return equipoDao.listarTodos();
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDao.listarTodos();
    }

    public long contarPorTipo(List<Equipo> equipos, Class<? extends Equipo> claseTipo) {
        return equipos.stream().filter(claseTipo::isInstance).count();
    }

    public boolean aplicaDescuentoR4(List<Equipo> equipos, Cliente cliente) {
        if (cliente == null) {
            return false;
        }
        long asociados = equipos.stream()
                .filter(e -> e.getEstado() == EstadoEquipo.ARRENDADO)
                .filter(e -> e.getCliente() != null && e.getCliente().getIdCliente() == cliente.getIdCliente())
                .count();
        return asociados >= MIN_ITEMS_DESCUENTO_R4;
    }

    public boolean aplicaDescuentoR4Proyectado(List<Equipo> equiposActuales,
                                               Cliente clienteSeleccionado,
                                               EstadoEquipo estadoSeleccionado,
                                               Equipo enEdicion) {
        if (clienteSeleccionado == null || estadoSeleccionado != EstadoEquipo.ARRENDADO) {
            return false;
        }
        long otrosArrendados = equiposActuales.stream()
                .filter(e -> enEdicion == null || e.getId() != enEdicion.getId())
                .filter(e -> e.getEstado() == EstadoEquipo.ARRENDADO)
                .filter(e -> e.getCliente() != null
                        && e.getCliente().getIdCliente() == clienteSeleccionado.getIdCliente())
                .count();
        return (otrosArrendados + 1) >= MIN_ITEMS_DESCUENTO_R4;
    }

    public void validarReglasGuardado(Equipo equipo, Equipo enEdicion) throws PersistenciaException {
        if (equipo == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo.");
        }
        if (equipo.getEstado() == EstadoEquipo.ARRENDADO && equipo.getCliente() == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente cuando el estado del equipo es Arrendado.");
        }
        if (equipo.getEstado() != EstadoEquipo.ARRENDADO) {
            equipo.setCliente(null);
        }

        List<Equipo> actuales = equipoDao.listarTodos();

        if (enEdicion == null) {
            if (equipoDao.buscarPorCodigo(equipo.getCodigo()).isPresent()) {
                throw new IllegalArgumentException("Ya existe un equipo con el código " + equipo.getCodigo() + ".");
            }
            if (equipo instanceof EquipoAudiovisual) {
                long totalAv = contarPorTipo(actuales, EquipoAudiovisual.class);
                if (totalAv >= MAX_AUDIOVISUAL) {
                    throw new IllegalArgumentException("Se alcanzó la capacidad máxima de " + MAX_AUDIOVISUAL + " equipos audiovisuales.");
                }
            } else if (equipo instanceof EquipoComputo) {
                long totalComp = contarPorTipo(actuales, EquipoComputo.class);
                if (totalComp >= MAX_COMPUTO) {
                    throw new IllegalArgumentException("Se alcanzó la capacidad máxima de " + MAX_COMPUTO + " equipos de cómputo.");
                }
            }
        }

        if (equipo.getEstado() == EstadoEquipo.ARRENDADO && equipo.getCliente() != null) {
            int idCliente = equipo.getCliente().getIdCliente();
            long arrendadosActuales = actuales.stream()
                    .filter(e -> enEdicion == null || e.getId() != enEdicion.getId())
                    .filter(e -> e.getEstado() == EstadoEquipo.ARRENDADO)
                    .filter(e -> e.getCliente() != null && e.getCliente().getIdCliente() == idCliente)
                    .count();
            if (arrendadosActuales >= MAX_EQUIPOS_POR_CLIENTE) {
                throw new IllegalArgumentException("El cliente ya alcanzó el máximo de " + MAX_EQUIPOS_POR_CLIENTE + " equipos arrendados simultáneamente.");
            }
        }
    }

    public void guardar(Equipo equipo, Equipo enEdicion) throws PersistenciaException {
        validarReglasGuardado(equipo, enEdicion);
        if (enEdicion == null) {
            equipoDao.insertar(equipo);
        } else {
            equipo.setId(enEdicion.getId());
            equipoDao.actualizar(equipo);
        }
    }

    public void eliminar(int id) throws PersistenciaException {
        equipoDao.eliminar(id);
    }
}