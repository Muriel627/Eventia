package pe.edu.pucp.eventia.dao.impl;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.ActaSalidaDAO;
import pe.edu.pucp.eventia.model.acta.ActaDeSalida;
import pe.edu.pucp.eventia.model.evento.Evento;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ActaSalidaDAOImpl implements ActaSalidaDAO {

    // ------------------------------------------------------------------
    // Escrituras: version normal (abre su conexion) -> delega en la transaccional
    // ------------------------------------------------------------------
    @Override
    public ActaDeSalida save(ActaDeSalida acta) {
        try (Connection conn = conectar()) {
            return save(acta, conn);
        } catch (SQLException e) {
            System.err.println("Error al insertar acta de salida: " + e.getMessage());
            return null;
        }
    }

    @Override
    public ActaDeSalida update(ActaDeSalida acta) {
        try (Connection conn = conectar()) {
            return update(acta, conn);
        } catch (SQLException e) {
            System.err.println("Error al actualizar acta de salida: " + e.getMessage());
            return null;
        }
    }

    @Override
    public boolean remove(String idActa) {
        try (Connection conn = conectar()) {
            return remove(idActa, conn);
        } catch (SQLException e) {
            System.err.println("Error al eliminar acta de salida: " + e.getMessage());
            return false;
        }
    }

    // ------------------------------------------------------------------
    // Escrituras transaccionales (no cierran la conexion, lanzan SQLException)
    // ------------------------------------------------------------------
    @Override
    public ActaDeSalida save(ActaDeSalida acta, Connection conn) throws SQLException {
        // Orden de parametros = sp_insertar_acta_salida (10 parametros)
        String sql = "{call sp_insertar_acta_salida(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, acta.getIdActa());
            cs.setString(2, acta.getEvento() != null ? acta.getEvento().getIdEvento() : null);
            cs.setString(3, acta.getEstadoEspacio());
            cs.setString(4, acta.getObservaciones());
            cs.setTimestamp(5, Timestamp.valueOf(acta.getFechaHoraRegistro() != null
                    ? acta.getFechaHoraRegistro() : LocalDateTime.now()));
            cs.setString(6, acta.getEstadoEquipamientoFinal());
            cs.setBoolean(7, acta.isHuboDanios());
            cs.setString(8, acta.getDetalleDanios());
            cs.setInt(9, acta.getPuntaje());
            cs.setBoolean(10, acta.isVistado());
            cs.executeUpdate();
        }
        return acta;
    }

    @Override
    public ActaDeSalida update(ActaDeSalida acta, Connection conn) throws SQLException {
        // Orden de parametros = sp_actualizar_acta_salida (8 parametros)
        String sql = "{call sp_actualizar_acta_salida(?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, acta.getIdActa());
            cs.setString(2, acta.getEstadoEspacio());
            cs.setString(3, acta.getObservaciones());
            cs.setString(4, acta.getEstadoEquipamientoFinal());
            cs.setBoolean(5, acta.isHuboDanios());
            cs.setString(6, acta.getDetalleDanios());
            cs.setInt(7, acta.getPuntaje());
            cs.setBoolean(8, acta.isVistado());
            cs.executeUpdate();
        }
        return acta;
    }

    @Override
    public boolean remove(String idActa, Connection conn) throws SQLException {
        try (CallableStatement cs = conn.prepareCall("{call sp_eliminar_acta_salida(?)}")) {
            cs.setString(1, idActa);
            return cs.executeUpdate() > 0;
        }
    }

    // ------------------------------------------------------------------
    // Lecturas
    // ------------------------------------------------------------------
    @Override
    public ActaDeSalida load(String idActa) {
        return obtenerUna("{call sp_obtener_acta_salida_por_id(?)}", idActa);
    }

    @Override
    public ActaDeSalida obtenerActaSalidaPorEvento(String idEvento) {
        return obtenerUna("{call sp_obtener_acta_salida_por_evento(?)}", idEvento);
    }

    @Override
    public ActaDeSalida obtenerPorEvento(String idEvento) {
        return obtenerActaSalidaPorEvento(idEvento);
    }

    @Override
    public List<ActaDeSalida> listAll() {
        List<ActaDeSalida> lista = new ArrayList<>();
        try (Connection conn = conectar();
             CallableStatement cs = conn.prepareCall("{call sp_listar_actas_salida()}");
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar actas de salida: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public double obtenerRatingOrganizador(int idOrganizador) {
        try (Connection conn = conectar();
             CallableStatement cs = conn.prepareCall("{call sp_obtener_rating_organizador(?)}")) {
            cs.setInt(1, idOrganizador);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("rating");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener rating del organizador: " + e.getMessage());
        }
        return 5.0;
    }

    // ------------------------------------------------------------------
    // Apoyo
    // ------------------------------------------------------------------
    private ActaDeSalida obtenerUna(String sql, String parametro) {
        try (Connection conn = conectar();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, parametro);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar acta de salida: " + e.getMessage());
        }
        return null;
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

    private static Connection conectar() throws SQLException {
        Connection con = DBManager.getInstance().getConnection();
        if (con == null) {
            throw new SQLException("No hay conexion con la base de datos.");
        }
        return con;
    }
}

