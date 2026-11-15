package pe.edu.pucp.eventia.bl.aprobacion;

import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;

import java.util.List;

public interface RegistroAprobacionBL {
    RegistroAprobacion registrarAprobacion(RegistroAprobacion aprobacion);
    boolean aprobarSolicitud(int idAprobacion);
    boolean rechazarSolicitud(int idAprobacion, String motivo);
    RegistroAprobacion obtenerPorId(int idAprobacion);
    List<RegistroAprobacion> listarPorEvento(String idEvento);
    List<RegistroAprobacion> listarTodas();
    List<RegistroAprobacion> listarAprobaciones(String tipo, String estado);
    RegistroAprobacion obtenerDetalle(int idAprobacion) throws pe.edu.pucp.eventia.bl.error.BLException;
    RegistroAprobacion registrarDecision(int idAprobacion, String decision, String motivo, Integer idResponsable) throws pe.edu.pucp.eventia.bl.error.BLException;
}
