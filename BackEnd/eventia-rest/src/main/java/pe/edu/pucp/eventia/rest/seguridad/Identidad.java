package pe.edu.pucp.eventia.rest.seguridad;

import jakarta.ws.rs.container.ContainerRequestContext;
import pe.edu.pucp.eventia.bl.error.AccesoDenegadoException;
import pe.edu.pucp.eventia.bl.error.NoAutenticadoException;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;

public final class Identidad {

    public static final String ROL_ADMINISTRADOR = "Administrador";

    private Identidad() {
    }

    public static CuentaEventia cuenta(ContainerRequestContext peticion) throws NoAutenticadoException {
        Object cuenta = peticion == null ? null : peticion.getProperty(FiltroAutenticacion.PROP_CUENTA);
        if (cuenta instanceof CuentaEventia c) {
            return c;
        }
        throw new NoAutenticadoException("Debe iniciar sesion para realizar esta operacion.");
    }


    public static String propio(CuentaEventia cuenta, String declarado) throws AccesoDenegadoException {
        if (declarado == null || declarado.isBlank()) {
            return cuenta.codigoPUCP();
        }
        String d = declarado.trim();
        if (d.equalsIgnoreCase(cuenta.codigoPUCP()) || d.equalsIgnoreCase(cuenta.correo())) {
            return cuenta.codigoPUCP();
        }
        throw new AccesoDenegadoException("No puede operar en nombre de otro usuario.");
    }

    public static boolean esAdministrador(CuentaEventia cuenta) {
        return ROL_ADMINISTRADOR.equals(cuenta.rolMasAlto());
    }

    public static int nivel(CuentaEventia cuenta) {
        return switch (cuenta.rolMasAlto()) {
            case "Administrador" -> 3;
            case "Autoridad" -> 2;
            case "Organizador" -> 1;
            default -> 0;
        };
    }
}
