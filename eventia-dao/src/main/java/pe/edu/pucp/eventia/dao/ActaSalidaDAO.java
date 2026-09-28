package pe.edu.pucp.eventia.dao;

import pe.edu.pucp.eventia.model.acta.ActaDeSalida;

public interface ActaSalidaDAO extends BaseDAO<ActaDeSalida, String> {
    ActaDeSalida obtenerActaSalidaPorEvento(String idEvento);
    ActaDeSalida obtenerPorEvento(String idEvento);
}
