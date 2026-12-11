package cl.duoc.dao;

import cl.duoc.model.*;

import java.sql.ResultSet;
import java.sql.SQLException;

final class EquipoMapper {

    private EquipoMapper() {
    }

    static Equipo mapear(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        int diasArriendo = rs.getInt("dias_arriendo");
        double valorBaseDiario = rs.getDouble("valor_base_diario");
        EstadoEquipo estado = EstadoEquipo.valueOf(rs.getString("estado"));
        boolean garantiaActiva = rs.getBoolean("garantia_activa");

        Cliente cliente = null;
        int idCliente = rs.getInt("id_cliente");
        if (!rs.wasNull()) {
            cliente = ClienteMapper.mapear(rs);
        }

        if ("AUDIOVISUAL".equals(tipo)) {
            return new EquipoAudiovisual(
                    id,
                    codigo,
                    diasArriendo,
                    valorBaseDiario,
                    estado,
                    garantiaActiva,
                    cliente,
                    rs.getString("resolucion"),
                    rs.getBoolean("incluye_tripode")
            );
        } else if ("COMPUTO".equals(tipo)) {
            return new EquipoComputo(
                    id,
                    codigo,
                    diasArriendo,
                    valorBaseDiario,
                    estado,
                    garantiaActiva,
                    cliente,
                    rs.getInt("memoria_ram_gb"),
                    rs.getBoolean("tarjeta_dedicada")
            );
        } else {
            throw new SQLException("Tipo de equipo desconocido en la base de datos: " + tipo);
        }
    }
}