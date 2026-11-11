package pe.edu.pucp.eventia.dao.impl.espacio;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.espacio.ItemInventarioDAO;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;
import pe.edu.pucp.eventia.model.espacio.Articulo;
import pe.edu.pucp.eventia.model.espacio.ItemInventario;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemInventarioDAOImpl implements ItemInventarioDAO {

    private ItemInventario mapear(ResultSet rs) throws SQLException {
        ItemInventario item = new ItemInventario();
        item.setIdItem(rs.getInt("idItem"));
        item.setArticulo(new Articulo(rs.getInt("idArticulo"), rs.getString("nombre")));
        item.setCantidad(rs.getInt("cantidad"));
        item.setEstado(TipoEstadoRecurso.valueOf(rs.getString("estado")));
        return item;
    }

    /** El procedimiento necesita el espacio: usar saveEnEspacio. */
    @Override
    public ItemInventario save(ItemInventario item) {
        throw new UnsupportedOperationException("Use saveEnEspacio(idEspacio, item)");
    }

    @Override
    public ItemInventario saveEnEspacio(int idEspacio, ItemInventario item) {
        String sql = "{CALL sp_insertar_item_inventario(?, ?, ?, ?, ?)}";
        int idItem;
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, java.sql.Types.INTEGER);
            cs.setInt(2, idEspacio);
            cs.setString(3, item.getNombre());
            cs.setInt(4, item.getCantidad());
            cs.setString(5, item.getEstado().name());
            cs.executeUpdate();

            idItem = cs.getInt(1);
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        // si el articulo ya estaba en el espacio, el SQL sumo la cantidad: se relee el item final
        return load(idItem);
    }

    @Override
    public ItemInventario update(ItemInventario item) {
        String sql = "{CALL sp_modificar_item_inventario(?, ?, ?, ?)}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, item.getIdItem());
            cs.setString(2, item.getNombre());
            cs.setInt(3, item.getCantidad());
            cs.setString(4, item.getEstado().name());
            cs.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return load(item.getIdItem());
    }

    @Override
    public boolean remove(Integer id) {
        boolean exito = false;
        String sql = "{CALL sp_eliminar_item_inventario(?)}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, id);
            exito = cs.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return exito;
    }

    @Override
    public ItemInventario load(Integer id) {
        ItemInventario item = null;
        String sql = "{CALL sp_obtener_item_inventario_por_id(?)}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    item = mapear(rs);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return item;
    }

    /** El inventario siempre se consulta por espacio: usar listarItemsPorEspacio. */
    @Override
    public List<ItemInventario> listAll() {
        throw new UnsupportedOperationException("Use listarItemsPorEspacio(idEspacio)");
    }

    @Override
    public List<ItemInventario> listarItemsPorEspacio(int idEspacio) {
        List<ItemInventario> lista = new ArrayList<>();
        String sql = "{CALL sp_listar_items_por_espacio(?)}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, idEspacio);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return lista;
    }
}