package pe.edu.pucp.eventia.dao.impl.evento;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.evento.AsistenciaDAO;
import pe.edu.pucp.eventia.model.evento.DatosAsistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AsistenciaDAOImpl implements AsistenciaDAO {

    @Override
    public DatosAsistencia obtener(int idInscripcion) throws SQLException {
        String sql = "SELECT i.idInscripcion, i.idAsistente, CONCAT(a.nombres, ' ', a.apellidoPaterno) AS asistente, "
                + "       i.idEvento, e.nombre AS evento, e.idOrganizador, e.fecha, e.horaInicio, e.horaFin, "
                + "       i.estadoInscripcion, i.asistioAlEvento "
                + "  FROM INSCRIPCION i "
                + "  JOIN EVENTO e ON e.idEvento = i.idEvento "
                + "  JOIN ASISTENTE a ON a.idAsistente = i.idAsistente "
                + " WHERE i.idInscripcion = ?";
        try (Connection con = DBManager.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idInscripcion);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new DatosAsistencia(
                        rs.getInt("idInscripcion"),
                        rs.getInt("idAsistente"),
                        rs.getString("asistente"),
                        rs.getString("idEvento"),
                        rs.getString("evento"),
                        rs.getInt("idOrganizador"),
                        rs.getDate("fecha").toLocalDate(),
                        rs.getTime("horaInicio").toLocalTime(),
                        rs.getTime("horaFin").toLocalTime(),
                        rs.getString("estadoInscripcion"),
                        rs.getBoolean("asistioAlEvento"));
            }
        }
    }

    @Override
    public boolean marcar(int idInscripcion) throws SQLException {
        String sql = "UPDATE INSCRIPCION SET asistioAlEvento = TRUE "
                + "WHERE idInscripcion = ? AND estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA', 'REPROGRAMADA')";
        try (Connection con = DBManager.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idInscripcion);
            return ps.executeUpdate() > 0;
        }
    }
}
