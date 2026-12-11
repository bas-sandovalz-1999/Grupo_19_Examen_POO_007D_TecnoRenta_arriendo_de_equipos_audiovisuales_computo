package cl.duoc.dao;

import cl.duoc.database.DatabaseConnection;
import cl.duoc.model.Equipo;
import cl.duoc.model.EquipoAudiovisual;
import cl.duoc.model.EquipoComputo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EquipoDaoBD implements EquipoDao {

    private static final String SQL_SELECT_BASE =
            "SELECT e.id, e.codigo, e.tipo, e.dias_arriendo, e.valor_base_diario, "
                    + "e.estado, e.garantia_activa, e.resolucion, e.incluye_tripode, "
                    + "e.memoria_ram_gb, e.tarjeta_dedicada, "
                    + "c.id_cliente, c.rut, c.nombre_completo, c.telefono "
                    + "FROM equipo e "
                    + "LEFT JOIN cliente c ON e.id_cliente = c.id_cliente";

    @Override
    public List<Equipo> listarTodos() throws PersistenciaException {
        String sql = SQL_SELECT_BASE + " ORDER BY e.codigo";
        List<Equipo> equipos = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                equipos.add(EquipoMapper.mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener el inventario de equipos.", e);
        }
        return equipos;
    }

    @Override
    public List<Equipo> buscarPorTipo(String tipo) throws PersistenciaException {
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("El tipo de equipo no puede estar vacío.");
        }
        String sql = SQL_SELECT_BASE + " WHERE e.tipo = ? ORDER BY e.codigo";
        List<Equipo> equipos = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tipo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    equipos.add(EquipoMapper.mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al filtrar equipos por tipo.", e);
        }
        return equipos;
    }

    @Override
    public Optional<Equipo> buscarPorCodigo(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del equipo no puede estar vacío.");
        }
        String sql = SQL_SELECT_BASE + " WHERE e.codigo = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(EquipoMapper.mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el equipo por código.", e);
        }
        return Optional.empty();
    }

    @Override
    public boolean insertar(Equipo equipo) throws PersistenciaException {
        if (equipo == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo.");
        }
        String sql = "INSERT INTO equipo (codigo, tipo, dias_arriendo, valor_base_diario, estado, "
                + "garantia_activa, id_cliente, resolucion, incluye_tripode, "
                + "memoria_ram_gb, tarjeta_dedicada) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, equipo.getCodigo());
            ps.setInt(3, equipo.getDiasArriendo());
            ps.setDouble(4, equipo.getValorBaseDiario());
            ps.setString(5, equipo.getEstado().name());
            ps.setBoolean(6, equipo.isGarantiaActiva());

            if (equipo.getCliente() != null) {
                ps.setInt(7, equipo.getCliente().getIdCliente());
            } else {
                ps.setNull(7, Types.INTEGER);
            }

            if (equipo instanceof EquipoAudiovisual av) {
                ps.setString(2, "AUDIOVISUAL");
                ps.setString(8, av.getResolucion());
                ps.setBoolean(9, av.isIncluyeTripode());
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.BOOLEAN);
            } else if (equipo instanceof EquipoComputo comp) {
                ps.setString(2, "COMPUTO");
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.BOOLEAN);
                ps.setInt(10, comp.getMemoriaRamGb());
                ps.setBoolean(11, comp.isTarjetaDedicada());
            }

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        equipo.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe un equipo registrado con el código " + equipo.getCodigo() + ".", e);
            }
            throw new PersistenciaException("Error al registrar el equipo en la base de datos.", e);
        }
    }

    @Override
    public boolean actualizar(Equipo equipo) throws PersistenciaException {
        if (equipo == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo.");
        }
        String sql = "UPDATE equipo SET dias_arriendo = ?, valor_base_diario = ?, estado = ?, "
                + "garantia_activa = ?, id_cliente = ?, resolucion = ?, incluye_tripode = ?, "
                + "memoria_ram_gb = ?, tarjeta_dedicada = ? "
                + "WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, equipo.getDiasArriendo());
            ps.setDouble(2, equipo.getValorBaseDiario());
            ps.setString(3, equipo.getEstado().name());
            ps.setBoolean(4, equipo.isGarantiaActiva());

            if (equipo.getCliente() != null) {
                ps.setInt(5, equipo.getCliente().getIdCliente());
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            if (equipo instanceof EquipoAudiovisual av) {
                ps.setString(6, av.getResolucion());
                ps.setBoolean(7, av.isIncluyeTripode());
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.BOOLEAN);
            } else if (equipo instanceof EquipoComputo comp) {
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.BOOLEAN);
                ps.setInt(8, comp.getMemoriaRamGb());
                ps.setBoolean(9, comp.isTarjetaDedicada());
            }

            ps.setInt(10, equipo.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el equipo en la base de datos.", e);
        }
    }

    @Override
    public boolean eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM equipo WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el equipo de la base de datos.", e);
        }
    }

}
