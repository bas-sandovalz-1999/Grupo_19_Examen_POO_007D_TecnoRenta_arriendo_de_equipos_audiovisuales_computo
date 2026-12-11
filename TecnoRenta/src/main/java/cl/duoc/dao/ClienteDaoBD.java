package cl.duoc.dao;

import cl.duoc.database.DatabaseConnection;
import cl.duoc.model.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDaoBD implements ClienteDao {

    private static final String COLUMNAS = "id_cliente, rut, nombre_completo, telefono";

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        String sql = "SELECT " + COLUMNAS + " FROM cliente ORDER BY nombre_completo";
        List<Cliente> clientes = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(ClienteMapper.mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener el listado de clientes.", e);
        }
        return clientes;
    }

    @Override
    public Optional<Cliente> buscarPorId(int idCliente) throws PersistenciaException {
        String sql = "SELECT " + COLUMNAS + " FROM cliente WHERE id_cliente = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(ClienteMapper.mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el cliente por ID.", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT a buscar no puede estar vacío.");
        }
        String sql = "SELECT " + COLUMNAS + " FROM cliente WHERE rut = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(ClienteMapper.mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el cliente por RUT.", e);
        }
        return Optional.empty();
    }

    @Override
    public boolean insertar(Cliente cliente) throws PersistenciaException {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        cliente.setIdCliente(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".", e);
            }
            throw new PersistenciaException("Error al registrar el cliente en la base de datos.", e);
        }
    }

    @Override
    public boolean actualizar(Cliente cliente) throws PersistenciaException {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        String sql = "UPDATE cliente SET rut = ?, nombre_completo = ?, telefono = ? WHERE id_cliente = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setInt(4, cliente.getIdCliente());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe otro cliente registrado con el RUT " + cliente.getRut() + ".", e);
            }
            throw new PersistenciaException("Error al actualizar los datos del cliente.", e);
        }
    }

    @Override
    public boolean eliminar(int idCliente) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE id_cliente = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new PersistenciaException("No se puede eliminar el cliente porque tiene equipos asociados.", e);
            }
            throw new PersistenciaException("Error al eliminar el cliente.", e);
        }
    }
}
