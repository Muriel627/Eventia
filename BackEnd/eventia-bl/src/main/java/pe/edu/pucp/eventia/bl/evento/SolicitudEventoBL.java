package pe.edu.pucp.eventia.bl.evento;

import pe.edu.pucp.eventia.bl.error.BusinessLogicException;
import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.model.evento.Evento;

import java.util.List;


public interface SolicitudEventoBL {


    Evento solicitarEvento(Evento evento, int idAutoridad) throws BusinessLogicException;

    default Evento solicitarEvento(Evento evento) throws BusinessLogicException {
        return solicitarEvento(evento, 0);
    }

    void aprobar(int idAprobacion, int idResponsable) throws BusinessLogicException;

    void rechazar(int idAprobacion, int idResponsable, String motivo) throws BusinessLogicException;

    List<RegistroAprobacion> listarPendientesDe(int idResponsable);

    List<RegistroAprobacion> listarAprobacionesDelEvento(String idEvento);
}