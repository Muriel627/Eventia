package pe.edu.pucp.eventia.bl.auditoria;

import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;
import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface AuditoriaBL {
    /** Usa este idUsuario cuando la accion la hace el sistema (se guarda como NULL). */
    int USUARIO_SISTEMA = 0;

    RegistroAuditoria registrarAuditoria(RegistroAuditoria auditoria);
    RegistroAuditoria registrarAccion(Usuario usuario, String accion, String entidad, int idEntidad, String estadoAnterior, String estadoNuevo, String motivo);
    RegistroAuditoria registrarAccion(int idUsuario, String accion, String entidad, int idEntidad, String estadoAnterior, String estadoNuevo, String motivo);

    /** Version transaccional: la auditoria se guarda en la misma transaccion que la operacion auditada. */
    RegistroAuditoria registrarAccion(int idUsuario, String accion, String entidad, int idEntidad, String estadoAnterior,
                                      String estadoNuevo, String motivo, Connection conn) throws SQLException;

    List<RegistroAuditoria> listarAuditorias();
    List<RegistroAuditoria> listarConFiltros(String texto, String accion, java.time.LocalDateTime desde, java.time.LocalDateTime hasta);
    RegistroAuditoria obtenerPorId(int idRegistro);
}

