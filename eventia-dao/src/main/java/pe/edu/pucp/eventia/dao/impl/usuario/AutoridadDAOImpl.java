package pe.edu.pucp.eventia.dao.impl.usuario;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.usuario.AutoridadDAO;
import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.usuario.Autoridad;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AutoridadDAOImpl implements AutoridadDAO {

    @Override
    public Autoridad save(Autoridad autoridad) {
        // idAsistente debe existir previamente en ASISTENTE (insertado antes
        // con AsistenteDAO.save()); aquí solo se agrega la fila en AUTORIDAD.
        String sql = "{CALL sp_insertar_autoridad(?)}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement cs = conexion.prepareCall(sql)) {

            cs.setInt(1, autoridad.getIdAsistente());
            cs.executeUpdate();
            return autoridad;

        } catch (SQLException e) {
            System.err.println("Error al insertar autoridad: " + e.getMessage());
            return null;
        }
    }

    @Override
    public Autoridad update(Autoridad autoridad) {
        // AUTORIDAD no tiene columnas propias editables (solo idAsistente,
        // que es PK/FK y nunca debería cambiar). No existe sp_modificar_autoridad.
        throw new UnsupportedOperationException(
                "AUTORIDAD no tiene campos propios editables; no existe sp_modificar_autoridad."
        );
    }

    @Override
    public boolean remove(Integer idAsistente) {
        String sql = "{CALL sp_eliminar_autoridad(?)}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement cs = conexion.prepareCall(sql)) {

            cs.setInt(1, idAsistente);
            return cs.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al eliminar autoridad: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Autoridad load(Integer idAsistente) {
        String sql = "{CALL sp_obtener_autoridad_por_id(?)}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement cs = conexion.prepareCall(sql)) {

            cs.setInt(1, idAsistente);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapearAutoridad(rs);
                }
            }
            return null;

        } catch (SQLException e) {
            System.err.println("Error al obtener autoridad: " + e.getMessage());
            return null;
        }
    }

    @Override
    public List<Autoridad> listAll() {
        List<Autoridad> autoridades = new ArrayList<>();
        String sql = "{CALL sp_listar_autoridades()}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement cs = conexion.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                autoridades.add(mapearAutoridad(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error al listar autoridades: " + e.getMessage());
        }
        return autoridades;
    }

    // Reutilizado por load() y listAll().
    private Autoridad mapearAutoridad(ResultSet rs) throws SQLException {
        return new Autoridad(
                rs.getInt("idAsistente"),
                rs.getString("documentoIdentidad"),
                rs.getString("codigoPUCP"),
                rs.getString("nombres"),
                rs.getString("apellidoPaterno"),
                rs.getString("apellidoMaterno"),
                rs.getString("correoElectronico"),
                TipoEstado.valueOf(rs.getString("esActivo")),
                CategoriaUsuario.valueOf(rs.getString("categoriaUsuario"))
        );
    }
}