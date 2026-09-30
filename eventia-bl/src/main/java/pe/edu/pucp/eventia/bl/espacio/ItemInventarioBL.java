package pe.edu.pucp.eventia.bl.espacio;

import pe.edu.pucp.eventia.model.espacio.ItemInventario;
import java.util.List;

public interface ItemInventarioBL {
    ItemInventario save(ItemInventario item, int idEspacio);
    ItemInventario update(ItemInventario item);
    boolean remove(Integer id);
    List<ItemInventario> listarItemsPorEspacio(int idEspacio);
}
