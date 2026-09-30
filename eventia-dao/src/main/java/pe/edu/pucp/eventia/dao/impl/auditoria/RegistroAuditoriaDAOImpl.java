package pe.edu.pucp.eventia.dao.impl.auditoria;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.auditoria.RegistroAuditoriaDAO;
import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;
import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Bitacora de auditoria (RF-12, RNF-06). Es INMUTABLE: solo se inserta y se consulta.
 */
public class RegistroAuditoriaDAOImpl implements RegistroAuditoriaDAO {

    @Override
    public RegistroAuditoria save(RegistroAuditoria auditoria) {
        try (Connection conn = conectar()) {
            return save(auditoria, conn);
        } catch (SQLException e) {
            System.err.println("Error al registrar auditoria: " + e.getMessage());
            return null;
        }
    }

    @Override
    public RegistroAuditoria save(RegistroAuditoria auditoria, Connection conn) throws SQLException {
        String sql = "{call sp_insertar_auditoria(?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.INTEGER);
            int idUsuario = auditoria.getIdUsuario();
            if (idUsuario > 0) {
                cs.setInt(2, idUsuario);
            } else {
                cs.setNull(2, Types.INTEGER);   // accion del sistema
            }
            cs.setString(3, auditoria.getAccionRealizada());
            cs.setString(4, auditoria.getEntidadAfectada());
            cs.setInt(5, auditoria.getIdEntidadAfectada());
            cs.setString(6, auditoria.getEstadoAnterior());
            cs.setString(7, auditoria.getEstadoNuevo());
            cs.setString(8, auditoria.getMotivo());
            cs.setTimestamp(9, Timestamp.valueOf(auditoria.getFechaHora() != null
                    ? auditoria.getFechaHora() : LocalDateTime.now()));
            cs.executeUpdate();
            auditoria.setIdRegistro(cs.getInt(1));
        }
        return auditoria;
    }

    /** La bitacora no se modifica. */
    @Override
    public RegistroAuditoria update(RegistroAuditoria auditoria) {
        System.err.println("La bitacora de auditoria es inmutable: no se permite modificar registros.");
        return null;
    }

    /** La bitacora no se borra. */
    @Override
    public boolean remove(Integer idRegistro) {
        System.err.println("La bitacora de auditoria es inmutable: no se permite eliminar registros.");
        return false;
    }

    @Override
    public RegistroAuditoria load(Integer idRegistro) {
        String sql = "SELECT idRegistro, idUsuario, accionRealizada, entidadAfectada, idEntidadAfectada, "
                + "estadoAnterior, estadoNuevo, motivo, fechaHora FROM REGISTRO_AUDITORIA WHERE idRegistro = ?";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idRegistro);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener auditoria: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<RegistroAuditoria> listAll() {
        return listarAuditorias();
    }

    @Override
    public List<RegistroAuditoria> listarAuditorias() {
        List<RegistroAuditoria> lista = new ArrayList<>();
        try (Connection conn = conectar();
             CallableStatement cs = conn.prepareCall("{call sp_listar_auditorias()}");
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar auditorias: " + e.getMessage());
        }
        return lista;
    }

    // Los nombres de columna son los que devuelve sp_listar_auditorias (camelCase)
    private RegistroAuditoria mapearResultSet(ResultSet rs) throws SQLException {
        RegistroAuditoria aud = new RegistroAuditoria();
        aud.setIdRegistro(rs.getInt("idRegistro"));
        int idUser = rs.getInt("idUsuario");
        if (!rs.wasNull() && idUser > 0) {
            Usuario u = new Usuario();
            u.setIdUsuario(idUser);
            aud.setUsuario(u);
        }
        aud.setAccionRealizada(rs.getString("accionRealizada"));
        aud.setEntidadAfectada(rs.getString("entidadAfectada"));
        aud.setIdEntidadAfectada(rs.getInt("idEntidadAfectada"));
        aud.setEstadoAnterior(rs.getString("estadoAnterior"));
        aud.setEstadoNuevo(rs.getString("estadoNuevo"));
        aud.setMotivo(rs.getString("motivo"));
        Timestamp ts = rs.getTimestamp("fechaHora");
        if (ts != null) {
            aud.setFechaHora(ts.toLocalDateTime());
        }
        return aud;
    }

    private static Connection conectar() throws SQLException {
        Connection con = DBManager.getInstance().getConnection();
        if (con == null) {
            throw new SQLException("No hay conexion con la base de datos.");
        }
        return con;
    }
}

