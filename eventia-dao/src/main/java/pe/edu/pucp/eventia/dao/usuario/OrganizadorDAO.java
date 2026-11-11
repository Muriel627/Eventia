package pe.edu.pucp.eventia.dao.usuario;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.usuario.HistorialOrganizador;
import pe.edu.pucp.eventia.model.usuario.Organizador;

public interface OrganizadorDAO extends BaseDAO<Organizador, Integer> {
    HistorialOrganizador obtenerHistorial(int idOrganizador);
    HistorialOrganizador obtenerHistorialPorIdentificador(String identificador);
}