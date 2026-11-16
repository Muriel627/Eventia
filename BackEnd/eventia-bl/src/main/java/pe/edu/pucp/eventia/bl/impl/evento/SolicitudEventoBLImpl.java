package pe.edu.pucp.eventia.bl.impl.evento;

import pe.edu.pucp.eventia.bl.auditoria.AuditoriaBL;
import pe.edu.pucp.eventia.bl.impl.auditoria.AuditoriaBLImpl;
import pe.edu.pucp.eventia.bl.impl.espacio.EspacioBLImpl;
import pe.edu.pucp.eventia.bl.impl.notificacion.NotificacionBLImpl;
import pe.edu.pucp.eventia.bl.impl.usuario.AutoridadBLImpl;
import pe.edu.pucp.eventia.bl.impl.usuario.OrganizadorBLImpl;
import pe.edu.pucp.eventia.bl.usuario.AutoridadBL;
import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.bl.espacio.EspacioBL;
import pe.edu.pucp.eventia.bl.notificacion.NotificacionBL;
import pe.edu.pucp.eventia.bl.usuario.OrganizadorBL;
import pe.edu.pucp.eventia.bl.evento.SolicitudEventoBL;
import pe.edu.pucp.eventia.dao.evento.EventoDAO;
import pe.edu.pucp.eventia.dao.aprobacion.RegistroAprobacionDAO;
import pe.edu.pucp.eventia.dao.impl.evento.EventoDAOImpl;
import pe.edu.pucp.eventia.dao.impl.aprobacion.RegistroAprobacionDAOImpl;
import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.model.enums.EstadoAprobacion;
import pe.edu.pucp.eventia.model.enums.TipoAprobacion;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;
import pe.edu.pucp.eventia.model.espacio.Espacio;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.usuario.Organizador;
import pe.edu.pucp.eventia.service.TransaccionalContext;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SolicitudEventoBLImpl implements SolicitudEventoBL {

    private final EventoDAO eventoDAO = new EventoDAOImpl();
    private final RegistroAprobacionDAO aprobacionDAO = new RegistroAprobacionDAOImpl();
    private final OrganizadorBL organizadorBL = new OrganizadorBLImpl();
    private final AutoridadBL autoridadBL = new AutoridadBLImpl();
    private final EspacioBL espacioBL = new EspacioBLImpl();
    private final AuditoriaBL auditoriaBL = new AuditoriaBLImpl();
    private final NotificacionBL notificacionBL = new NotificacionBLImpl();

    // ------------------------------------------------------------------
    // Paso 0: el organizador solicita el evento
    // ------------------------------------------------------------------
    @Override
    public Evento solicitarEvento(Evento evento, int idAutoridad) throws BusinessLogicException {
        validarDatosEvento(evento);

        // RF-05: el tipo de usuario debe poder reservar y el organizador debe tener "oportunidad"
        Organizador organizador = organizadorBL.obtenerPorId(evento.getOrganizador().getIdAsistente());
        if (!organizador.getCategoriaUsuario().isPuedeReservar()) {
            throw new BusinessLogicException("La categoria " + organizador.getCategoriaUsuario()
                    + " no tiene permiso para reservar espacios.");
        }
        if (!organizador.isTieneOportunidad()) {
            throw new BusinessLogicException("El organizador no tiene visto bueno para reservar: "
                    + "su ultima acta de salida no fue aprobada.");
        }

        Espacio espacio = espacioBL.load(evento.getEspacioEvento().getIdEspacio());
        if (espacio == null) {
            throw new BusinessLogicException("El espacio solicitado no existe.");
        }
        if (espacio.getEstado() != TipoEstadoRecurso.DISPONIBLE) {
            throw new BusinessLogicException("El espacio " + espacio.getNombre() + " no esta disponible ("
                    + espacio.getEstado() + ").");
        }
        int idAdmin = aprobacionDAO.obtenerAdministradorDeEspacio(espacio.getIdEspacio());
        if (idAdmin <= 0) {
            throw new BusinessLogicException("La oficina duena del espacio no tiene administrador asignado: "
                    + "nadie podria dar el visto bueno.");
        }

        evento.setOrganizador(organizador);
        evento.setEspacioEvento(espacio);
        evento.setTipoEstadoEvento(TipoEstadoEvento.PENDIENTE);   // RF-05: nadie puede inscribirse aun

        // RF-08: el nivel de prioridad de la categoria decide por donde empieza el flujo
        //  - Nivel 4 (agrupacion estudiantil, el minimo que reserva): AUTORIDAD y luego ADMINISTRADOR
        //  - Nivel 1 a 3 (cargos administrativos en adelante): directo al ADMINISTRADOR del espacio
        RegistroAprobacion primerPaso;
        if (organizador.getCategoriaUsuario().isRequiereVistoBuenoAutoridad()) {
            if (idAutoridad <= 0) {
                throw new BusinessLogicException("La categoria " + organizador.getCategoriaUsuario()
                        + " requiere el visto bueno de una autoridad: debe indicar a cual.");
            }
            autoridadBL.obtenerPorId(idAutoridad);   // lanza error si no existe
            primerPaso = nuevaAprobacion(evento, TipoAprobacion.AUTORIDAD, idAutoridad);
        } else {
            primerPaso = nuevaAprobacion(evento, TipoAprobacion.ADMINISTRADOR_ESPACIO, idAdmin);
        }

        TransaccionalContext tx = new TransaccionalContext();
        try {
            tx.iniciarTransaccion();
            eventoDAO.save(evento, tx.getConexion());                         // EVENTO + REQUISITOS
            aprobacionDAO.save(primerPaso, tx.getConexion());                 // AUTORIDAD o ADMINISTRADOR
            auditoriaBL.registrarAccion(AuditoriaBL.USUARIO_SISTEMA, "SOLICITAR_EVENTO", "Evento", 0,
                    null, TipoEstadoEvento.PENDIENTE.name(),
                    "Evento " + evento.getIdEvento() + " enviado a " + primerPaso.getTipoAprobacion()
                            + " (asistente " + primerPaso.getIdResponsable() + ")", tx.getConexion());
            tx.confirmarTransaccion();
        } catch (Exception e) {
            tx.deshacerTransaccion();
            throw new BusinessLogicException("No se pudo registrar la solicitud del evento: " + e.getMessage(), e);
        } finally {
            tx.cerrarConexion();
        }

        notificar(organizador, evento, "Solicitud recibida",
                "Tu evento '" + evento.getNombre() + "' quedo PENDIENTE de aprobacion.");
        return evento;
    }

    // ------------------------------------------------------------------
    // Aprobar: si aprueba la AUTORIDAD se crea el paso del administrador;
    // si aprueba el ADMINISTRADOR el evento queda APROBADO (sirve para ambos flujos)
    // ------------------------------------------------------------------
    @Override
    public void aprobar(int idAprobacion, int idResponsable) throws BusinessLogicException {
        RegistroAprobacion ap = validarQuePuedeResponder(idAprobacion, idResponsable);
        Evento evento = eventoDAO.load(ap.getEventoRelacionado().getIdEvento());

        // Paso 1 aprobado -> el sistema identifica al administrador de la oficina duena del espacio
        RegistroAprobacion pasoAdministrador = null;
        if (ap.getTipoAprobacion() == TipoAprobacion.AUTORIDAD) {
            int idAdmin = aprobacionDAO.obtenerAdministradorDeEspacio(evento.getEspacioEvento().getIdEspacio());
            if (idAdmin <= 0) {
                throw new BusinessLogicException("La oficina duena del espacio no tiene administrador asignado.");
            }
            pasoAdministrador = nuevaAprobacion(evento, TipoAprobacion.ADMINISTRADOR_ESPACIO, idAdmin);
        }

        TransaccionalContext tx = new TransaccionalContext();
        try {
            tx.iniciarTransaccion();
            aprobacionDAO.actualizarEstadoAprobacion(idAprobacion, EstadoAprobacion.APROBADO, null, tx.getConexion());
            if (pasoAdministrador != null) {
                aprobacionDAO.save(pasoAdministrador, tx.getConexion());                          // paso 2
            } else {
                eventoDAO.cambiarEstado(evento.getIdEvento(), TipoEstadoEvento.APROBADO, tx.getConexion());
            }
            auditoriaBL.registrarAccion(AuditoriaBL.USUARIO_SISTEMA, "APROBAR_" + ap.getTipoAprobacion(),
                    "RegistroAprobacion", idAprobacion, EstadoAprobacion.PENDIENTE.name(), EstadoAprobacion.APROBADO.name(),
                    "Evento " + evento.getIdEvento() + " aprobado por el asistente " + idResponsable, tx.getConexion());
            tx.confirmarTransaccion();
        } catch (Exception e) {
            tx.deshacerTransaccion();
            throw new BusinessLogicException("No se pudo registrar la aprobacion: " + e.getMessage(), e);
        } finally {
            tx.cerrarConexion();
        }

        if (pasoAdministrador == null) {
            notificarOrganizador(evento, "Evento aprobado",
                    "Tu evento '" + evento.getNombre() + "' fue APROBADO y ya es publico.");
        }
    }

    // ------------------------------------------------------------------
    // Rechazo (en cualquiera de los dos pasos)
    // ------------------------------------------------------------------
    @Override
    public void rechazar(int idAprobacion, int idResponsable, String motivo) throws BusinessLogicException {
        if (motivo == null || motivo.isBlank()) {
            throw new BusinessLogicException("Debe indicar el motivo del rechazo.");
        }
        RegistroAprobacion ap = validarQuePuedeResponder(idAprobacion, idResponsable);
        Evento evento = eventoDAO.load(ap.getEventoRelacionado().getIdEvento());

        TransaccionalContext tx = new TransaccionalContext();
        try {
            tx.iniciarTransaccion();
            aprobacionDAO.actualizarEstadoAprobacion(idAprobacion, EstadoAprobacion.RECHAZADO, motivo.trim(), tx.getConexion());
            eventoDAO.cambiarEstado(evento.getIdEvento(), TipoEstadoEvento.RECHAZADO, tx.getConexion());
            auditoriaBL.registrarAccion(AuditoriaBL.USUARIO_SISTEMA, "RECHAZAR_" + ap.getTipoAprobacion(),
                    "RegistroAprobacion", idAprobacion, EstadoAprobacion.PENDIENTE.name(), EstadoAprobacion.RECHAZADO.name(),
                    "Evento " + evento.getIdEvento() + ": " + motivo.trim(), tx.getConexion());
            tx.confirmarTransaccion();
        } catch (Exception e) {
            tx.deshacerTransaccion();
            throw new BusinessLogicException("No se pudo registrar el rechazo: " + e.getMessage(), e);
        } finally {
            tx.cerrarConexion();
        }

        notificarOrganizador(evento, "Evento rechazado",
                "Tu evento '" + evento.getNombre() + "' fue RECHAZADO. Motivo: " + motivo.trim());
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------
    @Override
    public List<RegistroAprobacion> listarPendientesDe(int idResponsable) {
        List<RegistroAprobacion> pendientes = new ArrayList<>();
        for (RegistroAprobacion ap : aprobacionDAO.listAll()) {
            if (ap.getIdResponsable() == idResponsable && ap.getEstadoAprobacion() == EstadoAprobacion.PENDIENTE) {
                pendientes.add(ap);
            }
        }
        return pendientes;
    }

    @Override
    public List<RegistroAprobacion> listarAprobacionesDelEvento(String idEvento) {
        return aprobacionDAO.listarPorEvento(idEvento);
    }

    // ------------------------------------------------------------------
    // Apoyo
    // ------------------------------------------------------------------
    private RegistroAprobacion validarQuePuedeResponder(int idAprobacion, int idResponsable) throws BusinessLogicException {
        RegistroAprobacion ap = aprobacionDAO.load(idAprobacion);
        if (ap == null) {
            throw new BusinessLogicException("No existe la solicitud de aprobacion " + idAprobacion + ".");
        }
        if (ap.getEstadoAprobacion() != EstadoAprobacion.PENDIENTE) {
            throw new BusinessLogicException("La solicitud " + idAprobacion + " ya fue respondida ("
                    + ap.getEstadoAprobacion() + ").");
        }
        if (ap.getIdResponsable() != idResponsable) {
            throw new BusinessLogicException("Esta solicitud no le corresponde: debe responderla el asistente "
                    + ap.getIdResponsable() + ".");
        }
        return ap;
    }

    private RegistroAprobacion nuevaAprobacion(Evento evento, TipoAprobacion tipo, int idResponsable) {
        RegistroAprobacion ap = new RegistroAprobacion();
        ap.setEventoRelacionado(evento);
        ap.setTipoAprobacion(tipo);
        ap.setEstadoAprobacion(EstadoAprobacion.PENDIENTE);
        ap.setEsObligatoria(true);
        ap.setFechaEmision(LocalDateTime.now());
        ap.setIdResponsable(idResponsable);
        return ap;
    }

    private void validarDatosEvento(Evento evento) throws BusinessLogicException {
        if (evento == null) {
            throw new BusinessLogicException("El evento no puede ser nulo.");
        }
        if (evento.getIdEvento() == null || evento.getIdEvento().isBlank() || evento.getIdEvento().length() > 20) {
            throw new BusinessLogicException("El codigo del evento es obligatorio (maximo 20 caracteres).");
        }
        if (evento.getNombre() == null || evento.getNombre().isBlank()) {
            throw new BusinessLogicException("El nombre del evento es obligatorio.");
        }
        if (evento.getTipoEvento() == null || evento.getTipoModalidad() == null) {
            throw new BusinessLogicException("El tipo y la modalidad del evento son obligatorios.");
        }
        if (evento.getFecha() == null || evento.getHoraInicio() == null || evento.getHoraFin() == null) {
            throw new BusinessLogicException("La fecha y las horas del evento son obligatorias.");
        }
        if (!evento.getHoraFin().isAfter(evento.getHoraInicio())) {
            throw new BusinessLogicException("La hora de fin debe ser posterior a la de inicio.");
        }
        if (ReglasReserva.excedeDuracionMaxima(evento.getHoraInicio(), evento.getHoraFin())) {
            throw new BusinessLogicException(ReglasReserva.MENSAJE_DURACION);
        }
        if (LocalDateTime.of(evento.getFecha(), evento.getHoraInicio()).isBefore(LocalDateTime.now())) {
            throw new BusinessLogicException("No se puede solicitar un evento en una fecha pasada.");
        }
        if (evento.getEspacioEvento() == null || evento.getOrganizador() == null) {
            throw new BusinessLogicException("El evento debe tener espacio y organizador.");
        }
    }

    /** Las notificaciones no deben tumbar el flujo: si fallan solo se avisa por consola. */
    private void notificar(Organizador destinatario, Evento evento, String asunto, String mensaje) {
        try {
            notificacionBL.enviarNotificacion(asunto, mensaje, destinatario, evento);
        } catch (Exception e) {
            System.err.println("Aviso: no se pudo registrar la notificacion: " + e.getMessage());
        }
    }

    private void notificarOrganizador(Evento evento, String asunto, String mensaje) {
        try {
            notificar(organizadorBL.obtenerPorId(evento.getOrganizador().getIdAsistente()), evento, asunto, mensaje);
        } catch (BusinessLogicException e) {
            System.err.println("Aviso: " + e.getMessage());
        }
    }
}