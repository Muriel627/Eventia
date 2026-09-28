package pe.edu.pucp.eventia.dao;

import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.time.LocalDateTime;

/**
 * DAO de Usuario (cuenta de acceso de un Asistente).
 * El CRUD viene de BaseDAO; se agregan las consultas que necesita el login.
 */
public interface UsuarioDAO extends BaseDAO<Usuario, Integer> {
    Usuario obtenerPorCorreo(String correo);
    Usuario obtenerPorToken(String token);
    boolean actualizarSesion(Integer idUsuario, String token, LocalDateTime fechaExpiracion);
    boolean cerrarSesion(Integer idUsuario);
}