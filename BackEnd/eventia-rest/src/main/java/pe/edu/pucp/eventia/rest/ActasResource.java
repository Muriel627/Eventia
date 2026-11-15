package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import pe.edu.pucp.eventia.bl.acta.GestionActaBL;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.impl.acta.GestionActaBLImpl;
import pe.edu.pucp.eventia.model.acta.ActaResumen;
import pe.edu.pucp.eventia.rest.dto.FirmaSolicitudDTO;
import pe.edu.pucp.eventia.rest.dto.NuevaActaDTO;
import pe.edu.pucp.eventia.rest.mapper.ActaMapper;

import java.net.URI;

/**
 * RF-11: actas de entrega y devolucion de espacios.
 * Las reglas (quien registra, quien firma, en que orden) viven en GestionActaBL
 * y en los procedimientos; aqui solo se traduce HTTP <-> negocio.
 */
@Path("/actas")
@Produces("application/json")
@Consumes("application/json")
public class ActasResource {

    private final GestionActaBL actaBL;

    @Context
    private UriInfo uriInfo;

    public ActasResource() {
        actaBL = new GestionActaBLImpl();
    }

    /** Todas las actas, o solo las de un evento con GET /actas?evento=EV-001. */
    @GET
    public Response listar(@QueryParam("evento") String evento) throws BLException {
        if (evento != null && !evento.isBlank()) {
            return Response.ok(ActaMapper.toDTOs(actaBL.listarPorEvento(evento))).build();
        }
        return Response.ok(ActaMapper.toDTOs(actaBL.listar())).build();
    }

    /** Actas que el administrador ya firmo y esperan la firma de este organizador. */
    @GET
    @Path("/pendientes-firma")
    public Response pendientesFirma(@QueryParam("organizador") String organizador) throws BLException {
        return Response.ok(ActaMapper.toDTOs(actaBL.pendientesDeFirma(organizador))).build();
    }

    @GET
    @Path("/{idActa}")
    public Response obtener(@PathParam("idActa") String idActa) throws BLException {
        return Response.ok(ActaMapper.toDTO(actaBL.obtener(idActa))).build();
    }

    /** Eventos aprobados con el estado de sus actas. */
    @GET
    @Path("/eventos")
    public Response eventos() throws BLException {
        return Response.ok(ActaMapper.toEventoDTOs(actaBL.listarEventosParaActa())).build();
    }

    @GET
    @Path("/eventos/{idEvento}")
    public Response evento(@PathParam("idEvento") String idEvento) throws BLException {
        return Response.ok(ActaMapper.toDTO(actaBL.obtenerEventoParaActa(idEvento))).build();
    }

    /** Inventario del espacio del evento: punto de partida del conteo. */
    @GET
    @Path("/eventos/{idEvento}/inventario")
    public Response inventario(@PathParam("idEvento") String idEvento) throws BLException {
        return Response.ok(ActaMapper.toItemDTOs(actaBL.inventarioDeEvento(idEvento))).build();
    }

    @POST
    @Path("/recepcion")
    public Response registrarRecepcion(NuevaActaDTO dto) throws BLException {
        ActaResumen acta = actaBL.registrarRecepcion(ActaMapper.toModelo(dto), dto.getUsuario());
        return creada(acta);
    }

    @POST
    @Path("/salida")
    public Response registrarSalida(NuevaActaDTO dto) throws BLException {
        ActaResumen acta = actaBL.registrarSalida(ActaMapper.toModelo(dto), dto.getUsuario());
        return creada(acta);
    }

    /** Firma del organizador (o de la Autoridad que organiza el evento). */
    @POST
    @Path("/{idActa}/firmas")
    public Response firmar(@PathParam("idActa") String idActa, FirmaSolicitudDTO firma) throws BLException {
        ActaResumen acta = actaBL.firmarComoOrganizador(idActa, firma.getUsuario(), firma.getObservacion(),
                firma.getCodigoConfirmacion());
        return Response.ok(ActaMapper.toDTO(acta)).build();
    }

    private Response creada(ActaResumen acta) {
        URI uri = uriInfo.getBaseUriBuilder().path("actas").path(acta.idActa()).build();
        return Response.created(uri).entity(ActaMapper.toDTO(acta)).build();
    }
}
