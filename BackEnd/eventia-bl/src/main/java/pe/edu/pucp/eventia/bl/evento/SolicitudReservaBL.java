package pe.edu.pucp.eventia.bl.evento;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.model.evento.EspacioReservable;
import pe.edu.pucp.eventia.model.evento.ResultadoSolicitud;
import pe.edu.pucp.eventia.model.evento.SolicitudDetalle;
import pe.edu.pucp.eventia.model.evento.SolicitudReserva;
import pe.edu.pucp.eventia.model.evento.SolicitudResumen;

import java.time.LocalDate;
import java.util.List;

public interface SolicitudReservaBL {

    List<EspacioReservable> listarEspacios(LocalDate fecha) throws BLException;

    ResultadoSolicitud registrar(SolicitudReserva solicitud) throws BLException;

    SolicitudDetalle actualizar(SolicitudReserva solicitud) throws BLException;

    List<SolicitudResumen> listarMias(String identificador) throws BLException;

    SolicitudDetalle obtener(String idEvento) throws BLException;
}
