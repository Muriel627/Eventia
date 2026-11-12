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

    /** Igual, pero identificando a quien actua por su idAsistente (el de la cuenta de la sesion). */
    RegistroAuditoria registrarAccionDeAsistente(int idAsistente, String accion, String entidad, int idEntidad,
                                                 String estadoAnterior, String estadoNuevo, String motivo);

    /** Igual, identificando a quien actua por su codigo PUCP o correo. */
    RegistroAuditoria registrarAccionDeIdentificador(String identificador, String accion, String entidad, int idEntidad,
                                                     String estadoAnterior, String estadoNuevo, String motivo);

    /**
     * Registra una accion sobre un EVENTO a partir de su codigo ("EV-005"). Nunca lanza: un fallo de la bitacora
     * no debe deshacer la operacion ya confirmada (se deja en el log del servidor).
     */
    void registrarAccionDeEvento(String identificador, String accion, String idEvento,
                                 String estadoAnterior, String estadoNuevo, String motivo);

    /** Version transaccional: la auditoria se guarda en la misma transaccion que la operacion auditada. */
    RegistroAuditoria registrarAccion(int idUsuario, String accion, String entidad, int idEntidad, String estadoAnterior,
                                      String estadoNuevo, String motivo, Connection conn) throws SQLException;

    List<RegistroAuditoria> listarAuditorias();
    List<RegistroAuditoria> listarConFiltros(String texto, String accion, java.time.LocalDateTime desde, java.time.LocalDateTime hasta);
    /** Igual, devolviendo como mucho los {@code limite} mas recientes (limite <= 0: sin tope). */
    List<RegistroAuditoria> listarConFiltros(String texto, String accion, java.time.LocalDateTime desde,
                                             java.time.LocalDateTime hasta, int limite);

    /** Recalcula la cadena de sellos guardada. null si no se pudo verificar. */
    pe.edu.pucp.eventia.model.auditoria.VerificacionAuditoria verificarIntegridad();

    RegistroAuditoria obtenerPorId(int idRegistro);
}

