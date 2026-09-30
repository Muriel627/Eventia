package pe.edu.pucp.eventia.bl.impl.autenticacion;

import pe.edu.pucp.eventia.bl.autenticacion.AutenticadorPUCPBL;

import java.time.LocalDateTime;
import java.util.UUID;


public class AutenticadorPUCPSimuladoBLImpl implements AutenticadorPUCPBL {

    @Override
    public Resultado autenticar(String usuario, String contrasena) {
        if (usuario == null || usuario.isBlank() || contrasena == null || contrasena.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar su usuario y contrasena PUCP.");
        }
        String u = usuario.trim().toLowerCase();
        String correo;
        String codigo;
        if (u.matches("\\d{8}")) {                       // ingreso con codigo PUCP
            codigo = u;
            correo = "a" + u + "@pucp.edu.pe";
        } else if (u.endsWith("@pucp.edu.pe")) {         // ingreso con correo PUCP
            correo = u;
            codigo = u.replaceAll("\\D", "");
        } else {
            throw new IllegalArgumentException("Usuario PUCP no valido: use su correo @pucp.edu.pe o su codigo.");
        }
        return new Resultado(correo, codigo, UUID.randomUUID().toString(), LocalDateTime.now().plusHours(8));
    }
}
