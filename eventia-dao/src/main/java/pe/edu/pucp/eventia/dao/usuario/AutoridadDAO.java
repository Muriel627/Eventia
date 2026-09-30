package pe.edu.pucp.eventia.dao.usuario;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.usuario.Autoridad;

public interface AutoridadDAO extends BaseDAO<Autoridad, Integer> {
    // update() existe por contrato de BaseDAO, pero lanza
    // UnsupportedOperationException: AUTORIDAD no tiene columnas propias
    // que modificar 
}