package pe.edu.pucp.eventia.bl.evento;

import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.model.evento.CatalogoEvento;
import pe.edu.pucp.eventia.model.evento.Encuesta;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.evento.Inscripcion;
import pe.edu.pucp.eventia.model.evento.InscripcionResumen;
import pe.edu.pucp.eventia.model.evento.ResultadoInscripcion;
import pe.edu.pucp.eventia.model.usuario.Asistente;

import java.util.List;

public interface InscripcionBL {

    Inscripcion registrarInscripcion(Asistente asistente, Evento evento) throws BusinessLogicException;

    boolean cancelarInscripcion(int idInscripcion) throws BusinessLogicException;

    boolean marcarAsistencia(int idInscripcion) throws BusinessLogicException;

    Inscripcion actualizar(Inscripcion inscripcion) throws BusinessLogicException;

    boolean eliminar(int idInscripcion);

    Inscripcion obtenerPorId(int idInscripcion);

    List<Inscripcion> listarPorEvento(String idEvento);

    List<Inscripcion> listarTodas();

    // =========================================================================
    // Métodos para Integrante 6 (RF-06, RF-07)
    // =========================================================================

    List<CatalogoEvento> listarCatalogo(String organizador, String facultad, String lugar,
                                       String tipo, String modalidad, String texto) throws BLException;

    CatalogoEvento obtenerCatalogoPorId(String idEvento) throws BLException;

    /** Panel del administrador: eventos de todos los estados (estado vacio = todos). */
    List<CatalogoEvento> listarEventosPanel(String estado) throws BLException;

    ResultadoInscripcion inscribir(String identificador, String idEvento) throws BLException;

    void anular(int idInscripcion, String identificador) throws BLException;

    List<InscripcionResumen> listarMisInscripciones(String identificador) throws BLException;

    List<InscripcionResumen> listarEventosAsistidos(String identificador) throws BLException;

    int registrarEncuesta(Encuesta encuesta, String identificador) throws BLException;
}
