package pe.edu.pucp.eventia.bl.impl.notificacion;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.notificacion.BandejaNotificacionBL;
import pe.edu.pucp.eventia.dao.impl.notificacion.BandejaNotificacionDAOImpl;
import pe.edu.pucp.eventia.dao.notificacion.BandejaNotificacionDAO;
import pe.edu.pucp.eventia.model.notificacion.NotificacionBandeja;

import java.sql.SQLException;
import java.util.List;

public class BandejaNotificacionBLImpl implements BandejaNotificacionBL {

    private final BandejaNotificacionDAO dao = new BandejaNotificacionDAOImpl();

    @Override
    public List<NotificacionBandeja> listar(String identificador, String rol) throws BLException {
        validar(identificador);
        try {
            return dao.listar(identificador.trim(), rolValido(rol));
        } catch (SQLException ex) {
            throw new BLException("No se pudo obtener las notificaciones.", ex);
        }
    }

    @Override
    public List<NotificacionBandeja> listarRecientes(String identificador, String rol, int limite) throws BLException {
        validar(identificador);
        try {
            return dao.listarRecientes(identificador.trim(), rolValido(rol), Math.max(1, Math.min(limite, 50)));
        } catch (SQLException ex) {
            throw new BLException("No se pudo obtener las notificaciones.", ex);
        }
    }

    @Override
    public int contarNoLeidas(String identificador, String rol) throws BLException {
        validar(identificador);
        try {
            return dao.contarNoLeidas(identificador.trim(), rolValido(rol));
        } catch (SQLException ex) {
            throw new BLException("No se pudo contar las notificaciones.", ex);
        }
    }

    @Override
    public void marcarLeida(int idNotificacion, String identificador) throws BLException {
        validar(identificador);
        try {
            if (!dao.marcarLeida(idNotificacion, identificador.trim())) {
                // No existe o no es del usuario: para el usuario es lo mismo.
                throw new NoEncontradoException("No existe la notificacion " + idNotificacion + ".");
            }
        } catch (SQLException ex) {
            throw new BLException("No se pudo marcar la notificacion como leida.", ex);
        }
    }

    @Override
    public int marcarTodasLeidas(String identificador, String rol) throws BLException {
        validar(identificador);
        try {
            return dao.marcarTodasLeidas(identificador.trim(), rolValido(rol));
        } catch (SQLException ex) {
            throw new BLException("No se pudo marcar las notificaciones como leidas.", ex);
        }
    }

    @Override
    public void eliminar(int idNotificacion, String identificador) throws BLException {
        validar(identificador);
        try {
            if (!dao.eliminar(idNotificacion, identificador.trim())) {
                throw new NoEncontradoException("No existe la notificacion " + idNotificacion + ".");
            }
        } catch (SQLException ex) {
            throw new BLException("No se pudo eliminar la notificacion.", ex);
        }
    }

    private static final java.util.Set<String> ROLES = java.util.Set.of("ASISTENTE", "ORGANIZADOR", "AUTORIDAD", "ADMINISTRADOR");

    /** Cada rol tiene su bandeja: el rol activo es obligatorio (no distingue mayusculas). */
    private static String rolValido(String rol) throws ValidacionException {
        String r = rol == null ? "" : rol.trim().toUpperCase(java.util.Locale.ROOT);
        if (!ROLES.contains(r)) {
            throw new ValidacionException("Indique el rol de la bandeja: Asistente, Organizador, Autoridad o Administrador.");
        }
        return r;
    }

    private static void validar(String identificador) throws ValidacionException {
        if (identificador == null || identificador.isBlank()) {
            throw new ValidacionException("Indique el usuario (codigo PUCP o correo).");
        }
    }
}
