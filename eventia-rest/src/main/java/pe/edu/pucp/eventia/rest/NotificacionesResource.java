package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.impl.notificacion.BandejaNotificacionBLImpl;
import pe.edu.pucp.eventia.bl.notificacion.BandejaNotificacionBL;
import pe.edu.pucp.eventia.rest.dto.ContadorDTO;
import pe.edu.pucp.eventia.rest.mapper.NotificacionMapper;

/**
 * RF-10: bandeja de notificaciones. ?usuario= es el codigo PUCP o el correo
 * de quien inicio sesion; cada operacion solo afecta sus propias notificaciones.
 */
@Path("/notificaciones")
@Produces("application/json")
@Consumes("application/json")
public class NotificacionesResource {

    private final BandejaNotificacionBL bandejaBL;

    public NotificacionesResource() {
        bandejaBL = new BandejaNotificacionBLImpl();
    }

    @GET
    public Response listar(@QueryParam("usuario") String usuario) throws BLException {
        return Response.ok(NotificacionMapper.toDTOs(bandejaBL.listar(usuario))).build();
    }

    @GET
    @Path("/no-leidas")
    public Response noLeidas(@QueryParam("usuario") String usuario) throws BLException {
        return Response.ok(contador(bandejaBL.contarNoLeidas(usuario))).build();
    }

    @PATCH
    @Path("/{id}/leida")
    public Response marcarLeida(@PathParam("id") int id, @QueryParam("usuario") String usuario) throws BLException {
        bandejaBL.marcarLeida(id, usuario);
        return Response.ok(contador(1)).build();   // mismo formato que /leidas
    }

    @PATCH
    @Path("/leidas")
    public Response marcarTodas(@QueryParam("usuario") String usuario) throws BLException {
        return Response.ok(contador(bandejaBL.marcarTodasLeidas(usuario))).build();
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") int id, @QueryParam("usuario") String usuario) throws BLException {
        bandejaBL.eliminar(id, usuario);
        return Response.noContent().build();
    }

    private static ContadorDTO contador(int cantidad) {
        ContadorDTO dto = new ContadorDTO();
        dto.setCantidad(cantidad);
        return dto;
    }
}
