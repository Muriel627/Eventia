package pe.edu.pucp.eventia.bl.impl.aprobacion;

import pe.edu.pucp.eventia.bl.auditoria.AuditoriaBL;
import pe.edu.pucp.eventia.bl.aprobacion.RegistroAprobacionBL;
import pe.edu.pucp.eventia.bl.impl.auditoria.AuditoriaBLImpl;
import pe.edu.pucp.eventia.dao.aprobacion.RegistroAprobacionDAO;
import pe.edu.pucp.eventia.dao.impl.aprobacion.RegistroAprobacionDAOImpl;
import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.model.enums.EstadoAprobacion;

import java.time.LocalDateTime;
import java.util.List;

public class RegistroAprobacionBLImpl implements RegistroAprobacionBL {

    private final RegistroAprobacionDAO aprobacionDAO;
    private final AuditoriaBL auditoriaBL;

    public RegistroAprobacionBLImpl() {
        this.aprobacionDAO = new RegistroAprobacionDAOImpl();
        this.auditoriaBL = new AuditoriaBLImpl();
    }

    public RegistroAprobacionBLImpl(RegistroAprobacionDAO aprobacionDAO, AuditoriaBL auditoriaBL) {
        this.aprobacionDAO = aprobacionDAO;
        this.auditoriaBL = auditoriaBL;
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
                    guardado.getEventoRelacionado() != null && guardado.getEventoRelacionado().getOrganizador() != null ? 1 : 0,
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
                    1,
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
                    1,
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

        aprobacionDAO.registrarDecision(idAprobacion, decision.toUpperCase(), motivo, idResponsable);

        if (auditoriaBL != null) {
            String accion = (actual.getTipoAprobacion() != null && actual.getTipoAprobacion().name().equals("AUTORIDAD")
                    ? "VISTO_BUENO_" : "ESPACIO_") + decision.toUpperCase();
            String idEv = actual.getEventoRelacionado() != null ? actual.getEventoRelacionado().getIdEvento() : String.valueOf(idAprobacion);
            auditoriaBL.registrarAccion(
                    idResponsable != null ? idResponsable : 1,
                    accion,
                    "EVENTO",
                    idAprobacion,
                    "PENDIENTE",
                    decision.toUpperCase(),
                    motivo != null ? motivo.trim() : "Decision registrada por " + (idResponsable != null ? idResponsable : "usuario")
            );
        }

        return aprobacionDAO.obtenerDetalle(idAprobacion);
    }
}
