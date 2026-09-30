package pe.edu.pucp.eventia.dao.impl.espacio;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.espacio.OficinaDAO;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.espacio.Oficina;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class OficinaDAOImpl implements OficinaDAO {

    @Override
    public Oficina save(Oficina oficina) {
        String sql = "{call sp_insertar_oficina(?, ?, ?, ?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.INTEGER);
            cs.setString(2, oficina.getNombre());
            setStringONull(cs, 3, oficina.getTelefonoAnexo());
            setStringONull(cs, 4, oficina.getSitioWebUrl());
            setStringONull(cs, 5, oficina.getCorreoElectronico());
            cs.executeUpdate();
            oficina.setIdOficina(cs.getInt(1));
            oficina.setTipoEstado(TipoEstado.ACTIVO);
            return oficina;
        } catch (SQLException ex) {
            System.err.println("Error al insertar oficina: " + ex.getMessage());
            return null;
        }
    }

    @Override
    public Oficina update(Oficina oficina) {
        String sql = "{call sp_modificar_oficina(?, ?, ?, ?, ?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, oficina.getIdOficina());
            cs.setString(2, oficina.getNombre());
            setStringONull(cs, 3, oficina.getTelefonoAnexo());
            setStringONull(cs, 4, oficina.getSitioWebUrl());
            setStringONull(cs, 5, oficina.getCorreoElectronico());
            cs.setString(6, oficina.getTipoEstado() != null
                    ? oficina.getTipoEstado().name() : TipoEstado.ACTIVO.name());
            cs.executeUpdate();
            return oficina;
        } catch (SQLException ex) {
            System.err.println("Error al modificar oficina: " + ex.getMessage());
            return null;
        }
    }

    @Override
    public boolean remove(Integer idOficina) {
        String sql = "{call sp_eliminar_oficina(?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idOficina);
            return cs.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al eliminar oficina: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public Oficina load(Integer idOficina) {
        String sql = "{call sp_obtener_oficina_por_id(?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idOficina);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener oficina: " + ex.getMessage());
        }
        return null;
    }

    @Override
    public List<Oficina> listAll() {
        String sql = "{call sp_listar_oficinas()}";
        List<Oficina> lista = new ArrayList<>();
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            System.err.println("Error al listar oficinas: " + ex.getMessage());
        }
        return lista;
    }

    /** Convierte una fila de OFICINA en objeto. Tambien lo usa DireccionDAOImpl. */
    static Oficina mapRow(ResultSet rs) throws SQLException {
        Oficina oficina = new Oficina();
        oficina.setIdOficina(rs.getInt("idOficina"));
        oficina.setNombre(rs.getString("nombre"));
        oficina.setTelefonoAnexo(rs.getString("telefonoAnexo"));
        oficina.setSitioWebUrl(rs.getString("sitioWebUrl"));
        oficina.setCorreoElectronico(rs.getString("correoElectronico"));
        oficina.setTipoEstado(TipoEstado.valueOf(rs.getString("tipoEstado")));
        return oficina;
    }

    private static void setStringONull(CallableStatement cs, int indice, String valor) throws SQLException {
        if (valor == null || valor.isBlank()) {
            cs.setNull(indice, Types.VARCHAR);
        } else {
            cs.setString(indice, valor.trim());
        }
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