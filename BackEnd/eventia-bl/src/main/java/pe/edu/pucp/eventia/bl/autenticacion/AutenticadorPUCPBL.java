package pe.edu.pucp.eventia.bl.autenticacion;

import java.time.LocalDateTime;


public interface AutenticadorPUCPBL {

    record Resultado(String correo, String codigoPUCP, String token, LocalDateTime expiracion) { }

    Resultado autenticar(String usuario, String contrasena);
}