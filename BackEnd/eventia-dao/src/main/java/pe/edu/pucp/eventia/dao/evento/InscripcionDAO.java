package pe.edu.pucp.eventia.dao.evento;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.evento.CatalogoEvento;
import pe.edu.pucp.eventia.model.evento.Encuesta;
import pe.edu.pucp.eventia.model.evento.Inscripcion;
import pe.edu.pucp.eventia.model.evento.InscripcionResumen;
import pe.edu.pucp.eventia.model.evento.ResultadoInscripcion;

import java.sql.SQLException;
import java.util.List;

public interface InscripcionDAO extends BaseDAO<Inscripcion, Integer> {

    /** Cancelación lógica (sp_cancelar_inscripcion). No borra el registro. */
    boolean cancelar(int idInscripcion);

    /** Marca la asistencia efectiva al evento (sp_marcar_asistencia_evento). */
    boolean marcarAsistencia(int idInscripcion);

    /** Lista todas las inscripciones de un evento (sp_listar_inscripciones_por_evento). */
    List<Inscripcion> listarPorEvento(String idEvento);

    // =========================================================================
    // Métodos para Integrante 6 (RF-06, RF-07)
    // =========================================================================

    List<CatalogoEvento> listarCatalogo(String organizador, String facultad, String lugar,
                                       String tipo, String modalidad, String texto) throws SQLException;

    CatalogoEvento obtenerCatalogoPorId(String idEvento) throws SQLException;

    /** Panel del administrador: eventos de todos los estados (estado vacio = todos). */
    List<CatalogoEvento> listarEventosPanel(String estado) throws SQLException;

    ResultadoInscripcion inscribir(String identificador, String idEvento) throws SQLException;

    void anular(int idInscripcion, String identificador) throws SQLException;

    List<InscripcionResumen> listarMisInscripciones(String identificador) throws SQLException;

    List<InscripcionResumen> listarEventosAsistidos(String identificador) throws SQLException;

    int registrarEncuesta(Encuesta encuesta, String identificador) throws SQLException;
}
