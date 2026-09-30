package pe.edu.pucp.eventia.dao.impl.espacio;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.espacio.DireccionDAO;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.espacio.Direccion;
import pe.edu.pucp.eventia.model.espacio.Oficina;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class DireccionDAOImpl implements DireccionDAO {

    @Override
    public Direccion save(Direccion direccion) {
        String sql = "{call sp_insertar_direccion(?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.INTEGER);
            cs.setString(2, direccion.getNombre());
            cs.executeUpdate();
            direccion.setIdDireccion(cs.getInt(1));
            direccion.setTipoEstado(TipoEstado.ACTIVO);
            return direccion;
        } catch (SQLException ex) {
            System.err.println("Error al insertar direccion: " + ex.getMessage());
            return null;
        }
    }

    @Override
    public Direccion update(Direccion direccion) {
        String sql = "{call sp_modificar_direccion(?, ?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, direccion.getIdDireccion());
            cs.setString(2, direccion.getNombre());
            cs.setString(3, direccion.getTipoEstado() != null
                    ? direccion.getTipoEstado().name() : TipoEstado.ACTIVO.name());
            cs.executeUpdate();
            return direccion;
        } catch (SQLException ex) {
            System.err.println("Error al modificar direccion: " + ex.getMessage());
            return null;
        }
    }

    @Override
    public boolean remove(Integer idDireccion) {
        String sql = "{call sp_eliminar_direccion(?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idDireccion);
            return cs.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al eliminar direccion: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public Direccion load(Integer idDireccion) {
        String sql = "{call sp_obtener_direccion_por_id(?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idDireccion);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener direccion: " + ex.getMessage());
        }
        return null;
    }

    @Override
    public List<Direccion> listAll() {
        String sql = "{call sp_listar_direcciones()}";
        List<Direccion> lista = new ArrayList<>();
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            System.err.println("Error al listar direcciones: " + ex.getMessage());
        }
        return lista;
    }

    @Override
    public boolean asignarOficina(Integer idDireccion, Integer idOficina) {
        String sql = "{call sp_asignar_oficina_a_direccion(?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idDireccion);
            cs.setInt(2, idOficina);
            cs.executeUpdate();
            return true;
        } catch (SQLException ex) {
            System.err.println("Error al asignar oficina a direccion: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean retirarOficina(Integer idDireccion, Integer idOficina) {
        String sql = "{call sp_retirar_oficina_de_direccion(?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idDireccion);
            cs.setInt(2, idOficina);
            return cs.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al retirar oficina de direccion: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public List<Oficina> listarOficinasPorDireccion(Integer idDireccion) {
        String sql = "{call sp_listar_oficinas_por_direccion(?)}";
        List<Oficina> lista = new ArrayList<>();
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idDireccion);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(OficinaDAOImpl.mapRow(rs));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al listar oficinas de la direccion: " + ex.getMessage());
        }
        return lista;
    }

    private Direccion mapRow(ResultSet rs) throws SQLException {
        Direccion direccion = new Direccion();
        direccion.setIdDireccion(rs.getInt("idDireccion"));
        direccion.setNombre(rs.getString("nombre"));
        direccion.setTipoEstado(TipoEstado.valueOf(rs.getString("tipoEstado")));
        return direccion;
    }

    /** Pide la conexion al DBManager; si viene null (BD apagada o db.properties mal) lanza un error claro. */
    private static Connection conectar() throws SQLException {
        Connection con = DBManager.getInstance().getConnection();
        if (con == null) {
            throw new SQLException("No hay conexion con la base de datos. Revise que MySQL este encendido y los datos de db.properties.");
        }
        return con;
    }
}