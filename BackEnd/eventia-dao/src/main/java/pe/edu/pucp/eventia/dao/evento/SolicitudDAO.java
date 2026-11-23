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

public interface SolicitudDAO {

    List<EspacioReservable> listarEspaciosReservables(LocalDate fecha) throws SQLException;

    ResultadoSolicitud registrar(SolicitudReserva solicitud) throws SQLException;

    void actualizar(SolicitudReserva solicitud) throws SQLException;

    List<SolicitudResumen> listarDeOrganizador(String identificador) throws SQLException;

    SolicitudDetalle obtener(String idEvento) throws SQLException;

    String cancelar(String idEvento, String identificador, boolean porAdministrador, String motivo) throws SQLException;

    String reprogramar(String idEvento, String identificador, boolean porAdministrador, int idEspacio,
                       LocalDate fecha, java.time.LocalTime horaInicio, java.time.LocalTime horaFin,
                       String motivo) throws SQLException;

    List<DestinatarioAviso> destinatarios(String idEvento) throws SQLException;
}
