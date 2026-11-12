package pe.edu.pucp.eventia.dao.auditoria;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface RegistroAuditoriaDAO extends BaseDAO<RegistroAuditoria, Integer> {
    List<RegistroAuditoria> listarAuditorias();
    List<RegistroAuditoria> listarConFiltros(String texto, String accion, java.time.LocalDateTime desde, java.time.LocalDateTime hasta);

    /** Igual, devolviendo como mucho los {@code limite} mas recientes (limite <= 0: sin tope). */
    List<RegistroAuditoria> listarConFiltros(String texto, String accion, java.time.LocalDateTime desde,
                                             java.time.LocalDateTime hasta, int limite);

    /** Recalcula en la base de datos toda la cadena de sellos y la compara con lo guardado. */
    pe.edu.pucp.eventia.model.auditoria.VerificacionAuditoria verificarCadena();

    /** Version transaccional: se guarda junto con la operacion auditada (mismo commit/rollback). */
    RegistroAuditoria save(RegistroAuditoria auditoria, Connection conn) throws SQLException;

    /** idUsuario (tabla USUARIO) de un asistente, o 0 si no tiene cuenta. REGISTRO_AUDITORIA referencia a USUARIO, no a ASISTENTE. */
    int idUsuarioDeAsistente(int idAsistente);

    /** Igual, buscando por codigo PUCP o correo (como llegan en los BL de eventos y actas). */
    int idUsuarioDeIdentificador(String identificador);
}

