package pe.edu.pucp.eventia.bl.evento;


import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.evento.Inscripcion;
import pe.edu.pucp.eventia.model.usuario.Asistente;

import java.util.List;

/**
 * Lógica de negocio de Inscripcion.
 * Reglas clave: no permitir inscripciones duplicadas (mismo asistente + evento
 * activos) y respetar el aforo máximo del evento (Evento.hayCupoDisponible()).
 */
public interface InscripcionBL {

    Inscripcion registrarInscripcion(Asistente asistente, Evento evento) throws BusinessLogicException;

    boolean cancelarInscripcion(int idInscripcion) throws BusinessLogicException;

    boolean marcarAsistencia(int idInscripcion) throws BusinessLogicException;

    Inscripcion actualizar(Inscripcion inscripcion) throws BusinessLogicException;

    boolean eliminar(int idInscripcion);

    Inscripcion obtenerPorId(int idInscripcion);

    List<Inscripcion> listarPorEvento(String idEvento);

    List<Inscripcion> listarTodas();
}
