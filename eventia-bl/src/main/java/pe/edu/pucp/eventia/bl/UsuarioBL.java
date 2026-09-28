package pe.edu.pucp.eventia.bl;

import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.util.List;

/**
 * Logica de negocio de Usuario: cuentas y sesiones (RF-01, RNF-04, RNF-07).
 * Lanza IllegalArgumentException si un dato no es valido
 * e IllegalStateException si la operacion no se pudo completar en la BD.
 */
public interface UsuarioBL {
    /** Registra la cuenta. usuario.getContrasena() llega en texto plano y se guarda como hash. */
    Usuario save(Usuario usuario);
    /** Cambia la contrasena. usuario.getContrasena() llega en texto plano. Cierra la sesion abierta. */
    Usuario update(Usuario usuario);
    boolean remove(Integer idUsuario);
    Usuario load(Integer idUsuario);
    List<Usuario> listAll();

    /** Devuelve el usuario con su token de sesion si el correo y la contrasena son correctos. */
    Usuario iniciarSesion(String correo, String contrasena);
    /** Devuelve el usuario si el token sigue vigente (y renueva los 15 min); si no, null. */
    Usuario validarSesion(String token);
    void cerrarSesion(Integer idUsuario);
    void cambiarContrasena(Integer idUsuario, String contrasenaActual, String contrasenaNueva);
}