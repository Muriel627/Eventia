package pe.edu.pucp.eventia.dao.espacio;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.espacio.Oficina;
import pe.edu.pucp.eventia.model.espacio.OficinaDetalle;

import java.sql.SQLException;
import java.util.List;

public interface OficinaDAO extends BaseDAO<Oficina, Integer> {

    List<OficinaDetalle> listarDetalle() throws SQLException;

    OficinaDetalle obtenerDetalle(int idOficina) throws SQLException;

    int registrarCompleta(Oficina oficina, int idDireccion, Integer idAdministrador, String cargoAdministrador)
            throws SQLException;
}