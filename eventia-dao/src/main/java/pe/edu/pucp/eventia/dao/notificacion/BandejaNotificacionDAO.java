package pe.edu.pucp.eventia.dao.notificacion;

import pe.edu.pucp.eventia.model.notificacion.NotificacionBandeja;

import java.sql.SQLException;
import java.util.List;

/**
 * Bandeja de notificaciones de una persona (RF-10). El usuario se identifica
 * con su codigo PUCP o su correo; las operaciones solo afectan sus propias
 * notificaciones.
 */
public interface BandejaNotificacionDAO {

    List<NotificacionBandeja> listar(String identificador) throws SQLException;

    /** Las {@code limite} mas recientes (la campana no necesita toda la bandeja). */
    List<NotificacionBandeja> listarRecientes(String identificador, int limite) throws SQLException;
    int contarNoLeidas(String identificador) throws SQLException;

    /** @return true si la notificacion existia y era del usuario. */
    boolean marcarLeida(int idNotificacion, String identificador) throws SQLException;

    int marcarTodasLeidas(String identificador) throws SQLException;

    boolean eliminar(int idNotificacion, String identificador) throws SQLException;

    /** Envia un aviso a una persona. Lo puede usar cualquier BL del equipo. */
    void notificar(int idDestinatario, String asunto, String mensaje, String idEvento,
                   String enlace, String icono) throws SQLException;
}
