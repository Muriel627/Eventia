package pe.edu.pucp.eventia.bl.impl.espacio;

import pe.edu.pucp.eventia.bl.espacio.ItemInventarioBL;
import pe.edu.pucp.eventia.dao.impl.espacio.ItemInventarioDAOImpl;
import pe.edu.pucp.eventia.model.espacio.ItemInventario;

import java.util.List;

public class ItemInventarioBLImpl implements ItemInventarioBL {

    private final ItemInventarioDAOImpl itemInventarioDAO;

    public ItemInventarioBLImpl() {
        this.itemInventarioDAO = new ItemInventarioDAOImpl();
    }

    @Override
    public ItemInventario save(ItemInventario item, int idEspacio) {
        return itemInventarioDAO.save(item, idEspacio);
    }

    @Override
    public ItemInventario update(ItemInventario item) {
        return itemInventarioDAO.update(item);
    }

    @Override
    public boolean remove(Integer id) {
        return itemInventarioDAO.remove(id);
    }

    @Override
    public List<ItemInventario> listarItemsPorEspacio(int idEspacio) {
        return itemInventarioDAO.listarItemsPorEspacio(idEspacio);
    }
}
