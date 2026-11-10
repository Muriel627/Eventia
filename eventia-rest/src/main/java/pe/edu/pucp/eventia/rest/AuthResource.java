package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.impl.usuario.CuentaBLImpl;
import pe.edu.pucp.eventia.bl.usuario.CuentaBL;
import pe.edu.pucp.eventia.rest.dto.CredencialesDTO;
import pe.edu.pucp.eventia.rest.error.ManejadorErrores;
import pe.edu.pucp.eventia.rest.mapper.CuentaMapper;

/** RF-01: inicio de sesion con codigo PUCP o correo institucional. */
@Path("/login")
@Produces("application/json")
@Consumes("application/json")
public class AuthResource {

    private final CuentaBL cuentaBL;

    public AuthResource() {
        cuentaBL = new CuentaBLImpl();
    }

    @POST
    public Response login(CredencialesDTO credenciales) throws BLException {
        if (credenciales == null) {
            return ManejadorErrores.error(Response.Status.BAD_REQUEST, "Envie identificador y contrasena.");
        }
        try {
            return Response.ok(CuentaMapper.toCuentaDTO(
                            cuentaBL.iniciarSesion(credenciales.getIdentificador(), credenciales.getContrasena())))
                    .build();
        } catch (NoEncontradoException | ValidacionException ex) {
            // Credenciales no validas: 401 (no 404/400), para no revelar que cuentas existen.
            return ManejadorErrores.error(Response.Status.UNAUTHORIZED, ex.getMessage());
        }
    }
}