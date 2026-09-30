package pe.edu.pucp.eventia.dao.espacio;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.espacio.Espacio;
import java.util.List;

public interface EspacioDAO extends BaseDAO<Espacio, Integer> {
    List<Espacio> listarEspaciosDisponibles();
}
