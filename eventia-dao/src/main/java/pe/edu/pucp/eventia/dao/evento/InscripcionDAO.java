package pe.edu.pucp.eventia.dao.evento;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.evento.Inscripcion;

import java.util.List;


public interface InscripcionDAO extends BaseDAO<Inscripcion, Integer> {

    /** Cancelación lógica (sp_cancelar_inscripcion). No borra el registro. */
    boolean cancelar(int idInscripcion);

    /** Marca la asistencia efectiva al evento (sp_marcar_asistencia_evento). */
    boolean marcarAsistencia(int idInscripcion);

    /** Lista todas las inscripciones de un evento (sp_listar_inscripciones_por_evento). */
    List<Inscripcion> listarPorEvento(String idEvento);
}
