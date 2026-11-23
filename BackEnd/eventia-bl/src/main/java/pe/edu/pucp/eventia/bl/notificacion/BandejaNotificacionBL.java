package pe.edu.pucp.eventia.bl.notificacion;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.model.notificacion.NotificacionBandeja;

import java.util.List;

public interface BandejaNotificacionBL {

    List<NotificacionBandeja> listar(String identificador, String rol) throws BLException;

    List<NotificacionBandeja> listarRecientes(String identificador, String rol, int limite) throws BLException;
    int contarNoLeidas(String identificador, String rol) throws BLException;

    void marcarLeida(int idNotificacion, String identificador) throws BLException;

    int marcarTodasLeidas(String identificador, String rol) throws BLException;

    void eliminar(int idNotificacion, String identificador) throws BLException;
}
