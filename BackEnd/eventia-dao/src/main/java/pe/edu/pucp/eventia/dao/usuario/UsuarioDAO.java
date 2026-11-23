package pe.edu.pucp.eventia.dao.usuario;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.time.LocalDateTime;


public interface UsuarioDAO extends BaseDAO<Usuario, Integer> {
    Usuario obtenerPorCorreo(String correo);
    Usuario obtenerPorTokenHash(String tokenHash);
    int registrarPorCorreo(String correo);
    boolean actualizarSesion(Integer idUsuario, String tokenHash, LocalDateTime fechaExpiracion);
    boolean cerrarSesion(Integer idUsuario);
}