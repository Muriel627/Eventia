package pe.edu.pucp.eventia.dao.notificacion;

import pe.edu.pucp.eventia.model.notificacion.NotificacionBandeja;

import java.sql.SQLException;
import java.util.List;

/**
 * Bandeja de notificaciones de una persona (RF-10). El usuario se identifica
 * con su codigo PUCP o su correo; las operaciones solo afectan sus propias
 * notificaciones. Cada aviso es de un rol: solo se ve con ese rol activo.
 */
public interface BandejaNotificacionDAO {

    List<NotificacionBandeja> listar(String identificador, String rol) throws SQLException;

    /** Las {@code limite} mas recientes (la campana no necesita toda la bandeja). */
    List<NotificacionBandeja> listarRecientes(String identificador, String rol, int limite) throws SQLException;
    int contarNoLeidas(String identificador, String rol) throws SQLException;

    /** @return true si la notificacion existia y era del usuario. */
    boolean marcarLeida(int idNotificacion, String identificador) throws SQLException;

    int marcarTodasLeidas(String identificador, String rol) throws SQLException;

    boolean eliminar(int idNotificacion, String identificador) throws SQLException;

    /** Envia un aviso a una persona, para el rol indicado (ASISTENTE, ORGANIZADOR, AUTORIDAD o ADMINISTRADOR). */
    void notificar(int idDestinatario, String asunto, String mensaje, String idEvento,
                   String enlace, String icono, String rol) throws SQLException;
}
