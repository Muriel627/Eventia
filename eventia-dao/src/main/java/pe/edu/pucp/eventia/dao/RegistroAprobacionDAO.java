package pe.edu.pucp.eventia.dao;

import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.model.enums.EstadoAprobacion;

import java.util.List;

public interface RegistroAprobacionDAO extends BaseDAO<RegistroAprobacion, Integer> {
    boolean actualizarEstadoAprobacion(int idAprobacion, EstadoAprobacion nuevoEstado, String motivo);
    List<RegistroAprobacion> listarAprobacionesPorEvento(String idEvento);
    List<RegistroAprobacion> listarPorEvento(String idEvento);
}
