package cl.duoc.dao;

import cl.duoc.model.Cliente;

import java.sql.ResultSet;
import java.sql.SQLException;

final class ClienteMapper {

    private ClienteMapper() {
    }

    static Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
    }
}