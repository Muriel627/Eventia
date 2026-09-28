package pe.edu.pucp.eventia.dao;

import pe.edu.pucp.eventia.model.espacio.ItemInventario;
import java.util.List;

public interface ItemInventarioDAO extends BaseDAO<ItemInventario, Integer> {
    List<ItemInventario> listarItemsPorEspacio(int idEspacio);
}
