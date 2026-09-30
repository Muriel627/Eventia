package pe.edu.pucp.eventia.dao.notificacion;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.notificacion.Notificacion;

import java.util.List;

public interface NotificacionDAO extends BaseDAO<Notificacion, Integer> {

    /** Marca la notificación como leída (sp_marcar_notificacion_leida). */
    boolean marcarLeida(int idNotificacion);

    /** Lista todas las notificaciones de un destinatario (sp_listar_notificaciones_por_usuario). */
    List<Notificacion> listarPorUsuario(int idAsistente);
}
