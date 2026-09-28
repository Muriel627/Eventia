package pe.edu.pucp.eventia.dao.impl;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.UsuarioDAO;
import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.usuario.Asistente;
import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAOImpl implements UsuarioDAO {

    @Override
    public Usuario save(Usuario usuario) {
        String sql = "{call sp_insertar_usuario(?, ?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.INTEGER);
            cs.setInt(2, usuario.getAsistente().getIdAsistente());
            cs.setString(3, usuario.getContrasena());
            cs.executeUpdate();
            usuario.setIdUsuario(cs.getInt(1));
            return usuario;
        } catch (SQLException ex) {
            System.err.println("Error al insertar usuario: " + ex.getMessage());
            return null;
        }
    }

    /** Solo actualiza la contrasena (ya hasheada). Tambien cierra la sesion abierta. */
    @Override
    public Usuario update(Usuario usuario) {
        String sql = "{call sp_modificar_usuario(?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, usuario.getIdUsuario());
            cs.setString(2, usuario.getContrasena());
            cs.executeUpdate();
            usuario.invalidarSesion();
            return usuario;
        } catch (SQLException ex) {
            System.err.println("Error al modificar usuario: " + ex.getMessage());
            return null;
        }
    }

    @Override
    public boolean remove(Integer idUsuario) {
        String sql = "{call sp_eliminar_usuario(?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idUsuario);
            return cs.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al eliminar usuario: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public Usuario load(Integer idUsuario) {
        return obtenerUno("{call sp_obtener_usuario_por_id(?)}", cs -> cs.setInt(1, idUsuario));
    }

    @Override
    public List<Usuario> listAll() {
        String sql = "{call sp_listar_usuarios()}";
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            System.err.println("Error al listar usuarios: " + ex.getMessage());
        }
        return lista;
    }

    @Override
    public Usuario obtenerPorCorreo(String correo) {
        return obtenerUno("{call sp_obtener_usuario_por_correo(?)}", cs -> cs.setString(1, correo));
    }

    @Override
    public Usuario obtenerPorToken(String token) {
        return obtenerUno("{call sp_obtener_usuario_por_token(?)}", cs -> cs.setString(1, token));
    }

    @Override
    public boolean actualizarSesion(Integer idUsuario, String token, LocalDateTime fechaExpiracion) {
        String sql = "{call sp_actualizar_sesion_usuario(?, ?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idUsuario);
            cs.setString(2, token);
            cs.setTimestamp(3, Timestamp.valueOf(fechaExpiracion));
            return cs.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al actualizar la sesion: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean cerrarSesion(Integer idUsuario) {
        String sql = "{call sp_cerrar_sesion_usuario(?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idUsuario);
            cs.executeUpdate();
            return true;
        } catch (SQLException ex) {
            System.err.println("Error al cerrar la sesion: " + ex.getMessage());
            return false;
        }
    }

    // ------------------------------------------------------------------
    // Apoyo
    // ------------------------------------------------------------------
    private interface Parametros {
        void aplicar(CallableStatement cs) throws SQLException;
    }

    private Usuario obtenerUno(String sql, Parametros parametros) {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            parametros.aplicar(cs);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener usuario: " + ex.getMessage());
        }
        return null;
    }

    private Usuario mapRow(ResultSet rs) throws SQLException {
        Asistente asistente = new Asistente(
                rs.getInt("idAsistente"),
                rs.getString("documentoIdentidad"),
                rs.getString("codigoPUCP"),
                rs.getString("nombres"),
                rs.getString("apellidoPaterno"),
                rs.getString("apellidoMaterno"),
                rs.getString("correoElectronico"),
                TipoEstado.valueOf(rs.getString("esActivo")),
                CategoriaUsuario.valueOf(rs.getString("categoriaUsuario")));

        Timestamp expiracion = rs.getTimestamp("fechaExpiracionSesion");
        return new Usuario()
                .setIdUsuario(rs.getInt("idUsuario"))
                .setCorreoPUCP(asistente.getCorreoElectronico())
                .setContrasena(rs.getString("contrasena"))
                .setTokenSesion(rs.getString("tokenSesion"))
                .setFechaExpiracionSesion(expiracion != null ? expiracion.toLocalDateTime() : null)
                .setAsistente(asistente);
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
