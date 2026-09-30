package pe.edu.pucp.eventia.dao.impl.usuario;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.usuario.AdministradorDAO;
import pe.edu.pucp.eventia.model.usuario.Administrador;
import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.espacio.Oficina;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdministradorDAOImpl implements AdministradorDAO {

    @Override
    public Administrador save(Administrador entidad) {
        // El idAsistente ya debe existir en ASISTENTE (creado antes con
        // AsistenteDAO.save()); aquí solo se agrega la fila en ADMINISTRADOR.
        String sql = "{CALL sp_insertar_administrador(?,?,?)}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, entidad.getIdAsistente());
            stmt.setString(2, entidad.getCargo());
            stmt.setInt(3, entidad.getOficinaRelacionada().getIdOficina());

            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al insertar administrador: " + e.getMessage());
        }
        return entidad;
    }

    @Override
    public Administrador update(Administrador entidad) {
        String sql = "{CALL sp_modificar_administrador(?,?,?)}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, entidad.getIdAsistente());
            stmt.setString(2, entidad.getCargo());
            stmt.setInt(3, entidad.getOficinaRelacionada().getIdOficina());

            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al modificar administrador: " + e.getMessage());
        }
        return entidad;
    }

    @Override
    public boolean remove(Integer id) {
        // Solo quita el rol de administrador; el Asistente base se conserva.
        String sql = "{CALL sp_eliminar_administrador(?)}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, id);
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar administrador: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Administrador load(Integer id) {
        String sql = "{CALL sp_obtener_administrador_por_id(?)}";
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
            System.out.println("Error al buscar administrador: " + e.getMessage());
            return null;
        }
    }

    @Override
    public List<Administrador> listAll() {
        List<Administrador> lista = new ArrayList<>();
        String sql = "{CALL sp_listar_administradores()}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement stmt = conexion.prepareCall(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearFila(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar administradores: " + e.getMessage());
        }
        return lista;
    }

    // Reutilizado por load() y listAll(). La Oficina se arma SOLO con su ID
    // (el procedimiento no trae más datos de ella, y así se evita un ciclo
    // infinito Oficina -> encargadoAdministrador -> Administrador -> ...).
    // Si se necesita la Oficina completa, se pide aparte desde la capa BL.
    private Administrador mapearFila(ResultSet rs) throws SQLException {
        Oficina oficina = new Oficina();
        oficina.setIdOficina(rs.getInt("idOficina"));

        return new Administrador(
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
                oficina
        );
    }
}