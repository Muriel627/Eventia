package pe.edu.pucp.eventia.dao.espacio;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.espacio.ItemInventario;
import java.util.List;

public interface ItemInventarioDAO extends BaseDAO<ItemInventario, Integer> {
    List<ItemInventario> listarItemsPorEspacio(int idEspacio);
    ItemInventario saveEnEspacio(int idEspacio, ItemInventario item);
}