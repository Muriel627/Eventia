package pe.edu.pucp.eventia.dao.notificacion;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.notificacion.Notificacion;

import java.util.List;

public interface NotificacionDAO extends BaseDAO<Notificacion, Integer> {

    boolean marcarLeida(int idNotificacion);

    List<Notificacion> listarPorUsuario(int idAsistente);
}
