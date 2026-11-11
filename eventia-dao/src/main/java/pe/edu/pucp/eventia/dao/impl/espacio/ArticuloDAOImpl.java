package pe.edu.pucp.eventia.dao.impl.espacio;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.espacio.ArticuloDAO;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.espacio.Articulo;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ArticuloDAOImpl implements ArticuloDAO {

    private Articulo mapear(ResultSet rs) throws SQLException {
        Articulo articulo = new Articulo();
        articulo.setIdArticulo(rs.getInt("idArticulo"));
        articulo.setNombre(rs.getString("nombre"));
        articulo.setCategoria(rs.getString("categoria"));
        articulo.setEstado(TipoEstado.valueOf(rs.getString("estado")));
        articulo.setEspaciosQueLoUsan(rs.getInt("espaciosQueLoUsan"));
        return articulo;
    }

    @Override
    public Articulo save(Articulo articulo) {
        String sql = "{CALL sp_insertar_articulo(?, ?, ?, ?)}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, java.sql.Types.INTEGER);
            cs.setString(2, articulo.getNombre());
            cs.setString(3, articulo.getCategoria());
            cs.setString(4, articulo.getEstado() != null ? articulo.getEstado().name() : "ACTIVO");
            cs.executeUpdate();

            articulo.setIdArticulo(cs.getInt(1));
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return articulo;
    }

    @Override
    public Articulo update(Articulo articulo) {
        String sql = "{CALL sp_modificar_articulo(?, ?, ?, ?)}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, articulo.getIdArticulo());
            cs.setString(2, articulo.getNombre());
            cs.setString(3, articulo.getCategoria());
            cs.setString(4, articulo.getEstado() != null ? articulo.getEstado().name() : "ACTIVO");
            cs.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return articulo;
    }

    @Override
    public boolean remove(Integer id) {
        boolean exito = false;
        String sql = "{CALL sp_eliminar_articulo(?)}"; // Borrado fisico; el SQL lo impide si esta en un inventario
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
    public Articulo load(Integer id) {
        Articulo articulo = null;
        String sql = "{CALL sp_obtener_articulo_por_id(?)}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    articulo = mapear(rs);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return articulo;
    }

    @Override
    public List<Articulo> listAll() {
        List<Articulo> lista = new ArrayList<>();
        String sql = "{CALL sp_listar_articulos()}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return lista;
    }

    @Override
    public List<Articulo> buscarPorTexto(String texto) {
        List<Articulo> lista = new ArrayList<>();
        String sql = "{CALL sp_buscar_articulos(?)}";
        try (Connection conn = DBManager.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setString(1, texto);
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