package pe.edu.pucp.eventia.dao.impl.notificacion;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.notificacion.NotificacionDAO;
import pe.edu.pucp.eventia.model.enums.EstadoNotificacion;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.notificacion.Notificacion;
import pe.edu.pucp.eventia.model.usuario.Asistente;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion DAO de Notificacion contra la tabla real NOTIFICACION
 * (ver sqlEventiaCorregido.sql), columnas: idNotificacion, asunto,
 * mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento.
 *
 * NOTA: el enum real de la tabla solo tenia PENDIENTE/ENVIADA/FALLIDA;
 * se agrego LEIDA via ALTER TABLE en persona5_inscripcion_notificacion.sql
 * para poder soportar sp_marcar_notificacion_leida.
 */
public class NotificacionDAOImpl implements NotificacionDAO {

    @Override
    public Notificacion save(Notificacion notificacion) {
        String sql = "{call sp_insertar_notificacion(?, ?, ?, ?, ?, ?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setString(1, notificacion.getAsunto());
            cs.setString(2, notificacion.getMensaje());
            if (notificacion.getFechaEnvio() != null) {
                cs.setTimestamp(3, Timestamp.valueOf(notificacion.getFechaEnvio()));
            } else {
                cs.setNull(3, java.sql.Types.TIMESTAMP);
            }
            cs.setString(4, notificacion.getEstadoNotificacion().name());
            cs.setInt(5, notificacion.getDestinatario().getIdAsistente());
            if (notificacion.getEventoRelacionado() != null) {
                cs.setString(6, notificacion.getEventoRelacionado().getIdEvento());
            } else {
                cs.setNull(6, java.sql.Types.VARCHAR);
            }

            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapearNotificacion(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar notificacion: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Notificacion update(Notificacion notificacion) {
        String sql = "{call sp_modificar_notificacion(?, ?, ?, ?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, notificacion.getIdNotificacion());
            cs.setString(2, notificacion.getAsunto());
            cs.setString(3, notificacion.getMensaje());
            cs.setString(4, notificacion.getEstadoNotificacion().name());

            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapearNotificacion(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al modificar notificacion: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean remove(Integer idNotificacion) {
        String sql = "{call sp_eliminar_notificacion(?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idNotificacion);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al eliminar notificacion: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Notificacion load(Integer idNotificacion) {
        String sql = "{call sp_obtener_notificacion_por_id(?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idNotificacion);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapearNotificacion(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener notificacion por id: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Notificacion> listAll() {
        List<Notificacion> notificaciones = new ArrayList<>();
        String sql = "{call sp_listar_notificaciones()}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                notificaciones.add(mapearNotificacion(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar notificaciones: " + e.getMessage());
        }
        return notificaciones;
    }

    @Override
    public boolean marcarLeida(int idNotificacion) {
        String sql = "{call sp_marcar_notificacion_leida(?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idNotificacion);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al marcar notificacion como leida: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Notificacion> listarPorUsuario(int idAsistente) {
        List<Notificacion> notificaciones = new ArrayList<>();
        String sql = "{call sp_listar_notificaciones_por_usuario(?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idAsistente);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    notificaciones.add(mapearNotificacion(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar notificaciones por usuario: " + e.getMessage());
        }
        return notificaciones;
    }

    /**
     * Reconstruye un objeto Notificacion a partir de una fila del ResultSet
     * de la tabla real NOTIFICACION (columnas camelCase, columna idEvento
     * nullable con ON DELETE SET NULL).
     * Destinatario (Asistente) y Evento relacionado se reconstruyen como
     * "shell" (solo con su ID); la capa BL/superior debe rehidratarlos
     * completos si lo necesita.
     */
    private Notificacion mapearNotificacion(ResultSet rs) throws SQLException {
        Asistente destinatarioShell = new Asistente(rs.getInt("idDestinatario"));

        Evento eventoShell = null;
        String idEvento = rs.getString("idEvento");
        if (idEvento != null) {
            eventoShell = new Evento(idEvento);
        }

        Notificacion notificacion = new Notificacion(
                rs.getString("asunto"),
                rs.getString("mensaje"),
                destinatarioShell,
                eventoShell
        );
        notificacion.setIdNotificacion(rs.getInt("idNotificacion"));
        notificacion.setEstadoNotificacion(EstadoNotificacion.valueOf(rs.getString("estadoNotificacion")));

        Timestamp fechaEnvio = rs.getTimestamp("fechaEnvio");
        if (fechaEnvio != null) {
            notificacion.setFechaEnvio(fechaEnvio.toLocalDateTime());
        }

        return notificacion;
    }
}
