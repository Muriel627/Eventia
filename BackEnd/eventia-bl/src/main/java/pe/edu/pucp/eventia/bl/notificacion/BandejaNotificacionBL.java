package pe.edu.pucp.eventia.bl.notificacion;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.model.notificacion.NotificacionBandeja;

import java.util.List;

/** RF-10: bandeja de notificaciones del usuario que inicio sesion. */
public interface BandejaNotificacionBL {

    List<NotificacionBandeja> listar(String identificador) throws BLException;

    /** Las {@code limite} mas recientes. */
    List<NotificacionBandeja> listarRecientes(String identificador, int limite) throws BLException;
    int contarNoLeidas(String identificador) throws BLException;

    void marcarLeida(int idNotificacion, String identificador) throws BLException;

    int marcarTodasLeidas(String identificador) throws BLException;

    void eliminar(int idNotificacion, String identificador) throws BLException;
}
