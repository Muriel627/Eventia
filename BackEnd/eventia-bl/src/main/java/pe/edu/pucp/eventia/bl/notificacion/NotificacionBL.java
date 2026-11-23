package pe.edu.pucp.eventia.bl.notificacion;

import pe.edu.pucp.eventia.bl.error.BusinessLogicException;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.notificacion.Notificacion;
import pe.edu.pucp.eventia.model.usuario.Asistente;

import java.util.List;

public interface NotificacionBL {

    Notificacion enviarNotificacion(String asunto, String mensaje, Asistente destinatario, Evento eventoRelacionado)
            throws BusinessLogicException;

    boolean marcarLeida(int idNotificacion) throws BusinessLogicException;

    Notificacion actualizar(Notificacion notificacion) throws BusinessLogicException;

    boolean eliminar(int idNotificacion);

    Notificacion obtenerPorId(int idNotificacion);

    List<Notificacion> listarPorUsuario(int idAsistente);

    List<Notificacion> listarTodas();
}
