package pe.edu.pucp.eventia.rest.seguridad;

import jakarta.ws.rs.container.ContainerRequestContext;
import pe.edu.pucp.eventia.bl.error.AccesoDenegadoException;
import pe.edu.pucp.eventia.bl.error.NoAutenticadoException;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;

/**
 * Identidad de quien hace la peticion. La fija FiltroAutenticacion a partir del token; los recursos
 * NUNCA deben fiarse del "usuario" que escribe el cliente en la URL o en el cuerpo: lo contrastan
 * con esta cuenta (propio) o directamente usan su codigo.
 */
public final class Identidad {

    public static final String ROL_ADMINISTRADOR = "Administrador";

    private Identidad() {
    }

    /** Cuenta autenticada de la peticion. Si el filtro no la dejo (mal configurado), 401: nunca se asume anonimo = permitido. */
    public static CuentaEventia cuenta(ContainerRequestContext peticion) throws NoAutenticadoException {
        Object cuenta = peticion == null ? null : peticion.getProperty(FiltroAutenticacion.PROP_CUENTA);
        if (cuenta instanceof CuentaEventia c) {
            return c;
        }
        throw new NoAutenticadoException("Debe iniciar sesion para realizar esta operacion.");
    }

    /**
     * Valida que el usuario declarado por el cliente (codigo PUCP o correo) sea la propia cuenta autenticada
     * y devuelve su codigo PUCP canonico para pasarlo a la logica de negocio. Si no se envio, se toma el de la sesion.
     *
     * @throws AccesoDenegadoException si intenta actuar en nombre de otra persona (403)
     */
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

    /** Asistente 0 < Organizador 1 < Autoridad 2 < Administrador 3 (el rol mas alto incluye los de abajo). */
    public static int nivel(CuentaEventia cuenta) {
        return switch (cuenta.rolMasAlto()) {
            case "Administrador" -> 3;
            case "Autoridad" -> 2;
            case "Organizador" -> 1;
            default -> 0;
        };
    }
}
