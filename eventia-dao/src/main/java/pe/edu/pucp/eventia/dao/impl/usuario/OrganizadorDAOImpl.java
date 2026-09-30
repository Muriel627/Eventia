package pe.edu.pucp.eventia.dao.impl.usuario;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.usuario.OrganizadorDAO;
import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.usuario.Organizador;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrganizadorDAOImpl implements OrganizadorDAO {

    @Override
    public Organizador save(Organizador entidad) {
        // El idAsistente ya debe existir en ASISTENTE (creado antes con
        // AsistenteDAO.save()); aquí solo se agrega la fila en ORGANIZADOR.
        String sql = "{CALL sp_insertar_organizador(?,?,?,?)}";
        try (Connection conexion = conectar();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, entidad.getIdAsistente());
            stmt.setString(2, entidad.getCargo());
            stmt.setString(3, String.valueOf(entidad.getTelefonoContacto()));
            stmt.setString(4, entidad.getDescripcion());
            stmt.executeUpdate();
            return entidad;

        } catch (SQLException e) {
            System.err.println("Error al insertar organizador: " + e.getMessage());
            return null;
        }
    }

    @Override
    public Organizador update(Organizador entidad) {
        // Solo actualiza los datos propios del rol. Los datos personales se
        // modifican con AsistenteDAO.update().
        String sql = "{CALL sp_modificar_organizador(?,?,?,?,?)}";
        try (Connection conexion = conectar();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, entidad.getIdAsistente());
            stmt.setString(2, entidad.getCargo());
            stmt.setString(3, String.valueOf(entidad.getTelefonoContacto()));
            stmt.setString(4, entidad.getDescripcion());
            stmt.setBoolean(5, entidad.isTieneOportunidad());
            stmt.executeUpdate();
            return entidad;

        } catch (SQLException e) {
            System.err.println("Error al modificar organizador: " + e.getMessage());
            return null;
        }
    }

    /** Solo quita el rol de organizador; el Asistente base se conserva. */
    @Override
    public boolean remove(Integer id) {
        String sql = "{CALL sp_eliminar_organizador(?)}";
        try (Connection conexion = conectar();
             CallableStatement stmt = conexion.prepareCall(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar organizador: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Organizador load(Integer id) {
        String sql = "{CALL sp_obtener_organizador_por_id(?)}";
        try (Connection conexion = conectar();
             CallableStatement stmt = conexion.prepareCall(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearFila(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar organizador: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Organizador> listAll() {
        List<Organizador> lista = new ArrayList<>();
        String sql = "{CALL sp_listar_organizadores()}";
        try (Connection conexion = conectar();
             CallableStatement stmt = conexion.prepareCall(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearFila(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar organizadores: " + e.getMessage());
        }
        return lista;
    }

    private Organizador mapearFila(ResultSet rs) throws SQLException {
        Organizador organizador = new Organizador(
                rs.getInt("idAsistente"),
                rs.getString("documentoIdentidad"),
                rs.getString("codigoPUCP"),
                rs.getString("nombres"),
                rs.getString("apellidoPaterno"),
                rs.getString("apellidoMaterno"),
                rs.getString("correoElectronico"),
                TipoEstado.valueOf(rs.getString("esActivo")),
                CategoriaUsuario.valueOf(rs.getString("categoriaUsuario")),
                rs.getString("cargo"),
                parsearTelefono(rs.getString("telefonoContacto")),
                rs.getString("descripcion")
        );
        organizador.setTieneOportunidad(rs.getBoolean("tieneOportunidad"));
        return organizador;
    }

    // telefonoContacto es NULL-able en la BD; parseInt(null) reventaría.
    private int parsearTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) return 0;
        try {
            return Integer.parseInt(telefono.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static Connection conectar() throws SQLException {
        Connection con = DBManager.getInstance().getConnection();
        if (con == null) {
            throw new SQLException("No hay conexion con la base de datos. Revise que MySQL este encendido y db.properties.");
        }
        return con;
    }
}