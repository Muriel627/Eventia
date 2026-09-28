package pe.edu.pucp.eventia.dao;

import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;

import java.util.List;

public interface RegistroAuditoriaDAO extends BaseDAO<RegistroAuditoria, Integer> {
    List<RegistroAuditoria> listarAuditorias();
}
