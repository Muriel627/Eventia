package pe.edu.pucp.eventia.bl.usuario;

import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.util.List;

/**
 * Cuentas y sesiones con login institucional PUCP (RF-01, RNF-04, RNF-07).
 * Eventia no guarda contrasenas: solo el hash del token de sesion que entrega la PUCP.
 * Lanza IllegalArgumentException si un dato no es valido
 * e IllegalStateException si la operacion no se pudo completar en la BD.
 */
public interface UsuarioBL {
    /** Crea la cuenta de un asistente ya registrado (uso administrativo). */
    Usuario save(Usuario usuario);
    boolean remove(Integer idUsuario);
    Usuario load(Integer idUsuario);
    List<Usuario> listAll();

    /**
     * Valida usuario y clave con la PUCP. Si es su primer ingreso le crea la cuenta.
     * Devuelve el usuario con el TOKEN que el cliente debe enviar en cada peticion.
     */
    Usuario iniciarSesion(String usuarioPUCP, String contrasena);
    /** Devuelve el usuario si el token sigue vigente (y renueva los 15 min); si no, null. */
    Usuario validarSesion(String token);
    void cerrarSesion(Integer idUsuario);
}