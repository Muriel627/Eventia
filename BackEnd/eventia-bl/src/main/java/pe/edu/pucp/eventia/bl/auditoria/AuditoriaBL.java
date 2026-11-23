package pe.edu.pucp.eventia.bl.auditoria;

import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;
import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface AuditoriaBL {
    int USUARIO_SISTEMA = 0;

    RegistroAuditoria registrarAuditoria(RegistroAuditoria auditoria);
    RegistroAuditoria registrarAccion(Usuario usuario, String accion, String entidad, int idEntidad, String estadoAnterior, String estadoNuevo, String motivo);
    RegistroAuditoria registrarAccion(int idUsuario, String accion, String entidad, int idEntidad, String estadoAnterior, String estadoNuevo, String motivo);

    RegistroAuditoria registrarAccionDeAsistente(int idAsistente, String accion, String entidad, int idEntidad,
                                                 String estadoAnterior, String estadoNuevo, String motivo);

    RegistroAuditoria registrarAccionDeIdentificador(String identificador, String accion, String entidad, int idEntidad,
                                                     String estadoAnterior, String estadoNuevo, String motivo);

    void registrarAccionDeEvento(String identificador, String accion, String idEvento,
                                 String estadoAnterior, String estadoNuevo, String motivo);

    RegistroAuditoria registrarAccion(int idUsuario, String accion, String entidad, int idEntidad, String estadoAnterior,
                                      String estadoNuevo, String motivo, Connection conn) throws SQLException;

    List<RegistroAuditoria> listarAuditorias();
    List<RegistroAuditoria> listarConFiltros(String texto, String accion, java.time.LocalDateTime desde, java.time.LocalDateTime hasta);
    List<RegistroAuditoria> listarConFiltros(String texto, String accion, java.time.LocalDateTime desde,
                                             java.time.LocalDateTime hasta, int limite);

    pe.edu.pucp.eventia.model.auditoria.VerificacionAuditoria verificarIntegridad();

    RegistroAuditoria obtenerPorId(int idRegistro);
}

