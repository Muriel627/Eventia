package pe.edu.pucp.eventia.bl.evento;


import pe.edu.pucp.eventia.bl.error.BusinessLogicException;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface EventoBL {
    void registrarEvento(Evento evento) throws BusinessLogicException;
    void actualizarEvento(Evento evento) throws BusinessLogicException;
    void eliminarEvento(String idEvento) throws BusinessLogicException;
    Evento obtenerEventoPorId(String idEvento) throws BusinessLogicException;
    List<Evento> listarEventos() throws BusinessLogicException;

    List<Evento> listarEventosPorEstado(TipoEstadoEvento estado) throws BusinessLogicException;
    void cancelarEvento(String idEvento) throws BusinessLogicException;
    void reprogramarEvento(String idEvento, LocalDate nuevaFecha, LocalTime nuevoInicio, LocalTime nuevoFin) throws BusinessLogicException;
    Evento resolverConflicto(Evento ev1, Evento ev2) throws BusinessLogicException;
}