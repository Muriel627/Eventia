package pe.edu.pucp.eventia.dao.evento;

import pe.edu.pucp.eventia.model.evento.DestinatarioAviso;
import pe.edu.pucp.eventia.model.evento.EspacioReservable;
import pe.edu.pucp.eventia.model.evento.ResultadoSolicitud;
import pe.edu.pucp.eventia.model.evento.SolicitudDetalle;
import pe.edu.pucp.eventia.model.evento.SolicitudReserva;
import pe.edu.pucp.eventia.model.evento.SolicitudResumen;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Integrante 3 - Solicitud de reserva, cancelacion y reprogramacion (RF-05, RF-09).
 * Cada metodo llama a un procedimiento de procedimientos-solicitud.sql o
 * procedimientos-evento.sql. Los SIGNAL '45000' llegan como SQLException con un
 * mensaje pensado para el usuario: la BL los convierte en ValidacionException.
 */
public interface SolicitudDAO {

    List<EspacioReservable> listarEspaciosReservables(LocalDate fecha) throws SQLException;

    /** Evento PENDIENTE + requisitos + primer paso de aprobacion, en una sola transaccion. */
    ResultadoSolicitud registrar(SolicitudReserva solicitud) throws SQLException;

    /** Solo si el evento sigue PENDIENTE y quien edita es su organizador. */
    void actualizar(SolicitudReserva solicitud) throws SQLException;

    List<SolicitudResumen> listarDeOrganizador(String identificador) throws SQLException;

    /** null si el evento no existe. Incluye requisitos, pasos de aprobacion y resumen de actas. */
    SolicitudDetalle obtener(String idEvento) throws SQLException;

    /** Devuelve el estado que tenia el evento antes de cancelarlo. */
    String cancelar(String idEvento, String identificador, boolean porAdministrador, String motivo) throws SQLException;

    /** Devuelve el tipo del nuevo primer paso de aprobacion. */
    String reprogramar(String idEvento, String identificador, boolean porAdministrador, int idEspacio,
                       LocalDate fecha, java.time.LocalTime horaInicio, java.time.LocalTime horaFin,
                       String motivo) throws SQLException;

    /** Organizador, inscritos vigentes, administrador del espacio y autoridades (contrato C5). */
    List<DestinatarioAviso> destinatarios(String idEvento) throws SQLException;
}
