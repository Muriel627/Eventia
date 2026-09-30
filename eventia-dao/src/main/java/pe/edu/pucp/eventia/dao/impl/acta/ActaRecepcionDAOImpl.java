package pe.edu.pucp.eventia.dao.impl.acta;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.acta.ActaRecepcionDAO;
import pe.edu.pucp.eventia.model.acta.ActaDeRecepcion;
import pe.edu.pucp.eventia.model.evento.Evento;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ActaRecepcionDAOImpl implements ActaRecepcionDAO {

    // ------------------------------------------------------------------
    // Escrituras: version normal (abre su conexion) -> delega en la transaccional
    // ------------------------------------------------------------------
    @Override
    public ActaDeRecepcion save(ActaDeRecepcion acta) {
        try (Connection conn = conectar()) {
            return save(acta, conn);
        } catch (SQLException e) {
            System.err.println("Error al insertar acta de recepcion: " + e.getMessage());
            return null;
        }
    }

    /** El SP hace INSERT ... ON DUPLICATE KEY UPDATE, asi que sirve para modificar. */
    @Override
    public ActaDeRecepcion update(ActaDeRecepcion acta) {
        return save(acta);
    }

    @Override
    public boolean remove(String idActa) {
        try (Connection conn = conectar()) {
            return remove(idActa, conn);
        } catch (SQLException e) {
            System.err.println("Error al eliminar acta de recepcion: " + e.getMessage());
            return false;
        }
    }

    // ------------------------------------------------------------------
    // Escrituras transaccionales (no cierran la conexion, lanzan SQLException)
    // ------------------------------------------------------------------
    @Override
    public ActaDeRecepcion save(ActaDeRecepcion acta, Connection conn) throws SQLException {
        // Orden de parametros = sp_insertar_acta_recepcion (7 parametros)
        String sql = "{call sp_insertar_acta_recepcion(?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, acta.getIdActa());
            cs.setString(2, acta.getEvento() != null ? acta.getEvento().getIdEvento() : null);
            cs.setString(3, acta.getEstadoEspacio());
            cs.setString(4, acta.getObservaciones());
            cs.setTimestamp(5, Timestamp.valueOf(acta.getFechaHoraRegistro() != null
                    ? acta.getFechaHoraRegistro() : LocalDateTime.now()));
            cs.setBoolean(6, acta.isMobiliarioCompleto());
            cs.setString(7, acta.getObservacionesEntrega());
            cs.executeUpdate();
        }
        return acta;
    }

    @Override
    public boolean remove(String idActa, Connection conn) throws SQLException {
        try (CallableStatement cs = conn.prepareCall("{call sp_eliminar_acta_recepcion(?)}")) {
            cs.setString(1, idActa);
            return cs.executeUpdate() > 0;
        }
    }

    // ------------------------------------------------------------------
    // Lecturas
    // ------------------------------------------------------------------
    @Override
    public ActaDeRecepcion load(String idActa) {
        return obtenerUna("{call sp_obtener_acta_recepcion_por_id(?)}", idActa);
    }

    @Override
    public ActaDeRecepcion obtenerActaRecepcionPorEvento(String idEvento) {
        return obtenerUna("{call sp_obtener_acta_recepcion_por_evento(?)}", idEvento);
    }

    @Override
    public ActaDeRecepcion obtenerPorEvento(String idEvento) {
        return obtenerActaRecepcionPorEvento(idEvento);
    }

    @Override
    public List<ActaDeRecepcion> listAll() {
        List<ActaDeRecepcion> lista = new ArrayList<>();
        String sql = "SELECT a.idActa, a.observaciones, a.estadoEspacio, a.fechaHoraRegistro, a.idEvento, "
                + "ar.mobiliarioCompleto, ar.observacionesEntrega "
                + "FROM ACTA a INNER JOIN ACTA_RECEPCION ar ON a.idActa = ar.idActa "
                + "ORDER BY a.fechaHoraRegistro DESC";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar actas de recepcion: " + e.getMessage());
        }
        return lista;
    }

    // ------------------------------------------------------------------
    // Apoyo
    // ------------------------------------------------------------------
    private ActaDeRecepcion obtenerUna(String sql, String parametro) {
        try (Connection conn = conectar();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, parametro);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar acta de recepcion: " + e.getMessage());
        }
        return null;
    }

    private ActaDeRecepcion mapearResultSet(ResultSet rs) throws SQLException {
        ActaDeRecepcion acta = new ActaDeRecepcion();
        acta.setIdActa(rs.getString("idActa"));
        acta.setObservaciones(rs.getString("observaciones"));
        acta.setEstadoEspacio(rs.getString("estadoEspacio"));
        Timestamp ts = rs.getTimestamp("fechaHoraRegistro");
        if (ts != null) {
            acta.setFechaHoraRegistro(ts.toLocalDateTime());
        }
        String idEvento = rs.getString("idEvento");
        if (idEvento != null) {
            Evento evt = new Evento(idEvento, "Evento " + idEvento, "", null, null, null, null, null, 0,
                    new ArrayList<>(), null, null);
            acta.setEvento(evt);
        }
        acta.setMobiliarioCompleto(rs.getBoolean("mobiliarioCompleto"));
        acta.setObservacionesEntrega(rs.getString("observacionesEntrega"));
        return acta;
    }

    private static Connection conectar() throws SQLException {
        Connection con = DBManager.getInstance().getConnection();
        if (con == null) {
            throw new SQLException("No hay conexion con la base de datos.");
        }
        return con;
    }
}

