package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.impl.usuario.CuentaBLImpl;
import pe.edu.pucp.eventia.bl.usuario.CuentaBL;
import pe.edu.pucp.eventia.rest.dto.CredencialesDTO;
import pe.edu.pucp.eventia.rest.mapper.CuentaMapper;
import pe.edu.pucp.eventia.rest.seguridad.FiltroAutenticacion;

/**
 * RF-01: inicio de sesion con codigo PUCP o correo institucional, validado por la API real
 * de la PUCP (https://api-login.cr.net.pe/api/login).
 *
 *   POST /login ........ 200 cuenta + token | 400 faltan datos | 401 credenciales invalidas
 *                        | 403 cuenta desactivada | 503 la API de la PUCP no responde
 *   POST /login/cerrar . 204 cierra la sesion del token enviado (requiere Authorization: Bearer)
 */
@Path("/login")
@Produces("application/json")
@Consumes("application/json")
public class AuthResource {

    private final CuentaBL cuentaBL;

    @Context
    private ContainerRequestContext peticion;

    public AuthResource() {
        cuentaBL = new CuentaBLImpl();
    }

    @POST
    public Response login(CredencialesDTO credenciales) throws BLException {
        if (credenciales == null) {
            throw new ValidacionException("Envie identificador y contrasena.");
        }
        CuentaBL.SesionIniciada sesion = cuentaBL.iniciarSesion(credenciales.getIdentificador(), credenciales.getContrasena());
        return Response.ok(CuentaMapper.toCuentaDTO(sesion.cuenta(), sesion.token())).build();
    }

    @POST
    @Path("/cerrar")
    public Response cerrarSesion() {
        // El filtro ya comprobo que el token es valido; aqui solo se invalida.
        cuentaBL.cerrarSesion((String) peticion.getProperty(FiltroAutenticacion.PROP_TOKEN));
        return Response.noContent().build();
    }
}
