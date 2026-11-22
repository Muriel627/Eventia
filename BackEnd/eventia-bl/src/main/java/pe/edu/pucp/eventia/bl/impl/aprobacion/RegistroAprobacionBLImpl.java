package pe.edu.pucp.eventia.bl.impl.aprobacion;

import pe.edu.pucp.eventia.bl.auditoria.AuditoriaBL;
import pe.edu.pucp.eventia.bl.aprobacion.RegistroAprobacionBL;
import pe.edu.pucp.eventia.bl.impl.auditoria.AuditoriaBLImpl;
import pe.edu.pucp.eventia.dao.aprobacion.RegistroAprobacionDAO;
import pe.edu.pucp.eventia.dao.impl.aprobacion.RegistroAprobacionDAOImpl;
import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.model.enums.EstadoAprobacion;

import pe.edu.pucp.eventia.dao.evento.SolicitudDAO;
import pe.edu.pucp.eventia.dao.acta.GestionActaDAO;
import pe.edu.pucp.eventia.dao.impl.acta.GestionActaDAOImpl;
import pe.edu.pucp.eventia.dao.impl.evento.SolicitudDAOImpl;
import pe.edu.pucp.eventia.dao.impl.notificacion.BandejaNotificacionDAOImpl;
import pe.edu.pucp.eventia.dao.notificacion.BandejaNotificacionDAO;
import pe.edu.pucp.eventia.model.evento.DestinatarioAviso;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RegistroAprobacionBLImpl implements RegistroAprobacionBL {

    private final RegistroAprobacionDAO aprobacionDAO;
    private final AuditoriaBL auditoriaBL;
    private final SolicitudDAO solicitudDAO;
    private final BandejaNotificacionDAO notificacionDAO;
    private final GestionActaDAO actaDAO = new GestionActaDAOImpl();

    private static final Logger LOG = Logger.getLogger(RegistroAprobacionBLImpl.class.getName());

    public RegistroAprobacionBLImpl() {
        this(new RegistroAprobacionDAOImpl(), new AuditoriaBLImpl(), new SolicitudDAOImpl(), new BandejaNotificacionDAOImpl());
    }

    public RegistroAprobacionBLImpl(RegistroAprobacionDAO aprobacionDAO, AuditoriaBL auditoriaBL) {
        this(aprobacionDAO, auditoriaBL, new SolicitudDAOImpl(), new BandejaNotificacionDAOImpl());
    }

    public RegistroAprobacionBLImpl(RegistroAprobacionDAO aprobacionDAO, AuditoriaBL auditoriaBL,
                                    SolicitudDAO solicitudDAO, BandejaNotificacionDAO notificacionDAO) {
        this.aprobacionDAO = aprobacionDAO;
        this.auditoriaBL = auditoriaBL;
        this.solicitudDAO = solicitudDAO;
        this.notificacionDAO = notificacionDAO;
    }

    @Override
    public RegistroAprobacion registrarAprobacion(RegistroAprobacion aprobacion) {
        if (aprobacion == null) {
            throw new IllegalArgumentException("El registro de aprobación no puede ser nulo.");
        }
        if (aprobacion.getFechaEmision() == null) {
            aprobacion.setFechaEmision(LocalDateTime.now());
        }
        if (aprobacion.getEstadoAprobacion() == null) {
            aprobacion.setEstadoAprobacion(EstadoAprobacion.PENDIENTE);
        }

        RegistroAprobacion guardado = aprobacionDAO.save(aprobacion);

        if (auditoriaBL != null && guardado != null) {
            auditoriaBL.registrarAccion(
                    AuditoriaBL.USUARIO_SISTEMA,
                    "REGISTRAR_APROBACION",
                    "RegistroAprobacion",
                    guardado.getIdAprobacion(),
                    "INICIAL",
                    guardado.getEstadoAprobacion().name(),
                    "Solicitud de aprobación emitida para evento"
            );
        }
        return guardado;
    }

    @Override
    public boolean aprobarSolicitud(int idAprobacion) {
        RegistroAprobacion ap = aprobacionDAO.load(idAprobacion);
        if (ap == null) {
            System.err.println("No se encontró aprobación con ID: " + idAprobacion);
            return false;
        }

        String estadoAnterior = ap.getEstadoAprobacion() != null ? ap.getEstadoAprobacion().name() : "PENDIENTE";
        boolean exito = ap.aprobar();
        if (!exito) {
            System.err.println("La aprobación no se encuentra en estado PENDIENTE.");
            return false;
        }

        boolean actualizado = aprobacionDAO.actualizarEstadoAprobacion(idAprobacion, EstadoAprobacion.APROBADO, null);
        if (actualizado && auditoriaBL != null) {
            auditoriaBL.registrarAccion(
                    AuditoriaBL.USUARIO_SISTEMA,
                    "APROBAR",
                    "RegistroAprobacion",
                    idAprobacion,
                    estadoAnterior,
                    EstadoAprobacion.APROBADO.name(),
                    "Aprobación concedida por autoridad / administrador"
            );
        }
        return actualizado;
    }

    @Override
    public boolean rechazarSolicitud(int idAprobacion, String motivo) {
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar obligatoriamente un motivo de rechazo.");
        }

        RegistroAprobacion ap = aprobacionDAO.load(idAprobacion);
        if (ap == null) {
            System.err.println("No se encontró aprobación con ID: " + idAprobacion);
            return false;
        }

        String estadoAnterior = ap.getEstadoAprobacion() != null ? ap.getEstadoAprobacion().name() : "PENDIENTE";
        boolean exito = ap.rechazar(motivo);
        if (!exito) {
            System.err.println("La aprobación no se encuentra en estado PENDIENTE.");
            return false;
        }

        boolean actualizado = aprobacionDAO.actualizarEstadoAprobacion(idAprobacion, EstadoAprobacion.RECHAZADO, motivo);
        if (actualizado && auditoriaBL != null) {
            auditoriaBL.registrarAccion(
                    AuditoriaBL.USUARIO_SISTEMA,
                    "RECHAZAR",
                    "RegistroAprobacion",
                    idAprobacion,
                    estadoAnterior,
                    EstadoAprobacion.RECHAZADO.name(),
                    "Motivo de rechazo: " + motivo
            );
        }
        return actualizado;
    }

    @Override
    public RegistroAprobacion obtenerPorId(int idAprobacion) {
        return aprobacionDAO.load(idAprobacion);
    }

    @Override
    public List<RegistroAprobacion> listarPorEvento(String idEvento) {
        return aprobacionDAO.listarPorEvento(idEvento);
    }

    @Override
    public List<RegistroAprobacion> listarTodas() {
        return aprobacionDAO.listAll();
    }

    @Override
    public List<RegistroAprobacion> listarAprobaciones(String tipo, String estado) {
        return aprobacionDAO.listarAprobaciones(tipo, estado);
    }

    @Override
    public RegistroAprobacion obtenerDetalle(int idAprobacion) throws pe.edu.pucp.eventia.bl.error.BLException {
        RegistroAprobacion ap = aprobacionDAO.obtenerDetalle(idAprobacion);
        if (ap == null) {
            throw new pe.edu.pucp.eventia.bl.error.NoEncontradoException("No existe la aprobacion con id " + idAprobacion);
        }
        return ap;
    }

    @Override
    public RegistroAprobacion registrarDecision(int idAprobacion, String decision, String motivo, Integer idResponsable) throws pe.edu.pucp.eventia.bl.error.BLException {
        if (idAprobacion <= 0) {
            throw new pe.edu.pucp.eventia.bl.error.ValidacionException("ID de aprobacion invalido.");
        }
        if (decision == null || (!decision.equalsIgnoreCase("APROBADO") && !decision.equalsIgnoreCase("RECHAZADO"))) {
            throw new pe.edu.pucp.eventia.bl.error.ValidacionException("La decision debe ser APROBADO o RECHAZADO.");
        }
        if (decision.equalsIgnoreCase("RECHAZADO") && (motivo == null || motivo.trim().isEmpty())) {
            throw new pe.edu.pucp.eventia.bl.error.ValidacionException("El motivo de rechazo es obligatorio.");
        }

        RegistroAprobacion actual = aprobacionDAO.load(idAprobacion);
        if (actual == null) {
            throw new pe.edu.pucp.eventia.bl.error.NoEncontradoException("No existe la aprobacion con id " + idAprobacion);
        }

        try {
            aprobacionDAO.registrarDecision(idAprobacion, decision.toUpperCase(), motivo, idResponsable);
        } catch (RuntimeException ex) {
            // Las reglas del procedimiento (SQLSTATE 45000: "ya fue evaluada", "motivo obligatorio"...) son errores
            // del cliente (400), no fallos del servidor (500).
            if (ex.getCause() instanceof java.sql.SQLException sql && "45000".equals(sql.getSQLState())) {
                throw new pe.edu.pucp.eventia.bl.error.ValidacionException(sql.getMessage());
            }
            throw ex;
        }

        RegistroAprobacion detalle = aprobacionDAO.obtenerDetalle(idAprobacion);
        String decisionFinal = decision.toUpperCase();
        String idEvento = idEventoDe(detalle != null ? detalle : actual);

        // Auditoria: UNA sola vez, desde el servidor, con la cuenta de la sesion y el evento real
        // (antes se guardaba el id de la aprobacion como si fuera el numero del evento).
        if (auditoriaBL != null) {
            try {
                boolean esAutoridad = actual.getTipoAprobacion() != null && actual.getTipoAprobacion().name().equals("AUTORIDAD");
                String accion = (esAutoridad ? "VISTO_BUENO_" : "ESPACIO_") + decisionFinal;
                String estadoAnterior = actual.getEstadoAprobacion() != null ? actual.getEstadoAprobacion().name() : "PENDIENTE";
                int numeroEvento = numeroDeEvento(idEvento);
                String entidad = numeroEvento > 0 ? "EVENTO" : "RegistroAprobacion";
                int idEntidad = numeroEvento > 0 ? numeroEvento : idAprobacion;
                String detalleMotivo = motivo != null && !motivo.isBlank() ? motivo.trim()
                        : (decisionFinal.equals("APROBADO") ? (esAutoridad ? "Visto bueno aprobado" : "Uso de espacio aprobado") : "Rechazado");
                auditoriaBL.registrarAccionDeAsistente(idResponsable != null ? idResponsable : 0, accion, entidad,
                        idEntidad, estadoAnterior, decisionFinal, detalleMotivo);
            } catch (RuntimeException ex) {
                LOG.log(Level.SEVERE, "La decision " + idAprobacion + " se guardo pero NO se pudo auditar", ex);
            }
        }

        avisarDecision(detalle != null ? detalle : actual, idEvento, decisionFinal, motivo);
        return detalle;
    }

    // ------------------------------------------------------------------
    // Notificaciones de la decision (RF-10)
    // ------------------------------------------------------------------
    private void avisarDecision(RegistroAprobacion ap, String idEvento, String decision, String motivo) {
        if (idEvento == null || idEvento.isBlank()) return;
        String nombre = ap.getNombreEvento() != null && !ap.getNombreEvento().isBlank() ? ap.getNombreEvento() : idEvento;
        boolean esAutoridad = ap.getTipoAprobacion() != null && ap.getTipoAprobacion().name().equals("AUTORIDAD");
        String seguimiento = "solicitudes/seguimiento/" + idEvento;

        List<DestinatarioAviso> destinatarios;
        try {
            destinatarios = solicitudDAO.destinatarios(idEvento);
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "No se pudieron obtener los destinatarios de " + idEvento, ex);
            return;
        }

        boolean pasaAlAdministrador = false;
        if ("APROBADO".equals(decision) && esAutoridad) {
            pasaAlAdministrador = aprobacionDAO.listarPorEvento(idEvento).stream().anyMatch(a ->
                    a.getTipoAprobacion() != null && a.getTipoAprobacion().name().equals("ADMINISTRADOR_ESPACIO")
                            && a.getEstadoAprobacion() == EstadoAprobacion.PENDIENTE);
        }

        // Aprobación definitiva: el sistema deja listo el borrador del acta de entrada (con el inventario del
        // espacio). El administrador solo lo revisa y lo firma; no tiene que crearla a mano.
        if ("APROBADO".equals(decision) && !pasaAlAdministrador) {
            try {
                actaDAO.generarBorradores(idEvento);
            } catch (SQLException ex) {
                LOG.log(Level.WARNING, "No se pudo generar el borrador del acta de entrada de " + idEvento
                        + " (la tarea programada lo reintentará)", ex);
            }
        }

        for (DestinatarioAviso d : destinatarios) {
            if ("ORGANIZADOR".equals(d.rol())) {
                if ("RECHAZADO".equals(decision)) {
                    avisar(d, "Tu solicitud fue rechazada",
                            "«" + nombre + "» fue rechazada" + (esAutoridad ? " en el visto bueno" : " por el administrador del espacio")
                                    + ". Motivo: " + (motivo == null ? "" : motivo.trim()),
                            idEvento, seguimiento, "bi-x-octagon");
                } else if (pasaAlAdministrador) {
                    avisar(d, "Visto bueno concedido",
                            "«" + nombre + "» recibió el visto bueno de la autoridad. Ahora espera la aprobación del espacio.",
                            idEvento, seguimiento, "bi-patch-check");
                } else {
                    avisar(d, "Tu evento fue aprobado",
                            "«" + nombre + "» fue aprobado. El administrador del espacio generará el acta de entrada antes del evento.",
                            idEvento, seguimiento, "bi-calendar-check");
                }
            } else if ("ADMINISTRADOR".equals(d.rol())) {
                if (pasaAlAdministrador) {
                    avisar(d, "Nueva reserva de espacio por aprobar",
                            "«" + nombre + "» ya tiene el visto bueno de la autoridad y espera la aprobación del espacio.",
                            idEvento, "aprobaciones/administrador/listar", "bi-check2-square");
                } else if ("APROBADO".equals(decision)) {
                    avisar(d, "Acta de entrada lista para firmar",
                            "«" + nombre + "» fue aprobado y el borrador del acta de entrada ya está listo con el inventario"
                                    + " del espacio. Revísalo y fírmalo antes del evento.",
                            idEvento, "actas/recepcion/registrar/" + idEvento, "bi-box-arrow-in-right");
                }
            }
        }
    }

    private void avisar(DestinatarioAviso d, String asunto, String mensaje, String idEvento, String enlace, String icono) {
        try {
            notificacionDAO.notificar(d.idAsistente(), asunto, mensaje, idEvento, enlace, icono, d.rolNotificacion());
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "No se pudo enviar la notificacion: " + asunto, ex);
        }
    }

    private static String idEventoDe(RegistroAprobacion ap) {
        return ap != null && ap.getEventoRelacionado() != null ? ap.getEventoRelacionado().getIdEvento() : null;
    }

    /** "EV-005" -> 5. 0 si no tiene ese formato. */
    private static int numeroDeEvento(String idEvento) {
        if (idEvento == null) return 0;
        try {
            return Integer.parseInt(idEvento.replaceAll("\\D", ""));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
