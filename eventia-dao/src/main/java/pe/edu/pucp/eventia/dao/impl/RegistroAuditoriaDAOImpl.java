package pe.edu.pucp.eventia.dao.impl;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.RegistroAuditoriaDAO;
import pe.edu.pucp.eventia.model.Usuario;
import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RegistroAuditoriaDAOImpl implements RegistroAuditoriaDAO {

    // Almacenamiento en memoria para modo fallback/offline
    private static final Map<Integer, RegistroAuditoria> memoria = new HashMap<>();
    private static int secuenciaId = 1;

    @Override
    public RegistroAuditoria save(RegistroAuditoria auditoria) {
        if (auditoria == null) return null;

        if (auditoria.getIdRegistro() <= 0) {
            auditoria.setIdRegistro(secuenciaId++);
        }
        memoria.put(auditoria.getIdRegistro(), auditoria);

        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return auditoria;
        }

        String sql = "{call sp_insertar_auditoria(?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.INTEGER);
            int idUsuario = auditoria.getUsuario() != null ? auditoria.getUsuario().getIdUsuario() : auditoria.getIdUsuario();
            if (idUsuario > 0) {
                cs.setInt(2, idUsuario);
            } else {
                cs.setNull(2, Types.INTEGER);
            }
            cs.setString(3, auditoria.getAccionRealizada());
            cs.setString(4, auditoria.getEntidadAfectada());
            cs.setInt(5, auditoria.getIdEntidadAfectada());
            cs.setString(6, auditoria.getEstadoAnterior());
            cs.setString(7, auditoria.getEstadoNuevo());
            cs.setString(8, auditoria.getMotivo());
            cs.setTimestamp(9, auditoria.getFechaHora() != null ? Timestamp.valueOf(auditoria.getFechaHora()) : Timestamp.valueOf(java.time.LocalDateTime.now()));

            cs.executeUpdate();
            int idGenerado = cs.getInt(1);
            if (idGenerado > 0) {
                auditoria.setIdRegistro(idGenerado);
                memoria.put(idGenerado, auditoria);
            }
        } catch (SQLException e) {
            System.err.println("Error al ejecutar sp_insertar_auditoria: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
        return auditoria;
    }

    @Override
    public RegistroAuditoria update(RegistroAuditoria auditoria) {
        // En auditoría típicamente no se modifican registros históricos, pero implementamos para cumplir contrato
        if (auditoria == null) return null;
        memoria.put(auditoria.getIdRegistro(), auditoria);
        return auditoria;
    }

    @Override
    public boolean remove(Integer idRegistro) {
        memoria.remove(idRegistro);
        return true;
    }

    @Override
    public RegistroAuditoria load(Integer idRegistro) {
        return memoria.get(idRegistro);
    }

    @Override
    public List<RegistroAuditoria> listAll() {
        return listarAuditorias();
    }

    @Override
    public List<RegistroAuditoria> listarAuditorias() {
        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return new ArrayList<>(memoria.values());
        }

        List<RegistroAuditoria> lista = new ArrayList<>();
        String sql = "{call sp_listar_auditorias()}";
        try (CallableStatement cs = conn.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                RegistroAuditoria aud = mapearResultSet(rs);
                lista.add(aud);
                memoria.put(aud.getIdRegistro(), aud);
            }
            return lista;
        } catch (SQLException e) {
            System.err.println("Error al consultar sp_listar_auditorias: " + e.getMessage());
            return new ArrayList<>(memoria.values());
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }

    private RegistroAuditoria mapearResultSet(ResultSet rs) throws SQLException {
        RegistroAuditoria aud = new RegistroAuditoria();
        aud.setIdRegistro(rs.getInt("id_registro"));
        int idUser = rs.getInt("id_usuario");
        if (!rs.wasNull() && idUser > 0) {
            Usuario u = new Usuario();
            u.setIdUsuario(idUser);
            aud.setUsuario(u);
            aud.setIdUsuario(idUser);
        }
        aud.setAccionRealizada(rs.getString("accion_realizada"));
        aud.setEntidadAfectada(rs.getString("entidad_afectada"));
        aud.setIdEntidadAfectada(rs.getInt("id_entidad_afectada"));
        aud.setEstadoAnterior(rs.getString("estado_anterior"));
        aud.setEstadoNuevo(rs.getString("estado_nuevo"));
        aud.setMotivo(rs.getString("motivo"));
        Timestamp ts = rs.getTimestamp("fecha_hora");
        if (ts != null) {
            aud.setFechaHora(ts.toLocalDateTime());
        }
        return aud;
    }
}
