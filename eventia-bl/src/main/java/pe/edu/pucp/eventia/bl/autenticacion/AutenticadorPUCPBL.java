package pe.edu.pucp.eventia.bl.autenticacion;

import java.time.LocalDateTime;

/**
 * Conexion con el servicio de login de la PUCP (SSO).
 * Eventia le pasa usuario y clave; la PUCP responde quien es y un token de sesion.
 * La clave solo viaja a la PUCP: Eventia nunca la guarda.
 *
 * Hoy se usa AutenticadorPUCPSimuladoBLImpl. Cuando tengan la API real, se crea
 * AutenticadorPUCPBLImpl (que implemente esta interfaz) y se usa en UsuarioBLImpl.
 */
public interface AutenticadorPUCPBL {

    /** Lo que devuelve la PUCP cuando el login es correcto. */
    record Resultado(String correo, String codigoPUCP, String token, LocalDateTime expiracion) { }

    /**
     * @return los datos del usuario autenticado
     * @throws IllegalArgumentException si la PUCP rechaza el usuario o la clave
     */
    Resultado autenticar(String usuario, String contrasena);
}