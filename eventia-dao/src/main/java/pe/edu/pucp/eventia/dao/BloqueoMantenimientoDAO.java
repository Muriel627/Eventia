package pe.edu.pucp.eventia.dao;

import pe.edu.pucp.eventia.model.espacio.BloqueoMantenimiento;
import java.util.List;

public interface BloqueoMantenimientoDAO extends BaseDAO<BloqueoMantenimiento, Integer> {
    List<BloqueoMantenimiento> listarBloqueosPorEspacio(int idEspacio);
}
