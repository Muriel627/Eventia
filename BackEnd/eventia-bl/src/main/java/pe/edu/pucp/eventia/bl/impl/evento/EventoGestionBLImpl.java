package pe.edu.pucp.eventia.bl.impl.evento;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.evento.EventoGestionBL;
import pe.edu.pucp.eventia.bl.evento.SolicitudReservaBL;
import pe.edu.pucp.eventia.dao.evento.PonenteDAO;
import pe.edu.pucp.eventia.dao.evento.SolicitudDAO;
import pe.edu.pucp.eventia.dao.impl.evento.PonenteDAOImpl;
import pe.edu.pucp.eventia.dao.impl.evento.SolicitudDAOImpl;
import pe.edu.pucp.eventia.dao.impl.notificacion.BandejaNotificacionDAOImpl;
import pe.edu.pucp.eventia.dao.notificacion.BandejaNotificacionDAO;
import pe.edu.pucp.eventia.model.evento.DestinatarioAviso;
import pe.edu.pucp.eventia.model.evento.Ponente;
import pe.edu.pucp.eventia.model.evento.SolicitudDetalle;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EventoGestionBLImpl implements EventoGestionBL {

    private static final Logger LOG = Logger.getLogger(EventoGestionBLImpl.class.getName());
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Foto del ponente: hasta 2 MB (la columna MEDIUMBLOB admite 16 MB). */
    public static final int TAMANO_MAXIMO_FOTO = 2 * 1024 * 1024;

    private final SolicitudDAO solicitudDAO;
    private final PonenteDAO ponenteDAO;
    private final BandejaNotificacionDAO notificacionDAO;
    private final pe.edu.pucp.eventia.bl.auditoria.AuditoriaBL auditoriaBL =
            new pe.edu.pucp.eventia.bl.impl.auditoria.AuditoriaBLImpl();
    private final SolicitudReservaBL solicitudBL;

    public EventoGestionBLImpl() {
        this(new SolicitudDAOImpl(), new PonenteDAOImpl(), new BandejaNotificacionDAOImpl());
    }

    public EventoGestionBLImpl(SolicitudDAO solicitudDAO, PonenteDAO ponenteDAO, BandejaNotificacionDAO notificacionDAO) {
        this.solicitudDAO = solicitudDAO;
        this.ponenteDAO = ponenteDAO;
        this.notificacionDAO = notificacionDAO;
        this.solicitudBL = new SolicitudReservaBLImpl(solicitudDAO, notificacionDAO);
    }

    // =================================================================
    // Cancelar
    // =================================================================
    @Override
    public SolicitudDetalle cancelar(String idEvento, String identificador, boolean porAdministrador, String motivo)
            throws BLException {
        requerido(idEvento, "El codigo del evento es requerido.");
        requerido(identificador, "El parametro 'usuario' es requerido.");
        if (motivo == null || motivo.trim().length() < 5) {
            throw new ValidacionException("Indica el motivo de la cancelación (al menos 5 caracteres).");
        }

        // Los inscritos se leen ANTES: al cancelar, sus inscripciones dejan de estar vigentes.
        List<DestinatarioAviso> destinatarios = destinatarios(idEvento.trim());
        String estadoAnterior;
        try {
            estadoAnterior = solicitudDAO.cancelar(idEvento.trim(), identificador.trim(), porAdministrador, motivo.trim());
        } catch (SQLException ex) {
            throw SolicitudReservaBLImpl.traducir(ex, "No se pudo cancelar el evento.");
        }

        SolicitudDetalle evento = solicitudBL.obtener(idEvento.trim());
        boolean eraSolicitud = "PENDIENTE".equals(estadoAnterior);
        auditoriaBL.registrarAccionDeEvento(identificador, eraSolicitud ? "SOLICITUD_RETIRADA" : "EVENTO_CANCELADO",
                evento.idEvento(), estadoAnterior, evento.estado(), motivo.trim());
        String nombre = "«" + evento.nombre() + "» del " + evento.fecha().format(FECHA);

        for (DestinatarioAviso d : destinatarios) {
            switch (d.rol()) {
                case "ORGANIZADOR" -> avisar(d,
                        porAdministrador ? "Tu evento fue cancelado" : (eraSolicitud ? "Solicitud retirada" : "Cancelaste tu evento"),
                        (porAdministrador ? "La administración canceló " : "Se canceló ") + nombre + ". Motivo: " + motivo.trim()
                                + (porAdministrador ? " Puedes reprogramarlo desde el enlace." : ""),
                        evento.idEvento(),
                        porAdministrador ? "eventos/reprogramar/" + evento.idEvento() : "solicitudes/seguimiento/" + evento.idEvento(),
                        "bi-x-octagon");
                case "INSCRITO" -> avisar(d, "Evento cancelado",
                        nombre + " fue cancelado. Motivo: " + motivo.trim() + " Tu inscripción quedó anulada.",
                        evento.idEvento(), "eventos/ver/" + evento.idEvento(), "bi-x-octagon");
                case "ADMINISTRADOR" -> {
                    if (!porAdministrador) {
                        avisar(d, eraSolicitud ? "Solicitud retirada" : "Evento cancelado por el organizador",
                                nombre + " ya no usará " + evento.espacio() + ". Motivo: " + motivo.trim(),
                                evento.idEvento(), "aprobaciones/administrador/listar", "bi-calendar-x");
                    }
                }
                default -> { }
            }
        }
        return evento;
    }

    // =================================================================
    // Reprogramar
    // =================================================================
    @Override
    public SolicitudDetalle reprogramar(String idEvento, String identificador, boolean porAdministrador, int idEspacio,
                                        LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String motivo)
            throws BLException {
        requerido(idEvento, "El codigo del evento es requerido.");
        requerido(identificador, "El parametro 'usuario' es requerido.");
        if (idEspacio <= 0) throw new ValidacionException("Selecciona el espacio.");
        if (fecha == null || horaInicio == null || horaFin == null)
            throw new ValidacionException("Indica la nueva fecha y el nuevo horario.");
        if (!horaFin.isAfter(horaInicio))
            throw new ValidacionException("La hora de fin debe ser posterior a la hora de inicio.");
        if (ReglasReserva.excedeDuracionMaxima(horaInicio, horaFin))
            throw new ValidacionException(ReglasReserva.MENSAJE_DURACION);
        if (motivo == null || motivo.trim().length() < 5)
            throw new ValidacionException("Indica el motivo de la reprogramación (al menos 5 caracteres).");

        String estadoAntes = solicitudBL.obtener(idEvento.trim()).estado();
        String tipoNuevoPaso;
        try {
            tipoNuevoPaso = solicitudDAO.reprogramar(idEvento.trim(), identificador.trim(), porAdministrador,
                    idEspacio, fecha, horaInicio, horaFin, motivo.trim());
        } catch (SQLException ex) {
            throw SolicitudReservaBLImpl.traducir(ex, "No se pudo reprogramar el evento.");
        }

        SolicitudDetalle evento = solicitudBL.obtener(idEvento.trim());
        auditoriaBL.registrarAccionDeEvento(identificador, "EVENTO_REPROGRAMADO", evento.idEvento(),
                estadoAntes, evento.estado(), motivo.trim());
        String nuevo = "el " + evento.fecha().format(FECHA) + " de " + evento.horaInicio() + " a " + evento.horaFin()
                + " en " + evento.espacio();

        for (DestinatarioAviso d : destinatarios(evento.idEvento())) {
            switch (d.rol()) {
                case "ORGANIZADOR" -> avisar(d, "Evento reprogramado",
                        "«" + evento.nombre() + "» se reprogramó para " + nuevo + ". Vuelve a pasar por aprobación. Motivo: " + motivo.trim(),
                        evento.idEvento(), "solicitudes/seguimiento/" + evento.idEvento(), "bi-calendar2-week");
                case "INSCRITO" -> avisar(d, "Evento reprogramado",
                        "«" + evento.nombre() + "» cambió: ahora es " + nuevo + ". Te avisaremos cuando se confirme.",
                        evento.idEvento(), "eventos/ver/" + evento.idEvento(), "bi-calendar2-week");
                case "AUTORIDAD" -> {
                    if ("AUTORIDAD".equals(tipoNuevoPaso)) {
                        avisar(d, "Evento reprogramado por revisar",
                                "«" + evento.nombre() + "» se reprogramó para " + nuevo + " y espera tu visto bueno.",
                                evento.idEvento(), "aprobaciones/autoridad/listar", "bi-patch-check");
                    }
                }
                case "ADMINISTRADOR" -> {
                    if ("ADMINISTRADOR_ESPACIO".equals(tipoNuevoPaso)) {
                        avisar(d, "Evento reprogramado por aprobar",
                                "«" + evento.nombre() + "» se reprogramó para " + nuevo + " y espera la aprobación del espacio.",
                                evento.idEvento(), "aprobaciones/administrador/listar", "bi-check2-square");
                    }
                }
                default -> { }
            }
        }
        return evento;
    }

    // =================================================================
    // Ponentes
    // =================================================================
    @Override
    public List<Ponente> listarPonentes(String idEvento) throws BLException {
        requerido(idEvento, "El codigo del evento es requerido.");
        try {
            return ponenteDAO.listarPorEvento(idEvento.trim());
        } catch (SQLException ex) {
            throw SolicitudReservaBLImpl.traducir(ex, "No se pudieron listar los ponentes.");
        }
    }

    @Override
    public Ponente obtenerPonente(int idPonente) throws BLException {
        try {
            Ponente p = ponenteDAO.obtener(idPonente);
            if (p == null) throw new NoEncontradoException("No existe el ponente " + idPonente + ".");
            return p;
        } catch (SQLException ex) {
            throw SolicitudReservaBLImpl.traducir(ex, "No se pudo obtener el ponente.");
        }
    }

    @Override
    public Ponente registrarPonente(Ponente ponente) throws BLException {
        Ponente p = validarPonente(ponente);
        requerido(p.idEvento(), "El codigo del evento es requerido.");
        try {
            return obtenerPonente(ponenteDAO.insertar(p));
        } catch (SQLException ex) {
            throw SolicitudReservaBLImpl.traducir(ex, "No se pudo registrar el ponente.");
        }
    }

    @Override
    public Ponente actualizarPonente(Ponente ponente, boolean quitarFoto) throws BLException {
        Ponente p = validarPonente(ponente);
        if (p.idPonente() <= 0) throw new ValidacionException("El ponente a actualizar no es válido.");
        try {
            ponenteDAO.actualizar(p, quitarFoto);
            return obtenerPonente(p.idPonente());
        } catch (SQLException ex) {
            throw SolicitudReservaBLImpl.traducir(ex, "No se pudo actualizar el ponente.");
        }
    }

    @Override
    public void eliminarPonente(int idPonente) throws BLException {
        try {
            ponenteDAO.eliminar(idPonente);
        } catch (SQLException ex) {
            throw SolicitudReservaBLImpl.traducir(ex, "No se pudo eliminar el ponente.");
        }
    }

    private static Ponente validarPonente(Ponente p) throws ValidacionException {
        if (p == null) throw new ValidacionException("Los datos del ponente son requeridos.");
        if (p.nombre() == null || p.nombre().isBlank()) throw new ValidacionException("Ingresa el nombre del ponente.");
        if (p.nombre().trim().length() > 120) throw new ValidacionException("El nombre admite como máximo 120 caracteres.");
        if (p.afiliacion() != null && p.afiliacion().trim().length() > 150)
            throw new ValidacionException("La afiliación admite como máximo 150 caracteres.");
        if (p.foto() != null) {
            if (p.foto().length > TAMANO_MAXIMO_FOTO) throw new ValidacionException("La foto no puede pesar más de 2 MB.");
            if (p.fotoTipo() == null || !p.fotoTipo().startsWith("image/"))
                throw new ValidacionException("La foto debe ser una imagen (PNG, JPG o WEBP).");
        }
        return new Ponente(p.idPonente(), p.idEvento() == null ? null : p.idEvento().trim(), p.nombre().trim(),
                p.afiliacion() == null ? null : p.afiliacion().trim(),
                p.biografia() == null ? null : p.biografia().trim(), p.foto(), p.fotoTipo());
    }

    private static void requerido(String valor, String mensaje) throws ValidacionException {
        if (valor == null || valor.isBlank()) throw new ValidacionException(mensaje);
    }

    private List<DestinatarioAviso> destinatarios(String idEvento) {
        try {
            return solicitudDAO.destinatarios(idEvento);
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "No se pudieron obtener los destinatarios de " + idEvento, ex);
            return List.of();
        }
    }

    private void avisar(DestinatarioAviso d, String asunto, String mensaje, String idEvento, String enlace, String icono) {
        try {
            notificacionDAO.notificar(d.idAsistente(), asunto, mensaje, idEvento, enlace, icono, d.rolNotificacion());
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "No se pudo enviar la notificacion: " + asunto, ex);
        }
    }
}
