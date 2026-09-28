package pe.edu.pucp.eventia.dao.impl;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.ActaRecepcionDAO;
import pe.edu.pucp.eventia.model.acta.ActaDeRecepcion;
import pe.edu.pucp.eventia.model.evento.Evento;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActaRecepcionDAOImpl implements ActaRecepcionDAO {

    // Almacenamiento en memoria para modo fallback/offline
    private static final Map<String, ActaDeRecepcion> memoria = new HashMap<>();

    @Override
    public ActaDeRecepcion save(ActaDeRecepcion acta) {
        if (acta == null) return null;
        memoria.put(acta.getIdActa(), acta);

        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return acta;
        }

        String sql = "{call sp_insertar_acta_recepcion(?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, acta.getIdActa());
            cs.setString(2, acta.getObservaciones());
            cs.setString(3, acta.getEstadoEspacio());
            cs.setTimestamp(4, acta.getFechaHoraRegistro() != null ? Timestamp.valueOf(acta.getFechaHoraRegistro()) : Timestamp.valueOf(java.time.LocalDateTime.now()));
            cs.setString(5, acta.getEvento() != null ? acta.getEvento().getIdEvento() : null);
            cs.setObject(6, (acta.getEspacio() != null) ? acta.getEspacio().getIdEspacio() : null, Types.INTEGER);
            cs.setBoolean(7, acta.isMobiliarioCompleto());
            cs.setString(8, acta.getObservacionesEntrega());

            cs.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al ejecutar sp_insertar_acta_recepcion: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
        return acta;
    }

    @Override
    public ActaDeRecepcion update(ActaDeRecepcion acta) {
        return save(acta);
    }

    @Override
    public boolean remove(String idActa) {
        memoria.remove(idActa);
        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return true;
        }

        String sql = "UPDATE acta SET activo = 0 WHERE id_acta = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idActa);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al desactivar acta de recepción: " + e.getMessage());
            return false;
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }

    @Override
    public ActaDeRecepcion load(String idActa) {
        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return memoria.get(idActa);
        }

        String sql = "{call sp_obtener_acta_recepcion_por_id(?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, idActa);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    ActaDeRecepcion acta = mapearResultSet(rs);
                    memoria.put(acta.getIdActa(), acta);
                    return acta;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar sp_obtener_acta_recepcion_por_id: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
        return memoria.get(idActa);
    }

    @Override
    public List<ActaDeRecepcion> listAll() {
        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return new ArrayList<>(memoria.values());
        }

        List<ActaDeRecepcion> lista = new ArrayList<>();
        String sql = "SELECT a.idActa, a.observaciones, a.estadoEspacio, a.fechaHoraRegistro, a.idEvento, ar.mobiliarioCompleto, ar.observacionesEntrega FROM ACTA a INNER JOIN ACTA_RECEPCION ar ON a.idActa = ar.idActa ORDER BY a.fechaHoraRegistro DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ActaDeRecepcion acta = mapearResultSet(rs);
                lista.add(acta);
                memoria.put(acta.getIdActa(), acta);
            }
            return lista;
        } catch (SQLException e) {
            System.err.println("Error al listar actas de recepción: " + e.getMessage());
            return new ArrayList<>(memoria.values());
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }

    @Override
    public ActaDeRecepcion obtenerActaRecepcionPorEvento(String idEvento) {
        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            for (ActaDeRecepcion a : memoria.values()) {
                if (a.getEvento() != null && idEvento.equals(a.getEvento().getIdEvento())) {
                    return a;
                }
            }
            return null;
        }

        String sql = "{call sp_obtener_acta_recepcion_por_evento(?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, idEvento);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    ActaDeRecepcion acta = mapearResultSet(rs);
                    memoria.put(acta.getIdActa(), acta);
                    return acta;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar sp_obtener_acta_recepcion_por_evento: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }

        for (ActaDeRecepcion a : memoria.values()) {
            if (a.getEvento() != null && idEvento.equals(a.getEvento().getIdEvento())) {
                return a;
            }
        }
        return null;
    }

    @Override
    public ActaDeRecepcion obtenerPorEvento(String idEvento) {
        return obtenerActaRecepcionPorEvento(idEvento);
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
            Evento evt = new Evento(idEvento, "Evento " + idEvento, "", null, null, null, null, null, 0, new ArrayList<>(), null, null);
            acta.setEvento(evt);
        }
        acta.setMobiliarioCompleto(rs.getBoolean("mobiliarioCompleto"));
        acta.setObservacionesEntrega(rs.getString("observacionesEntrega"));
        return acta;
    }
}
