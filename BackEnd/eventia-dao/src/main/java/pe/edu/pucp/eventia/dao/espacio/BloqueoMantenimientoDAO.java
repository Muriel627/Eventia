package pe.edu.pucp.eventia.dao.espacio;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.espacio.BloqueoMantenimiento;
import java.util.List;

public interface BloqueoMantenimientoDAO extends BaseDAO<BloqueoMantenimiento, Integer> {
    BloqueoMantenimiento saveEnEspacio(int idEspacio, BloqueoMantenimiento bloqueo);

    void cancelar(int idBloqueo);

    List<BloqueoMantenimiento> listarPorEspacio(int idEspacio);
}