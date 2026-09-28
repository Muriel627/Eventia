package pe.edu.pucp.eventia.dao.impl;

import pe.edu.pucp.eventia.dao.ItemInventarioDAO;
import pe.edu.pucp.eventia.model.espacio.ItemInventario;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;
import pe.edu.pucp.eventia.DBManager.DBManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemInventarioDAOImpl implements ItemInventarioDAO {

    @Override
    public ItemInventario save(ItemInventario item) {
        throw new UnsupportedOperationException("Usa save(ItemInventario, idEspacio) o añade soporte para IdEspacio en el objeto.");
    }

    public ItemInventario save(ItemInventario item, int idEspacio) {
        String sql = "{call sp_insertar_item_inventario(?, ?, ?, ?, ?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            
            cs.registerOutParameter(1, Types.INTEGER);
            cs.setInt(2, idEspacio);
            cs.setString(3, item.getNombre());
            cs.setInt(4, item.getCantidad());
            cs.setString(5, item.getEstado() != null ? item.getEstado().name() : null);
            
            cs.executeUpdate();
            item.setIdItem(cs.getInt(1));
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
        }
        return item;
    }

    @Override
    public ItemInventario update(ItemInventario item) {
        String sql = "{call sp_modificar_item_inventario(?, ?, ?, ?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            
            cs.setInt(1, item.getIdItem());
            cs.setString(2, item.getNombre());
            cs.setInt(3, item.getCantidad());
            cs.setString(4, item.getEstado() != null ? item.getEstado().name() : null);
            
            cs.executeUpdate();
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
        }
        return item;
    }

    @Override
    public boolean remove(Integer id) {
        String sql = "{call sp_eliminar_item_inventario(?)}";
        boolean result = false;
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.executeUpdate();
            result = true;
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
        }
        return result;
    }

    @Override
    public ItemInventario load(Integer id) {
        // No hay SP de load especificado en la solicitud, se deja vacío o Unsupported
        throw new UnsupportedOperationException("No solicitado");
    }

    @Override
    public List<ItemInventario> listAll() {
        throw new UnsupportedOperationException("No solicitado");
    }

    @Override
    public List<ItemInventario> listarItemsPorEspacio(int idEspacio) {
        String sql = "{call sp_listar_items_por_espacio(?)}";
        List<ItemInventario> lista = new ArrayList<>();
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idEspacio);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapRow(rs));
                }
            }
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
        }
        return lista;
    }

    private ItemInventario mapRow(ResultSet rs) throws SQLException {
        ItemInventario item = new ItemInventario(
            rs.getInt("id_item"),
            rs.getString("nombre"),
            rs.getInt("cantidad")
        );
        if (rs.getString("estado") != null) {
            item.setEstado(TipoEstadoRecurso.valueOf(rs.getString("estado")));
        }
        return item;
    }
}
