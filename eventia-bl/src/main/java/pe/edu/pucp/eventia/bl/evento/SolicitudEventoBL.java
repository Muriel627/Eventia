package pe.edu.pucp.eventia.bl.evento;

import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.model.evento.Evento;

import java.util.List;

/**
 * Flujo de solicitud y aprobacion de eventos (RF-05, RF-08).
 *
 *  1. El organizador solicita el evento  -> queda PENDIENTE y se crea la aprobacion de la AUTORIDAD.
 *  2. La autoridad aprueba               -> se crea la aprobacion del ADMINISTRADOR de la oficina
 *                                           duena del espacio (lo busca el sistema).
 *  3. El administrador aprueba           -> el evento pasa a APROBADO (ya acepta inscripciones).
 *  Si cualquiera rechaza (con motivo)    -> el evento pasa a RECHAZADO.
 */
public interface SolicitudEventoBL {
    /** Registra el evento en PENDIENTE y lo envia a la autoridad indicada. */
    Evento solicitarEvento(Evento evento, int idAutoridad) throws BusinessLogicException;

    /** La autoridad (paso 1) o el administrador (paso 2) aprueba su solicitud. */
    void aprobar(int idAprobacion, int idResponsable) throws BusinessLogicException;

    /** La autoridad o el administrador rechaza su solicitud. El motivo es obligatorio. */
    void rechazar(int idAprobacion, int idResponsable, String motivo) throws BusinessLogicException;

    /** Solicitudes que esperan respuesta de esa persona (su bandeja). */
    List<RegistroAprobacion> listarPendientesDe(int idResponsable);

    List<RegistroAprobacion> listarAprobacionesDelEvento(String idEvento);
}
