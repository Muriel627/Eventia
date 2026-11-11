package pe.edu.pucp.eventia.bl.evento;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.model.evento.Ponente;
import pe.edu.pucp.eventia.model.evento.SolicitudDetalle;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Integrante 3 - Cancelacion, reprogramacion y ponentes de un evento (RF-05, RF-09).
 */
public interface EventoGestionBL {

    /**
     * Cancela el evento (si sigue PENDIENTE equivale a retirar la solicitud).
     * Si cancela el administrador, debe faltar al menos 48 h (ValidacionException -> 400).
     * Cancela las inscripciones, retira las aprobaciones pendientes y avisa a todos.
     */
    SolicitudDetalle cancelar(String idEvento, String identificador, boolean porAdministrador, String motivo)
            throws BLException;

    /** Cambia espacio/fecha/horario: el evento vuelve a PENDIENTE y se reinicia la aprobacion. */
    SolicitudDetalle reprogramar(String idEvento, String identificador, boolean porAdministrador, int idEspacio,
                                 LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String motivo)
            throws BLException;

    List<Ponente> listarPonentes(String idEvento) throws BLException;

    Ponente obtenerPonente(int idPonente) throws BLException;

    Ponente registrarPonente(Ponente ponente) throws BLException;

    /** Si la foto viene null se conserva la actual, salvo que quitarFoto sea true. */
    Ponente actualizarPonente(Ponente ponente, boolean quitarFoto) throws BLException;

    void eliminarPonente(int idPonente) throws BLException;
}
