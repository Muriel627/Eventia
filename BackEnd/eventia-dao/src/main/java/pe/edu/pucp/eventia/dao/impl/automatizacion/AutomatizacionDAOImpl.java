package pe.edu.pucp.eventia.dao.impl.automatizacion;

import pe.edu.pucp.eventia.DBManager.DBManager;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;

public class AutomatizacionDAOImpl {

    public void ejecutar() throws SQLException {
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall("{call sp_ejecutar_automatizaciones()}")) {
            cs.execute();
        }
    }
}
