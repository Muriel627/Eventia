package pe.edu.pucp.eventia.dao.auditoria;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface RegistroAuditoriaDAO extends BaseDAO<RegistroAuditoria, Integer> {
    List<RegistroAuditoria> listarAuditorias();
    List<RegistroAuditoria> listarConFiltros(String texto, String accion, java.time.LocalDateTime desde, java.time.LocalDateTime hasta);

    List<RegistroAuditoria> listarConFiltros(String texto, String accion, java.time.LocalDateTime desde,
                                             java.time.LocalDateTime hasta, int limite);

    pe.edu.pucp.eventia.model.auditoria.VerificacionAuditoria verificarCadena();

    RegistroAuditoria save(RegistroAuditoria auditoria, Connection conn) throws SQLException;

    int idUsuarioDeAsistente(int idAsistente);

    int idUsuarioDeIdentificador(String identificador);
}

