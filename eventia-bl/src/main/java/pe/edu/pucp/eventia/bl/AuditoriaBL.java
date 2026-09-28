package pe.edu.pucp.eventia.bl;

import pe.edu.pucp.eventia.model.Usuario;
import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;

import java.util.List;

public interface AuditoriaBL {
    RegistroAuditoria registrarAuditoria(RegistroAuditoria auditoria);
    RegistroAuditoria registrarAccion(Usuario usuario, String accion, String entidad, int idEntidad, String estadoAnterior, String estadoNuevo, String motivo);
    RegistroAuditoria registrarAccion(int idUsuario, String accion, String entidad, int idEntidad, String estadoAnterior, String estadoNuevo, String motivo);
    List<RegistroAuditoria> listarAuditorias();
    RegistroAuditoria obtenerPorId(int idRegistro);
}
