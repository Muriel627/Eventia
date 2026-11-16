package pe.edu.pucp.eventia.bl.notificacion;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.model.notificacion.NotificacionBandeja;

import java.util.List;

/**
 * RF-10: bandeja de notificaciones del usuario que inicio sesion. Cada rol (ASISTENTE, ORGANIZADOR, AUTORIDAD,
 * ADMINISTRADOR) tiene su propia bandeja: solo se ven los avisos del rol activo.
 */
public interface BandejaNotificacionBL {

    List<NotificacionBandeja> listar(String identificador, String rol) throws BLException;

    /** Las {@code limite} mas recientes. */
    List<NotificacionBandeja> listarRecientes(String identificador, String rol, int limite) throws BLException;
    int contarNoLeidas(String identificador, String rol) throws BLException;

    void marcarLeida(int idNotificacion, String identificador) throws BLException;

    int marcarTodasLeidas(String identificador, String rol) throws BLException;

    void eliminar(int idNotificacion, String identificador) throws BLException;
}
