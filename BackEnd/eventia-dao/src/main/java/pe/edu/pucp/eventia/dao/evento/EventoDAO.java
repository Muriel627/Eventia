package pe.edu.pucp.eventia.dao.evento;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface EventoDAO extends BaseDAO<Evento, String> {
    /** Version transaccional: usa la conexion recibida y NO la cierra. */
    Evento save(Evento evento, Connection conn) throws java.sql.SQLException;
    /** Cambia solo el estado (RF-08: PENDIENTE -> APROBADO / RECHAZADO). Transaccional. */
    boolean cambiarEstado(String idEvento, TipoEstadoEvento estado, Connection conn) throws java.sql.SQLException;
    List<Evento> listByEstado(TipoEstadoEvento estado);
    boolean cancelar(String idEvento);
    boolean reprogramar(String idEvento, LocalDate nuevaFecha, LocalTime nuevaHoraInicio, LocalTime nuevaHoraFin);
}