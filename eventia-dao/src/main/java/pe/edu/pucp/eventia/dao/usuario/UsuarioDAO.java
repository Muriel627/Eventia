package pe.edu.pucp.eventia.dao.usuario;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.time.LocalDateTime;

/**
 * DAO de Usuario (cuenta de acceso). No maneja contrasenas: el login lo valida la PUCP.
 */
public interface UsuarioDAO extends BaseDAO<Usuario, Integer> {
    Usuario obtenerPorCorreo(String correo);
    /** Busca por el HASH del token de sesion. */
    Usuario obtenerPorTokenHash(String tokenHash);
    /** Primer login: crea la cuenta del asistente con ese correo. Devuelve el id, o 0 si el correo no es de ningun asistente. */
    int registrarPorCorreo(String correo);
    boolean actualizarSesion(Integer idUsuario, String tokenHash, LocalDateTime fechaExpiracion);
    boolean cerrarSesion(Integer idUsuario);
}