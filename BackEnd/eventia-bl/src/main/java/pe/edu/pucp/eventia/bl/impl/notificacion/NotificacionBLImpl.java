package pe.edu.pucp.eventia.bl.impl.notificacion;

import pe.edu.pucp.eventia.dao.notificacion.NotificacionDAO;
import pe.edu.pucp.eventia.dao.impl.notificacion.NotificacionDAOImpl;
import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.model.enums.EstadoNotificacion;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.notificacion.Notificacion;
import pe.edu.pucp.eventia.model.usuario.Asistente;
import pe.edu.pucp.eventia.bl.notificacion.NotificacionBL;

import java.time.LocalDateTime;
import java.util.List;

public class NotificacionBLImpl implements NotificacionBL {

    private final NotificacionDAO notificacionDAO;

    public NotificacionBLImpl() {
        this.notificacionDAO = new NotificacionDAOImpl();
    }

    public NotificacionBLImpl(NotificacionDAO notificacionDAO) {
        this.notificacionDAO = notificacionDAO;
    }

    @Override
    public Notificacion enviarNotificacion(String asunto, String mensaje, Asistente destinatario, Evento eventoRelacionado)
            throws BusinessLogicException {
        if (destinatario == null) {
            throw new BusinessLogicException("La notificación requiere un destinatario.");
        }
        if (asunto == null || asunto.isBlank()) {
            throw new BusinessLogicException("El asunto de la notificación es obligatorio.");
        }
        if (mensaje == null || mensaje.isBlank()) {
            throw new BusinessLogicException("El mensaje de la notificación es obligatorio.");
        }

        Notificacion notificacion = new Notificacion(asunto, mensaje, destinatario, eventoRelacionado);
        notificacion.setFechaEnvio(LocalDateTime.now());
        notificacion.setEstadoNotificacion(EstadoNotificacion.ENVIADA);
        // Un Organizador recibe este aviso como organizador; cualquier otra persona, como asistente.
        notificacion.setRol(destinatario instanceof pe.edu.pucp.eventia.model.usuario.Organizador ? "ORGANIZADOR" : "ASISTENTE");

        return notificacionDAO.save(notificacion);
    }

    @Override
    public boolean marcarLeida(int idNotificacion) throws BusinessLogicException {
        Notificacion notificacion = notificacionDAO.load(idNotificacion);
        if (notificacion == null) {
            throw new BusinessLogicException("No existe una notificación con id " + idNotificacion);
        }
        return notificacionDAO.marcarLeida(idNotificacion);
    }

    @Override
    public Notificacion actualizar(Notificacion notificacion) throws BusinessLogicException {
        if (notificacion == null || notificacion.getIdNotificacion() <= 0) {
            throw new BusinessLogicException("La notificación a actualizar no es válida.");
        }
        return notificacionDAO.update(notificacion);
    }

    @Override
    public boolean eliminar(int idNotificacion) {
        return notificacionDAO.remove(idNotificacion);
    }

    @Override
    public Notificacion obtenerPorId(int idNotificacion) {
        return notificacionDAO.load(idNotificacion);
    }

    @Override
    public List<Notificacion> listarPorUsuario(int idAsistente) {
        return notificacionDAO.listarPorUsuario(idAsistente);
    }

    @Override
    public List<Notificacion> listarTodas() {
        return notificacionDAO.listAll();
    }
}
