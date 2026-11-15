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
        return listarConFiltros(null, null, null, null);
    }

    @Override
    public List<RegistroAuditoria> listarConFiltros(String texto, String accion, LocalDateTime desde, LocalDateTime hasta) {
        List<RegistroAuditoria> lista = new ArrayList<>();
        String sql = "{call sp_listar_auditorias_filtro(?, ?, ?, ?)}";
        try (Connection conn = conectar();
             CallableStatement cs = conn.prepareCall(sql)) {
            if (texto != null && !texto.isBlank()) cs.setString(1, texto.trim()); else cs.setNull(1, Types.VARCHAR);
            if (accion != null && !accion.isBlank()) cs.setString(2, accion.trim()); else cs.setNull(2, Types.VARCHAR);
            if (desde != null) cs.setTimestamp(3, Timestamp.valueOf(desde)); else cs.setNull(3, Types.TIMESTAMP);
            if (hasta != null) cs.setTimestamp(4, Timestamp.valueOf(hasta)); else cs.setNull(4, Types.TIMESTAMP);

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    RegistroAuditoria aud = new RegistroAuditoria();
                    aud.setIdRegistro(rs.getInt("idRegistro"));
                    int idUser = rs.getInt("idUsuario");
                    if (!rs.wasNull() && idUser > 0) {
                        Usuario u = new Usuario();
                        u.setIdUsuario(idUser);
                        aud.setUsuario(u);
                    }
                    try { aud.setNombreUsuario(rs.getString("usuario")); } catch (SQLException ignored) {}
                    try { aud.setRolUsuario(rs.getString("rol")); } catch (SQLException ignored) {}
                    aud.setAccionRealizada(rs.getString("accion"));
                    aud.setEntidadAfectada(rs.getString("entidadAfectada"));
                    aud.setIdEntidadAfectada(rs.getInt("idEntidadAfectada"));
                    try { aud.setIdEvento(rs.getString("idEvento")); } catch (SQLException ignored) {}
                    try { aud.setNombreEvento(rs.getString("nombreEvento")); } catch (SQLException ignored) {}
                    aud.setEstadoAnterior(rs.getString("estadoAnterior"));
                    aud.setEstadoNuevo(rs.getString("estadoNuevo"));
                    aud.setMotivo(rs.getString("motivo"));
                    Timestamp ts = rs.getTimestamp("fechaHora");
                    if (ts != null) aud.setFechaHora(ts.toLocalDateTime());
                    lista.add(aud);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en sp_listar_auditorias_filtro: " + e.getMessage());
            // Fallback: listar con SP simple si sp_listar_auditorias_filtro aun no corre
            try (Connection conn = conectar();
                 CallableStatement cs = conn.prepareCall("{call sp_listar_auditorias()}");
                 ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    RegistroAuditoria a = mapearResultSet(rs);
                    if (accion != null && !accion.isBlank() && !accion.equalsIgnoreCase(a.getAccionRealizada())) continue;
                    if (desde != null && a.getFechaHora() != null && a.getFechaHora().isBefore(desde)) continue;
                    if (hasta != null && a.getFechaHora() != null && a.getFechaHora().isAfter(hasta)) continue;
                    if (texto != null && !texto.isBlank()) {
                        String t = texto.toLowerCase();
                        boolean match = (a.getMotivo() != null && a.getMotivo().toLowerCase().contains(t))
                                || (a.getAccionRealizada() != null && a.getAccionRealizada().toLowerCase().contains(t));
                        if (!match) continue;
                    }
                    lista.add(a);
                }
            } catch (SQLException ex) {
                System.err.println("Error en fallback sp_listar_auditorias: " + ex.getMessage());
            }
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

