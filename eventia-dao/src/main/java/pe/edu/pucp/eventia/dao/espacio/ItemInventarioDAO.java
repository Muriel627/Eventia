package pe.edu.pucp.eventia.dao.espacio;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.espacio.ItemInventario;
import java.util.List;

public interface ItemInventarioDAO extends BaseDAO<ItemInventario, Integer> {
    List<ItemInventario> listarItemsPorEspacio(int idEspacio);

    /** Suma la cantidad si el articulo ya existe en el espacio. Devuelve el item con su id. */
    ItemInventario saveEnEspacio(int idEspacio, ItemInventario item);
}