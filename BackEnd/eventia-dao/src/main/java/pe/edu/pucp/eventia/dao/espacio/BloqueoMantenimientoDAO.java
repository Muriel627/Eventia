package pe.edu.pucp.eventia.dao.espacio;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.espacio.BloqueoMantenimiento;
import java.util.List;

public interface BloqueoMantenimientoDAO extends BaseDAO<BloqueoMantenimiento, Integer> {
    /** Guarda el bloqueo en ese espacio (el modelo no guarda idEspacio). */
    BloqueoMantenimiento saveEnEspacio(int idEspacio, BloqueoMantenimiento bloqueo);

    /** Baja logica del bloqueo (sp_cancelar_bloqueo_mantenimiento). */
    void cancelar(int idBloqueo);

    List<BloqueoMantenimiento> listarPorEspacio(int idEspacio);
}