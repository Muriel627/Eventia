package pe.edu.pucp.eventia.dao.impl.usuario;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.usuario.UsuarioDAO;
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

    /** Crea la cuenta de un asistente ya registrado (usuario.getAsistente().getIdAsistente()). */
    @Override
    public Usuario save(Usuario usuario) {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_insertar_usuario(?, ?)}")) {
            cs.registerOutParameter(1, Types.INTEGER);
            cs.setInt(2, usuario.getAsistente().getIdAsistente());
            cs.executeUpdate();
            usuario.setIdUsuario(cs.getInt(1));
            return usuario;
        } catch (SQLException ex) {
            System.err.println("Error al insertar usuario: " + ex.getMessage());
            return null;
        }
    }

    /** Lo unico que cambia de un usuario es su sesion (se espera el HASH del token). */
    @Override
    public Usuario update(Usuario usuario) {
        boolean ok = actualizarSesion(usuario.getIdUsuario(), usuario.getTokenSesion(), usuario.getFechaExpiracionSesion());
        return ok ? usuario : null;
    }

    @Override
    public boolean remove(Integer idUsuario) {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_eliminar_usuario(?)}")) {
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
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_listar_usuarios()}");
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
    public Usuario obtenerPorTokenHash(String tokenHash) {
        return obtenerUno("{call sp_obtener_usuario_por_token(?)}", cs -> cs.setString(1, tokenHash));
    }

    @Override
    public int registrarPorCorreo(String correo) {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_registrar_usuario_por_correo(?, ?)}")) {
            cs.registerOutParameter(1, Types.INTEGER);
            cs.setString(2, correo);
            cs.execute();
            return cs.getInt(1);
        } catch (SQLException ex) {
            System.err.println("Error al registrar usuario por correo: " + ex.getMessage());
            return 0;
        }
    }

    @Override
    public boolean actualizarSesion(Integer idUsuario, String tokenHash, LocalDateTime fechaExpiracion) {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_actualizar_sesion_usuario(?, ?, ?)}")) {
            cs.setInt(1, idUsuario);
            cs.setString(2, tokenHash);
            cs.setTimestamp(3, fechaExpiracion != null ? Timestamp.valueOf(fechaExpiracion) : null);
            return cs.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al actualizar la sesion: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean cerrarSesion(Integer idUsuario) {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_cerrar_sesion_usuario(?)}")) {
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

        Timestamp expira = rs.getTimestamp("fechaExpiracionSesion");
        Timestamp ultimo = rs.getTimestamp("fechaUltimoAcceso");
        return new Usuario()
                .setIdUsuario(rs.getInt("idUsuario"))
                .setCorreoPUCP(asistente.getCorreoElectronico())
                .setTokenSesion(rs.getString("tokenSesionHash"))
                .setFechaExpiracionSesion(expira != null ? expira.toLocalDateTime() : null)
                .setFechaUltimoAcceso(ultimo != null ? ultimo.toLocalDateTime() : null)
                .setAsistente(asistente);
    }

    private static Connection conectar() throws SQLException {
        Connection con = DBManager.getInstance().getConnection();
        if (con == null) {
            throw new SQLException("No hay conexion con la base de datos. Revise que MySQL este encendido y los datos de db.properties.");
        }
        return con;
    }
}
