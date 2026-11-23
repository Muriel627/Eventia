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

    boolean cancelar(int idInscripcion);

    List<Inscripcion> listarPorEvento(String idEvento);

    List<CatalogoEvento> listarCatalogo(String organizador, String facultad, String lugar,
                                       String tipo, String modalidad, String texto) throws SQLException;

    CatalogoEvento obtenerCatalogoPorId(String idEvento) throws SQLException;

    List<CatalogoEvento> listarEventosPanel(String estado) throws SQLException;

    ResultadoInscripcion inscribir(String identificador, String idEvento) throws SQLException;

    void anular(int idInscripcion, String identificador) throws SQLException;

    List<InscripcionResumen> listarMisInscripciones(String identificador) throws SQLException;

    List<InscripcionResumen> listarEventosAsistidos(String identificador) throws SQLException;

    int registrarEncuesta(Encuesta encuesta, String identificador) throws SQLException;
}
