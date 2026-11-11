package pe.edu.pucp.eventia.dao.impl.espacio;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.espacio.BloqueoMantenimientoDAO;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.espacio.BloqueoMantenimiento;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class BloqueoMantenimientoDAOImpl implements BloqueoMantenimientoDAO {

    private BloqueoMantenimiento mapear(ResultSet rs) throws SQLException {
        BloqueoMantenimiento b = new BloqueoMantenimiento();
        b.setIdBloqueo(rs.getInt("idBloqueo"));
        b.setMotivo(rs.getString("motivo"));
        b.setFechaHoraInicio(rs.getTimestamp("fechaHoraInicio").toLocalDateTime());
        b.setFechaHoraFin(rs.getTimestamp("fechaHoraFin").toLocalDateTime());
        b.setEstado(TipoEstado.valueOf(rs.getString("estado")));
        return b;
    }

    /** El procedimiento necesita el espacio: usar saveEnEspacio. */
    @Override
    public BloqueoMantenimiento save(BloqueoMantenimiento bloqueo) {
        throw new UnsupportedOperationException("Use saveEnEspacio(idEspacio, bloqueo)");
    }

    @Override
    public BloqueoMantenimiento saveEnEspacio(int idEspacio, BloqueoMantenimiento bloqueo) {
        String sql = "{CALL sp_insertar_bloqueo_mantenimiento(?, ?, ?, ?, ?, ?)}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, java.sql.Types.INTEGER);
            cs.setInt(2, idEspacio);
            cs.setString(3, bloqueo.getMotivo());
            cs.setTimestamp(4, Timestamp.valueOf(bloqueo.getFechaHoraInicio()));
            cs.setTimestamp(5, Timestamp.valueOf(bloqueo.getFechaHoraFin()));
            cs.setString(6, bloqueo.getEstado() != null ? bloqueo.getEstado().name() : "ACTIVO");
            cs.executeUpdate();

            bloqueo.setIdBloqueo(cs.getInt(1));
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return bloqueo;
    }

    @Override
    public BloqueoMantenimiento update(BloqueoMantenimiento bloqueo) {
        String sql = "{CALL sp_modificar_bloqueo_mantenimiento(?, ?, ?, ?)}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, bloqueo.getIdBloqueo());
            cs.setString(2, bloqueo.getMotivo());
            cs.setTimestamp(3, Timestamp.valueOf(bloqueo.getFechaHoraInicio()));
            cs.setTimestamp(4, Timestamp.valueOf(bloqueo.getFechaHoraFin()));
            cs.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return load(bloqueo.getIdBloqueo());
    }

    /** Baja logica: remove equivale a cancelar el bloqueo. */
    @Override
    public boolean remove(Integer id) {
        cancelar(id);
        return true;
    }

    @Override
    public void cancelar(int idBloqueo) {
        String sql = "{CALL sp_cancelar_bloqueo_mantenimiento(?)}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, idBloqueo);
            cs.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
    }

    @Override
    public BloqueoMantenimiento load(Integer id) {
        BloqueoMantenimiento bloqueo = null;
        String sql = "{CALL sp_obtener_bloqueo_por_id(?)}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    bloqueo = mapear(rs);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return bloqueo;
    }

    /** Los bloqueos siempre se consultan por espacio: usar listarPorEspacio. */
    @Override
    public List<BloqueoMantenimiento> listAll() {
        throw new UnsupportedOperationException("Use listarPorEspacio(idEspacio)");
    }

    @Override
    public List<BloqueoMantenimiento> listarPorEspacio(int idEspacio) {
        List<BloqueoMantenimiento> lista = new ArrayList<>();
        String sql = "{CALL sp_listar_bloqueos_por_espacio(?)}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, idEspacio);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return lista;
    }
}