package pe.edu.pucp.eventia.dao.aprobacion;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.model.enums.EstadoAprobacion;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface RegistroAprobacionDAO extends BaseDAO<RegistroAprobacion, Integer> {
    boolean actualizarEstadoAprobacion(int idAprobacion, EstadoAprobacion nuevoEstado, String motivo);
    List<RegistroAprobacion> listarAprobacionesPorEvento(String idEvento);
    List<RegistroAprobacion> listarPorEvento(String idEvento);
    List<RegistroAprobacion> listarAprobaciones(String tipo, String estado);
    RegistroAprobacion obtenerDetalle(int idAprobacion);
    void registrarDecision(int idAprobacion, String decision, String motivo, Integer idResponsable);

    /** RF-08 paso 2: idAsistente del administrador de la oficina duena del espacio (0 si no hay). */
    int obtenerAdministradorDeEspacio(int idEspacio);

    // Versiones transaccionales: usan la conexion del TransaccionalContext,
    // NO la cierran y lanzan SQLException para que el BL haga rollback.
    RegistroAprobacion save(RegistroAprobacion aprobacion, Connection conn) throws SQLException;
    boolean actualizarEstadoAprobacion(int idAprobacion, EstadoAprobacion nuevoEstado, String motivo,
                                       Connection conn) throws SQLException;
}