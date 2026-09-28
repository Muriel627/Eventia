package pe.edu.pucp.eventia.dao.impl;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.ActaSalidaDAO;
import pe.edu.pucp.eventia.model.acta.ActaDeRecepcion;
import pe.edu.pucp.eventia.model.acta.ActaDeSalida;
import pe.edu.pucp.eventia.model.evento.Evento;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActaSalidaDAOImpl implements ActaSalidaDAO {

    // Almacenamiento en memoria para modo fallback/offline
    private static final Map<String, ActaDeSalida> memoria = new HashMap<>();

    @Override
    public ActaDeSalida save(ActaDeSalida acta) {
        if (acta == null)
            return null;
        memoria.put(acta.getIdActa(), acta);

        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return acta;
        }

        String sql = "{call sp_insertar_acta_salida(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, acta.getIdActa());
            cs.setString(2, acta.getObservaciones());
            cs.setString(3, acta.getEstadoEspacio());
            cs.setTimestamp(4, acta.getFechaHoraRegistro() != null ? Timestamp.valueOf(acta.getFechaHoraRegistro())
                    : Timestamp.valueOf(java.time.LocalDateTime.now()));
            cs.setString(5, acta.getEvento() != null ? acta.getEvento().getIdEvento() : null);
            cs.setObject(6, (acta.getEspacio() != null) ? acta.getEspacio().getIdEspacio() : null, Types.INTEGER);
            cs.setString(7, acta.getEstadoEquipamientoFinal());
            cs.setBoolean(8, acta.isHuboDanios());
            cs.setString(9, acta.getDetalleDanios());
            cs.setString(10, acta.getActaRecepcion() != null ? acta.getActaRecepcion().getIdActa() : null);
            cs.setInt(11, acta.getPuntaje());
            cs.setBoolean(12, acta.isVistado());

            cs.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al ejecutar sp_insertar_acta_salida: " + e.getMessage());
        } finally {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
        return acta;
    }

    @Override
    public ActaDeSalida update(ActaDeSalida acta) {
        if (acta == null)
            return null;
        memoria.put(acta.getIdActa(), acta);

        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return acta;
        }

        String sql = "{call sp_actualizar_acta_salida(?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, acta.getIdActa());
            cs.setString(2, acta.getObservaciones());
            cs.setString(3, acta.getEstadoEspacio());
            cs.setString(4, acta.getEstadoEquipamientoFinal());
            cs.setBoolean(5, acta.isHuboDanios());
            cs.setString(6, acta.getDetalleDanios());
            cs.setInt(7, acta.getPuntaje());
            cs.setBoolean(8, acta.isVistado());

            cs.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al ejecutar sp_actualizar_acta_salida: " + e.getMessage());
        } finally {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
        return acta;
    }

    @Override
    public boolean remove(String idActa) {
        memoria.remove(idActa);
        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return true;
        }

        String sql = "{call sp_eliminar_acta_salida(?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, idActa);
            cs.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al ejecutar sp_eliminar_acta_salida: " + e.getMessage());
            return false;
        } finally {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    @Override
    public ActaDeSalida load(String idActa) {
        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return memoria.get(idActa);
        }

        String sql = "{call sp_obtener_acta_salida_por_id(?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, idActa);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    ActaDeSalida acta = mapearResultSet(rs);
                    memoria.put(acta.getIdActa(), acta);
                    return acta;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar sp_obtener_acta_salida_por_id: " + e.getMessage());
        } finally {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
        return memoria.get(idActa);
    }

    @Override
    public List<ActaDeSalida> listAll() {
        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return new ArrayList<>(memoria.values());
        }

        List<ActaDeSalida> lista = new ArrayList<>();
        String sql = "{call sp_listar_actas_salida()}";
        try (CallableStatement cs = conn.prepareCall(sql);
                ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                ActaDeSalida acta = mapearResultSet(rs);
                lista.add(acta);
                memoria.put(acta.getIdActa(), acta);
            }
            return lista;
        } catch (SQLException e) {
            System.err.println("Error al consultar sp_listar_actas_salida: " + e.getMessage());
            return new ArrayList<>(memoria.values());
        } finally {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    @Override
    public ActaDeSalida obtenerActaSalidaPorEvento(String idEvento) {
        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            for (ActaDeSalida a : memoria.values()) {
                if (a.getEvento() != null && idEvento.equals(a.getEvento().getIdEvento())) {
                    return a;
                }
            }
            return null;
        }

        String sql = "{call sp_obtener_acta_salida_por_evento(?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, idEvento);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    ActaDeSalida acta = mapearResultSet(rs);
                    memoria.put(acta.getIdActa(), acta);
                    return acta;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar sp_obtener_acta_salida_por_evento: " + e.getMessage());
        } finally {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }

        for (ActaDeSalida a : memoria.values()) {
            if (a.getEvento() != null && idEvento.equals(a.getEvento().getIdEvento())) {
                return a;
            }
        }
        return null;
    }

    @Override
    public ActaDeSalida obtenerPorEvento(String idEvento) {
        return obtenerActaSalidaPorEvento(idEvento);
    }

    private ActaDeSalida mapearResultSet(ResultSet rs) throws SQLException {
        ActaDeSalida acta = new ActaDeSalida();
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
        acta.setEstadoEquipamientoFinal(rs.getString("estadoEquipamientoFinal"));
        acta.setHuboDanios(rs.getBoolean("huboDanios"));
        acta.setDetalleDanios(rs.getString("detalleDanios"));

        acta.setPuntaje(rs.getInt("puntaje"));
        acta.setVistado(rs.getBoolean("vistado"));
        return acta;
    }
}
