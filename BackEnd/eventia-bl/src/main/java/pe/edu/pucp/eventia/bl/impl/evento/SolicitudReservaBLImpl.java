package pe.edu.pucp.eventia.bl.impl.evento;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.evento.SolicitudReservaBL;
import pe.edu.pucp.eventia.dao.evento.SolicitudDAO;
import pe.edu.pucp.eventia.dao.impl.evento.SolicitudDAOImpl;
import pe.edu.pucp.eventia.dao.impl.notificacion.BandejaNotificacionDAOImpl;
import pe.edu.pucp.eventia.dao.notificacion.BandejaNotificacionDAO;
import pe.edu.pucp.eventia.model.evento.DestinatarioAviso;
import pe.edu.pucp.eventia.model.evento.EspacioReservable;
import pe.edu.pucp.eventia.model.evento.ResultadoSolicitud;
import pe.edu.pucp.eventia.model.evento.SolicitudDetalle;
import pe.edu.pucp.eventia.model.evento.SolicitudReserva;
import pe.edu.pucp.eventia.model.evento.SolicitudResumen;
import pe.edu.pucp.eventia.model.enums.TipoModalidad;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SolicitudReservaBLImpl implements SolicitudReservaBL {

    private static final Logger LOG = Logger.getLogger(SolicitudReservaBLImpl.class.getName());
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final SolicitudDAO solicitudDAO;
    private final BandejaNotificacionDAO notificacionDAO;

    public SolicitudReservaBLImpl() {
        this(new SolicitudDAOImpl(), new BandejaNotificacionDAOImpl());
    }

    public SolicitudReservaBLImpl(SolicitudDAO solicitudDAO, BandejaNotificacionDAO notificacionDAO) {
        this.solicitudDAO = solicitudDAO;
        this.notificacionDAO = notificacionDAO;
    }

    @Override
    public List<EspacioReservable> listarEspacios(LocalDate fecha) throws BLException {
        try {
            return solicitudDAO.listarEspaciosReservables(fecha);
        } catch (SQLException ex) {
            throw traducir(ex, "No se pudieron listar los espacios.");
        }
    }

    @Override
    public ResultadoSolicitud registrar(SolicitudReserva solicitud) throws BLException {
        SolicitudReserva s = validar(solicitud, false);
        ResultadoSolicitud resultado;
        try {
            resultado = solicitudDAO.registrar(s);
        } catch (SQLException ex) {
            throw traducir(ex, "No se pudo registrar la solicitud.");
        }

        // Contrato C5: avisos con el DAO de notificaciones de I5.
        String cuando = s.fecha().format(FECHA) + " de " + s.horaInicio() + " a " + s.horaFin();
        String id = resultado.idEvento();
        for (DestinatarioAviso d : destinatarios(id)) {
            switch (d.rol()) {
                case "ORGANIZADOR" -> avisar(d, "Solicitud de reserva registrada",
                        "Registramos tu solicitud " + id + " para «" + s.nombre() + "» (" + cuando + "). "
                                + (resultado.enConflicto() > 0 ? "El horario se cruza con otra reserva: la decidirá quien apruebe. " : "")
                                + "Puedes ver su avance en el seguimiento.",
                        id, "solicitudes/seguimiento/" + id, "bi-receipt");
                case "AUTORIDAD" -> {
                    if ("AUTORIDAD".equals(resultado.tipoAprobacion())) {
                        avisar(d, "Nueva solicitud por revisar",
                                "«" + s.nombre() + "» (" + cuando + ") espera tu visto bueno." + textoConflicto(resultado, s),
                                id, "aprobaciones/autoridad/listar", "bi-patch-check");
                    }
                }
                case "ADMINISTRADOR" -> {
                    if ("ADMINISTRADOR_ESPACIO".equals(resultado.tipoAprobacion())) {
                        avisar(d, "Nueva reserva de espacio por aprobar",
                                "«" + s.nombre() + "» (" + cuando + ") espera la aprobación del espacio." + textoConflicto(resultado, s),
                                id, "aprobaciones/administrador/listar", "bi-check2-square");
                    }
                }
                default -> { }
            }
        }
        return resultado;
    }

    @Override
    public SolicitudDetalle actualizar(SolicitudReserva solicitud) throws BLException {
        SolicitudReserva s = validar(solicitud, true);
        try {
            solicitudDAO.actualizar(s);
        } catch (SQLException ex) {
            throw traducir(ex, "No se pudo actualizar la solicitud.");
        }
        SolicitudDetalle detalle = obtener(s.idEvento());

        // Quien tiene pendiente la revision debe saber que la solicitud cambio.
        boolean esAutoridad = detalle.pasos().stream()
                .anyMatch(p -> "PENDIENTE".equals(p.estado()) && "AUTORIDAD".equals(p.tipoAprobacion()));
        for (DestinatarioAviso d : destinatarios(s.idEvento())) {
            boolean aprobadorPendiente = esAutoridad ? "AUTORIDAD".equals(d.rol()) : "ADMINISTRADOR".equals(d.rol());
            if (aprobadorPendiente) {
                avisar(d, "Solicitud actualizada",
                        "El organizador modificó «" + detalle.nombre() + "» antes de tu revisión.",
                        s.idEvento(), esAutoridad ? "aprobaciones/autoridad/listar" : "aprobaciones/administrador/listar",
                        "bi-pencil-square");
            }
        }
        return detalle;
    }

    @Override
    public List<SolicitudResumen> listarMias(String identificador) throws BLException {
        if (identificador == null || identificador.isBlank()) {
            throw new ValidacionException("El parametro 'organizador' es requerido.");
        }
        try {
            return solicitudDAO.listarDeOrganizador(identificador.trim());
        } catch (SQLException ex) {
            throw traducir(ex, "No se pudieron listar tus solicitudes.");
        }
    }

    @Override
    public SolicitudDetalle obtener(String idEvento) throws BLException {
        if (idEvento == null || idEvento.isBlank()) {
            throw new ValidacionException("El codigo del evento es requerido.");
        }
        try {
            SolicitudDetalle detalle = solicitudDAO.obtener(idEvento.trim());
            if (detalle == null) {
                throw new NoEncontradoException("No existe el evento " + idEvento.trim() + ".");
            }
            return detalle;
        } catch (SQLException ex) {
            throw traducir(ex, "No se pudo obtener la solicitud.");
        }
    }

    // -----------------------------------------------------------------
    // Validaciones que no necesitan la base de datos. Las que si la
    // necesitan (capacidad del espacio, mantenimiento, oportunidad...)
    // las hace el procedimiento y llegan como SIGNAL '45000'.
    // -----------------------------------------------------------------
    static SolicitudReserva validar(SolicitudReserva s, boolean esEdicion) throws ValidacionException {
        if (s == null) throw new ValidacionException("Los datos de la solicitud son requeridos.");
        if (esEdicion && (s.idEvento() == null || s.idEvento().isBlank()))
            throw new ValidacionException("El codigo del evento es requerido.");
        if (s.identificador() == null || s.identificador().isBlank())
            throw new ValidacionException("El identificador del organizador es requerido.");
        if (s.idEspacio() <= 0) throw new ValidacionException("Selecciona un espacio.");
        if (s.fecha() == null || s.horaInicio() == null || s.horaFin() == null)
            throw new ValidacionException("Indica la fecha y el horario del evento.");
        if (!s.horaFin().isAfter(s.horaInicio()))
            throw new ValidacionException("La hora de fin debe ser posterior a la hora de inicio.");
        if (ReglasReserva.excedeDuracionMaxima(s.horaInicio(), s.horaFin()))
            throw new ValidacionException(ReglasReserva.MENSAJE_DURACION);
        if (s.capacidad() <= 0) throw new ValidacionException("La capacidad del evento debe ser mayor que cero.");
        if (s.nombre() == null || s.nombre().isBlank()) throw new ValidacionException("Ingresa el título del evento.");
        if (s.nombre().trim().length() > 150) throw new ValidacionException("El título admite como máximo 150 caracteres.");
        if (s.descripcion() == null || textoPlano(s.descripcion()).isBlank())
            throw new ValidacionException("Ingresa una descripción del evento.");
        if (s.tipoEvento() == null) throw new ValidacionException("Selecciona el tipo de evento.");
        if (s.modalidad() == null) throw new ValidacionException("Selecciona la modalidad.");

        String url = s.urlTransmision() == null ? "" : s.urlTransmision().trim();
        if (s.modalidad() != TipoModalidad.PRESENCIAL && url.isEmpty())
            throw new ValidacionException("Los eventos virtuales o híbridos necesitan la URL de la transmisión.");
        if (!url.isEmpty() && !(url.startsWith("http://") || url.startsWith("https://")))
            throw new ValidacionException("La URL de la transmisión debe empezar con http:// o https://.");
        if (url.length() > 255) throw new ValidacionException("La URL admite como máximo 255 caracteres.");

        // Requisitos: sin vacios ni repetidos, cada uno hasta 200 caracteres.
        LinkedHashSet<String> requisitos = new LinkedHashSet<>();
        if (s.requisitos() != null) {
            for (String r : s.requisitos()) {
                if (r == null || r.isBlank()) continue;
                String limpio = r.trim().replace("\n", " ");
                if (limpio.length() > 200) throw new ValidacionException("Cada requisito admite como máximo 200 caracteres.");
                requisitos.add(limpio);
            }
        }

        return new SolicitudReserva(
                s.idEvento() == null ? null : s.idEvento().trim(), s.identificador().trim(), s.idEspacio(),
                s.fecha(), s.horaInicio(), s.horaFin(), s.capacidad(), s.nombre().trim(), s.descripcion(),
                s.tipoEvento(), s.modalidad(), url.isEmpty() ? null : url, new ArrayList<>(requisitos),
                s.justificacionConflicto() == null ? null : s.justificacionConflicto().trim());
    }

    private static String textoPlano(String html) {
        return html.replaceAll("<[^>]*>", "").replace("&nbsp;", " ").trim();
    }

    private static String textoConflicto(ResultadoSolicitud r, SolicitudReserva s) {
        if (r.enConflicto() == 0) return "";
        String justificacion = s.justificacionConflicto() == null || s.justificacionConflicto().isBlank()
                ? "" : " Justificación del organizador: " + s.justificacionConflicto();
        return " Ojo: el horario se cruza con " + r.enConflicto() + " reserva(s)." + justificacion;
    }

    private List<DestinatarioAviso> destinatarios(String idEvento) {
        try {
            return solicitudDAO.destinatarios(idEvento);
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "No se pudieron obtener los destinatarios de " + idEvento, ex);
            return List.of();
        }
    }

    /** Un aviso que no se pudo enviar no debe deshacer la solicitud: solo se registra en el log. */
    private void avisar(DestinatarioAviso d, String asunto, String mensaje, String idEvento, String enlace, String icono) {
        try {
            notificacionDAO.notificar(d.idAsistente(), asunto, mensaje, idEvento, enlace, icono, d.rolNotificacion());
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "No se pudo enviar la notificacion: " + asunto, ex);
        }
    }

    /** Los SIGNAL de los procedimientos traen un mensaje pensado para el usuario. */
    static BLException traducir(SQLException ex, String mensajeGeneral) {
        if ("45000".equals(ex.getSQLState()) || ex.getErrorCode() == 1644) {
            // Algunos drivers anteponen "(conn=12) " al mensaje del SIGNAL: se quita.
            String mensaje = ex.getMessage() == null ? "" : ex.getMessage().replaceFirst("^\\(conn=\\d+\\)\\s*", "");
            return mensaje != null && mensaje.startsWith("No existe")
                    ? new NoEncontradoException(mensaje)
                    : new ValidacionException(mensaje);
        }
        LOG.log(Level.SEVERE, mensajeGeneral, ex);
        return new BLException(mensajeGeneral, ex);
    }
}
