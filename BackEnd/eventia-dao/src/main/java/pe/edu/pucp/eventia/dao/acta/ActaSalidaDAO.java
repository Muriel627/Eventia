package pe.edu.pucp.eventia.dao.acta;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.acta.ActaDeSalida;

import java.sql.Connection;
import java.sql.SQLException;

public interface ActaSalidaDAO extends BaseDAO<ActaDeSalida, String> {
    ActaDeSalida obtenerActaSalidaPorEvento(String idEvento);
    ActaDeSalida obtenerPorEvento(String idEvento);

    double obtenerRatingOrganizador(int idOrganizador);

    ActaDeSalida save(ActaDeSalida acta, Connection conn) throws SQLException;
    ActaDeSalida update(ActaDeSalida acta, Connection conn) throws SQLException;
    boolean remove(String idActa, Connection conn) throws SQLException;
}
