package pe.edu.pucp.eventia.bl.autenticacion;

import java.time.LocalDateTime;


public interface AutenticadorPUCPBL {

    /** Lo que devuelve la PUCP cuando el login es correcto. */
    record Resultado(String correo, String codigoPUCP, String token, LocalDateTime expiracion) { }

    /**
     * @return los datos del usuario autenticado
     * @throws IllegalArgumentException si la PUCP rechaza el usuario o la clave
     */
    Resultado autenticar(String usuario, String contrasena);
}