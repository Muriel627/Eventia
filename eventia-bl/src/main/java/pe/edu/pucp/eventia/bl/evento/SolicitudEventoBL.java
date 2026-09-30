package pe.edu.pucp.eventia.bl.evento;

import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.model.evento.Evento;

import java.util.List;


public interface SolicitudEventoBL {


    Evento solicitarEvento(Evento evento, int idAutoridad) throws BusinessLogicException;

    /** Para organizadores de nivel 1 a 3, que no necesitan autoridad (por ejemplo, un profesor). */
    default Evento solicitarEvento(Evento evento) throws BusinessLogicException {
        return solicitarEvento(evento, 0);
    }

    /** La autoridad o el administrador aprueba su solicitud. */
    void aprobar(int idAprobacion, int idResponsable) throws BusinessLogicException;

    /** La autoridad o el administrador rechaza su solicitud. El motivo es obligatorio. */
    void rechazar(int idAprobacion, int idResponsable, String motivo) throws BusinessLogicException;

    /** Solicitudes que esperan respuesta de esa persona (su bandeja). */
    List<RegistroAprobacion> listarPendientesDe(int idResponsable);

    List<RegistroAprobacion> listarAprobacionesDelEvento(String idEvento);
}