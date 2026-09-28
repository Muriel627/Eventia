package pe.edu.pucp.eventia.dao;

import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface EventoDAO extends BaseDAO<Evento, String> {


    List<Evento> listByEstado(TipoEstadoEvento estado);

    boolean cancelar(String idEvento);

    boolean reprogramar(String idEvento, LocalDate nuevaFecha, LocalTime nuevaHoraInicio, LocalTime nuevaHoraFin);
}