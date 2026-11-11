package pe.edu.pucp.eventia.dao.espacio;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.espacio.Articulo;
import java.util.List;

public interface ArticuloDAO extends BaseDAO<Articulo, Integer> {
    /** Autocompletado del inventario (sp_buscar_articulos). */
    List<Articulo> buscarPorTexto(String texto);
}