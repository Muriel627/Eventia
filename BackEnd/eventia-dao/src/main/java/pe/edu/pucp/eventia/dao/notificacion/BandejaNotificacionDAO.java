package pe.edu.pucp.eventia.dao.notificacion;

import pe.edu.pucp.eventia.model.notificacion.NotificacionBandeja;

import java.sql.SQLException;
import java.util.List;

public interface BandejaNotificacionDAO {

    List<NotificacionBandeja> listar(String identificador, String rol) throws SQLException;

    List<NotificacionBandeja> listarRecientes(String identificador, String rol, int limite) throws SQLException;
    int contarNoLeidas(String identificador, String rol) throws SQLException;

    boolean marcarLeida(int idNotificacion, String identificador) throws SQLException;

    int marcarTodasLeidas(String identificador, String rol) throws SQLException;

    boolean eliminar(int idNotificacion, String identificador) throws SQLException;

    void notificar(int idDestinatario, String asunto, String mensaje, String idEvento,
                   String enlace, String icono, String rol) throws SQLException;
}
