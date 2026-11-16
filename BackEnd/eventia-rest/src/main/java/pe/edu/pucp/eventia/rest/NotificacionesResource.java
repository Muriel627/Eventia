package pe.edu.pucp.eventia.rest;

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
import pe.edu.pucp.eventia.rest.dto.ContadorDTO;
import pe.edu.pucp.eventia.rest.mapper.NotificacionMapper;
import pe.edu.pucp.eventia.rest.seguridad.Identidad;

/**
 * RF-10: bandeja de notificaciones. ?usuario= es el codigo PUCP o el correo
 * de quien inicio sesion; cada operacion solo afecta sus propias notificaciones.
 * ?rol= es el rol activo (Asistente, Organizador, Autoridad o Administrador): cada rol tiene su bandeja.
 */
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

    /** Todo lo que necesita la campana en UNA llamada: el contador y las ultimas N (por defecto 5). */
    @GET
    @Path("/resumen")
    public Response resumen(@QueryParam("usuario") String usuario, @QueryParam("rol") String rol,
                            @QueryParam("limite") @jakarta.ws.rs.DefaultValue("5") int limite) throws BLException {
        String propio = propio(usuario);
        pe.edu.pucp.eventia.rest.dto.ResumenNotificacionesDTO dto = new pe.edu.pucp.eventia.rest.dto.ResumenNotificacionesDTO();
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
        return Response.ok(contador(1)).build();   // mismo formato que /leidas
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

    /** Las notificaciones son personales: solo se opera sobre las de la cuenta autenticada (403 si pide otra). */
    private String propio(String usuario) throws BLException {
        return Identidad.propio(Identidad.cuenta(peticion), usuario);
    }

    private static ContadorDTO contador(int cantidad) {
        ContadorDTO dto = new ContadorDTO();
        dto.setCantidad(cantidad);
        return dto;
    }
}
