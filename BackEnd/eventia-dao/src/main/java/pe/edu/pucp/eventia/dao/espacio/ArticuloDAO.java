package pe.edu.pucp.eventia.dao.espacio;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.espacio.Articulo;
import java.util.List;

public interface ArticuloDAO extends BaseDAO<Articulo, Integer> {
    List<Articulo> buscarPorTexto(String texto);
}