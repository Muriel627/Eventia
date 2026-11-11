package pe.edu.pucp.eventia.dao.auditoria;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface RegistroAuditoriaDAO extends BaseDAO<RegistroAuditoria, Integer> {
    List<RegistroAuditoria> listarAuditorias();
    List<RegistroAuditoria> listarConFiltros(String texto, String accion, java.time.LocalDateTime desde, java.time.LocalDateTime hasta);

    /** Version transaccional: se guarda junto con la operacion auditada (mismo commit/rollback). */
    RegistroAuditoria save(RegistroAuditoria auditoria, Connection conn) throws SQLException;
}

