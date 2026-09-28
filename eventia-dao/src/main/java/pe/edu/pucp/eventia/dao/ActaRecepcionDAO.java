package pe.edu.pucp.eventia.dao;

import pe.edu.pucp.eventia.model.acta.ActaDeRecepcion;

public interface ActaRecepcionDAO extends BaseDAO<ActaDeRecepcion, String> {
    ActaDeRecepcion obtenerActaRecepcionPorEvento(String idEvento);
    ActaDeRecepcion obtenerPorEvento(String idEvento);
}
