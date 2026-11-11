package pe.edu.pucp.eventia.bl.evento;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.model.evento.EspacioReservable;
import pe.edu.pucp.eventia.model.evento.ResultadoSolicitud;
import pe.edu.pucp.eventia.model.evento.SolicitudDetalle;
import pe.edu.pucp.eventia.model.evento.SolicitudReserva;
import pe.edu.pucp.eventia.model.evento.SolicitudResumen;

import java.time.LocalDate;
import java.util.List;

/**
 * Integrante 3 - Solicitud de reserva (RF-05).
 * El primer paso de aprobacion depende del nivel de la categoria del organizador:
 * nivel 4 -> AUTORIDAD; nivel 1 a 3 -> ADMINISTRADOR_ESPACIO (como CategoriaUsuario en Java).
 */
public interface SolicitudReservaBL {

    /** Espacios que se pueden elegir; con fecha, marca los que tienen mantenimiento ese dia. */
    List<EspacioReservable> listarEspacios(LocalDate fecha) throws BLException;

    /** Registra el evento en PENDIENTE con su primer paso de aprobacion y avisa a los involucrados. */
    ResultadoSolicitud registrar(SolicitudReserva solicitud) throws BLException;

    /** Edita la solicitud: solo su organizador y solo si sigue PENDIENTE. */
    SolicitudDetalle actualizar(SolicitudReserva solicitud) throws BLException;

    /** "Mis eventos": todas las solicitudes del organizador. */
    List<SolicitudResumen> listarMias(String identificador) throws BLException;

    /** Detalle para editar, comprobante y seguimiento. NoEncontradoException si no existe. */
    SolicitudDetalle obtener(String idEvento) throws BLException;
}
