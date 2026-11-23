package pe.edu.pucp.eventia.rest.resource.notificacion;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.impl.notificacion.BandejaNotificacionBLImpl;
import pe.edu.pucp.eventia.bl.notificacion.BandejaNotificacionBL;
import pe.edu.pucp.eventia.rest.dto.notificacion.ContadorDTO;
import pe.edu.pucp.eventia.rest.mapper.notificacion.NotificacionMapper;
import pe.edu.pucp.eventia.rest.seguridad.Identidad;
import pe.edu.pucp.eventia.rest.dto.notificacion.ResumenNotificacionesDTO;

@Path("/notificaciones")
@Produces("application/json")
@Consumes("application/json")
public class NotificacionesResource {

    private final BandejaNotificacionBL bandejaBL;

    @Context
    private ContainerRequestContext peticion;

    public NotificacionesResource() {
        bandejaBL = new BandejaNotificacionBLImpl();
    }

    @GET
    public Response listar(@QueryParam("usuario") String usuario, @QueryParam("rol") String rol) throws BLException {
        return Response.ok(NotificacionMapper.toDTOs(bandejaBL.listar(propio(usuario), rol))).build();
    }

    @GET
    @Path("/resumen")
    public Response resumen(@QueryParam("usuario") String usuario, @QueryParam("rol") String rol,
                            @QueryParam("limite") @jakarta.ws.rs.DefaultValue("5") int limite) throws BLException {
        String propio = propio(usuario);
        pe.edu.pucp.eventia.rest.dto.notificacion.ResumenNotificacionesDTO dto = new pe.edu.pucp.eventia.rest.dto.notificacion.ResumenNotificacionesDTO();
        dto.setNoLeidas(bandejaBL.contarNoLeidas(propio, rol));
        dto.setUltimas(NotificacionMapper.toDTOs(bandejaBL.listarRecientes(propio, rol, limite)));
        return Response.ok(dto).build();
    }

    @GET
    @Path("/no-leidas")
    public Response noLeidas(@QueryParam("usuario") String usuario, @QueryParam("rol") String rol) throws BLException {
        return Response.ok(contador(bandejaBL.contarNoLeidas(propio(usuario), rol))).build();
    }

    @PATCH
    @Path("/{id}/leida")
    public Response marcarLeida(@PathParam("id") int id, @QueryParam("usuario") String usuario) throws BLException {
        bandejaBL.marcarLeida(id, propio(usuario));
        return Response.ok(contador(1)).build();
    }

    @PATCH
    @Path("/leidas")
    public Response marcarTodas(@QueryParam("usuario") String usuario, @QueryParam("rol") String rol) throws BLException {
        return Response.ok(contador(bandejaBL.marcarTodasLeidas(propio(usuario), rol))).build();
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") int id, @QueryParam("usuario") String usuario) throws BLException {
        bandejaBL.eliminar(id, propio(usuario));
        return Response.noContent().build();
    }

    private String propio(String usuario) throws BLException {
        return Identidad.propio(Identidad.cuenta(peticion), usuario);
    }

    private static ContadorDTO contador(int cantidad) {
        ContadorDTO dto = new ContadorDTO();
        dto.setCantidad(cantidad);
        return dto;
    }
}
