package pe.edu.pucp.eventia.bl;

import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;

import java.util.List;

public interface RegistroAprobacionBL {
    RegistroAprobacion registrarAprobacion(RegistroAprobacion aprobacion);
    boolean aprobarSolicitud(int idAprobacion);
    boolean rechazarSolicitud(int idAprobacion, String motivo);
    RegistroAprobacion obtenerPorId(int idAprobacion);
    List<RegistroAprobacion> listarPorEvento(String idEvento);
    List<RegistroAprobacion> listarTodas();
}
