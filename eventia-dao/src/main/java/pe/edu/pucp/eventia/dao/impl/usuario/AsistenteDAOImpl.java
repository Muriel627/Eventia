package pe.edu.pucp.eventia.dao.impl.usuario;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.usuario.AsistenteDAO;
import pe.edu.pucp.eventia.model.usuario.Asistente;
import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;
import pe.edu.pucp.eventia.model.enums.TipoEstado;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AsistenteDAOImpl implements AsistenteDAO {

    @Override
    public Asistente save(Asistente entidad) {
        String sql = "{CALL sp_insertar_asistente(?,?,?,?,?,?,?,?)}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, entidad.getDocumentoIdentidad());
            stmt.setString(2, entidad.getCodigoPUCP());
            stmt.setString(3, entidad.getNombres());
            stmt.setString(4, entidad.getApellidoPaterno());
            stmt.setString(5, entidad.getApellidoMaterno());
            stmt.setString(6, entidad.getCorreoElectronico());
            stmt.setString(7, entidad.getEsActivo().name());
            stmt.setString(8, entidad.getCategoriaUsuario().name());

            boolean exitoso = stmt.execute();
            if (exitoso) {
                try (ResultSet rs = stmt.getResultSet()) {
                    if (rs.next()) {
                        entidad.setIdAsistente(rs.getInt("idAsistente"));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al insertar asistente: " + e.getMessage());
        }
        return entidad;
    }

    @Override
    public Asistente update(Asistente entidad) {
        String sql = "{CALL sp_modificar_asistente(?,?,?,?,?,?,?,?,?)}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, entidad.getIdAsistente());
            stmt.setString(2, entidad.getDocumentoIdentidad());
            stmt.setString(3, entidad.getCodigoPUCP());
            stmt.setString(4, entidad.getNombres());
            stmt.setString(5, entidad.getApellidoPaterno());
            stmt.setString(6, entidad.getApellidoMaterno());
            stmt.setString(7, entidad.getCorreoElectronico());
            stmt.setString(8, entidad.getEsActivo().name());
            stmt.setString(9, entidad.getCategoriaUsuario().name());

            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al modificar asistente: " + e.getMessage());
        }
        return entidad;
    }

    @Override
    public boolean remove(Integer id) {
        String sql = "{CALL sp_eliminar_asistente(?)}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, id);
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al dar de baja al asistente: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Asistente load(Integer id) {
        String sql = "{CALL sp_obtener_asistente_por_id(?)}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearFila(rs);
                }
            }
            return null;

        } catch (SQLException e) {
            System.out.println("Error al buscar asistente: " + e.getMessage());
            return null;
        }
    }

    @Override
    public List<Asistente> listAll() {
        List<Asistente> lista = new ArrayList<>();
        String sql = "{CALL sp_listar_asistentes()}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement stmt = conexion.prepareCall(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearFila(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar asistentes: " + e.getMessage());
        }
        return lista;
    }

    // Reutilizado por load() y listAll().
    // OJO: CategoriaUsuario.valueOf(...) requiere que la columna "nombre"
    // de CATEGORIA_USUARIO coincida EXACTO con las constantes del enum.
    private Asistente mapearFila(ResultSet rs) throws SQLException {
        return new Asistente(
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