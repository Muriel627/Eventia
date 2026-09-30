package pe.edu.pucp.eventia.bl.usuario;

import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.util.List;


public interface UsuarioBL {
    /** Crea la cuenta de un asistente ya registrado (uso administrativo). */
    Usuario save(Usuario usuario);
    boolean remove(Integer idUsuario);
    Usuario load(Integer idUsuario);
    List<Usuario> listAll();
    Usuario iniciarSesion(String usuarioPUCP, String contrasena);
    /** Devuelve el usuario si el token sigue vigente (y renueva los 15 min); si no, null. */
    Usuario validarSesion(String token);
    void cerrarSesion(Integer idUsuario);
}