package pe.edu.pucp.eventia.bl.usuario;

import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.util.List;


public interface UsuarioBL {
    Usuario save(Usuario usuario);
    boolean remove(Integer idUsuario);
    Usuario load(Integer idUsuario);
    List<Usuario> listAll();
    Usuario iniciarSesion(String usuarioPUCP, String contrasena);
    Usuario validarSesion(String token);
    void cerrarSesion(Integer idUsuario);
}