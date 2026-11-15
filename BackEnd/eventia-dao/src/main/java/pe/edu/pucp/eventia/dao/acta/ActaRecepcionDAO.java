package pe.edu.pucp.eventia.dao.acta;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.acta.ActaDeRecepcion;

import java.sql.Connection;
import java.sql.SQLException;

public interface ActaRecepcionDAO extends BaseDAO<ActaDeRecepcion, String> {
    ActaDeRecepcion obtenerActaRecepcionPorEvento(String idEvento);
    ActaDeRecepcion obtenerPorEvento(String idEvento);

    // Versiones transaccionales: usan la conexion del TransaccionalContext,
    // NO la cierran y lanzan SQLException para que el BL haga rollback.
    ActaDeRecepcion save(ActaDeRecepcion acta, Connection conn) throws SQLException;
    boolean remove(String idActa, Connection conn) throws SQLException;
}

