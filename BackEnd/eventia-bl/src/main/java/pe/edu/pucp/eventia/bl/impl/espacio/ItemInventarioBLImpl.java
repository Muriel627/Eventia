package pe.edu.pucp.eventia.bl.impl.espacio;

import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.espacio.EspacioBL;
import pe.edu.pucp.eventia.bl.espacio.ItemInventarioBL;
import pe.edu.pucp.eventia.dao.impl.espacio.ItemInventarioDAOImpl;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;
import pe.edu.pucp.eventia.model.espacio.ItemInventario;

import java.util.List;

public class ItemInventarioBLImpl implements ItemInventarioBL {
    /** Tope de ITEM_INVENTARIO.cantidad (SMALLINT UNSIGNED). */
    private static final int MAXIMO_CANTIDAD = 65535;


    private final ItemInventarioDAOImpl itemInventarioDAO;
    private final EspacioBL espacioBL;

    public ItemInventarioBLImpl() {
        this.itemInventarioDAO = new ItemInventarioDAOImpl();
        this.espacioBL = new EspacioBLImpl();
    }

    /** Si el articulo ya esta en el espacio, el SQL suma la cantidad. */
    @Override
    public ItemInventario save(ItemInventario item, int idEspacio) {
        validar(item, 1, "La cantidad debe ser mayor a 0");
        espacioBL.load(idEspacio); // 404 si no existe
        return TraducirErrores.ejecutar(() -> itemInventarioDAO.saveEnEspacio(idEspacio, item));
    }

    @Override
    public ItemInventario update(ItemInventario item) {
        validar(item, 0, "La cantidad no puede ser negativa");
        if (item.getIdItem() <= 0) {
            throw new ValidacionException("El item de inventario es obligatorio");
        }
        return TraducirErrores.ejecutar(() -> itemInventarioDAO.update(item));
    }

    @Override
    public boolean remove(Integer id) {
        if (id == null) {
            throw new ValidacionException("El item de inventario es obligatorio");
        }
        return TraducirErrores.ejecutar(() -> itemInventarioDAO.remove(id));
    }

    @Override
    public List<ItemInventario> listarItemsPorEspacio(int idEspacio) {
        espacioBL.load(idEspacio);
        return itemInventarioDAO.listarItemsPorEspacio(idEspacio);
    }

    private void validar(ItemInventario item, int cantidadMinima, String mensajeCantidad) {
        if (item == null) {
            throw new ValidacionException("Los datos del item son obligatorios");
        }
        String nombre = item.getNombre();
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("El nombre del articulo es obligatorio");
        }
        if (item.getCantidad() < cantidadMinima) {
            throw new ValidacionException(mensajeCantidad);
        }
        if (item.getCantidad() > MAXIMO_CANTIDAD) {
            throw new ValidacionException("La cantidad no puede superar " + MAXIMO_CANTIDAD);
        }
        item.getArticulo().setNombre(nombre.trim());
        if (item.getEstado() == null) {
            item.setEstado(TipoEstadoRecurso.DISPONIBLE);
        }
    }
}