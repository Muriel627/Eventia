package pe.edu.pucp.eventia.dao.impl;

import pe.edu.pucp.eventia.dao.EspacioDAO;
import pe.edu.pucp.eventia.model.espacio.Espacio;
import pe.edu.pucp.eventia.model.espacio.Oficina;
import pe.edu.pucp.eventia.model.enums.TipoEspacio;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;
import pe.edu.pucp.eventia.DBManager.DBManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EspacioDAOImpl implements EspacioDAO {

    @Override
    public Espacio save(Espacio espacio) {
        String sql = "{call sp_insertar_espacio(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            
            cs.registerOutParameter(1, Types.INTEGER);
            cs.setString(2, espacio.getNombre());
            cs.setString(3, espacio.getTipoEspacio() != null ? espacio.getTipoEspacio().name() : null);
            cs.setString(4, espacio.getUbicacion());
            cs.setInt(5, espacio.getCapacidadMaxima());
            if (espacio.getOficinaResponsable() != null) {
                cs.setInt(6, espacio.getOficinaResponsable().getIdOficina());
            } else {
                cs.setNull(6, Types.INTEGER);
            }
            cs.setString(7, espacio.getEstado() != null ? espacio.getEstado().name() : null);
            
            cs.executeUpdate();
            espacio.setIdEspacio(cs.getInt(1));
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
        }
        return espacio;
    }

    @Override
    public Espacio update(Espacio espacio) {
        String sql = "{call sp_modificar_espacio(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            
            cs.setInt(1, espacio.getIdEspacio());
            cs.setString(2, espacio.getNombre());
            cs.setString(3, espacio.getTipoEspacio() != null ? espacio.getTipoEspacio().name() : null);
            cs.setString(4, espacio.getUbicacion());
            cs.setInt(5, espacio.getCapacidadMaxima());
            if (espacio.getOficinaResponsable() != null) {
                cs.setInt(6, espacio.getOficinaResponsable().getIdOficina());
            } else {
                cs.setNull(6, Types.INTEGER);
            }
            cs.setString(7, espacio.getEstado() != null ? espacio.getEstado().name() : null);
            
            cs.executeUpdate();
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
        }
        return espacio;
    }

    @Override
    public boolean remove(Integer id) {
        String sql = "{call sp_eliminar_espacio(?)}";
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
    public Espacio load(Integer id) {
        String sql = "{call sp_obtener_espacio_por_id(?)}";
        Espacio espacio = null;
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    espacio = mapRow(rs);
                }
            }
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
        }
        return espacio;
    }

    @Override
    public List<Espacio> listAll() {
        String sql = "{call sp_listar_espacios()}";
        List<Espacio> lista = new ArrayList<>();
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
        }
        return lista;
    }

    @Override
    public List<Espacio> listarEspaciosDisponibles() {
        String sql = "{call sp_listar_espacios_disponibles()}";
        List<Espacio> lista = new ArrayList<>();
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
        }
        return lista;
    }

    private Espacio mapRow(ResultSet rs) throws SQLException {
        Espacio espacio = new Espacio();
        espacio.setIdEspacio(rs.getInt("id_espacio"));
        espacio.setNombre(rs.getString("nombre"));
        if (rs.getString("tipo_espacio") != null) {
            espacio.setTipoEspacio(TipoEspacio.valueOf(rs.getString("tipo_espacio")));
        }
        espacio.setUbicacion(rs.getString("ubicacion"));
        espacio.setCapacidadMaxima(rs.getInt("capacidad_maxima"));
        
        int oficinaId = rs.getInt("oficina_responsable_id");
        if (!rs.wasNull()) {
            Oficina oficina = new Oficina();
            oficina.setIdOficina(oficinaId);
            espacio.setOficinaResponsable(oficina);
        }
        
        if (rs.getString("estado") != null) {
            espacio.setEstado(TipoEstadoRecurso.valueOf(rs.getString("estado")));
        }
        return espacio;
    }
}
