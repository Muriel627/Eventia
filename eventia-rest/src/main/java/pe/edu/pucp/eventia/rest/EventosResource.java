package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.evento.EventoGestionBL;
import pe.edu.pucp.eventia.bl.impl.evento.EventoGestionBLImpl;
import pe.edu.pucp.eventia.model.evento.Ponente;
import pe.edu.pucp.eventia.rest.dto.CancelacionDTO;
import pe.edu.pucp.eventia.rest.dto.PonenteDTO;
import pe.edu.pucp.eventia.rest.dto.ReprogramacionDTO;
import pe.edu.pucp.eventia.rest.mapper.SolicitudMapper;

import java.net.URI;

/**
 * Integrante 3 - Gestion de un evento ya solicitado (RF-05, RF-09).
 *
 *   PATCH  /eventos/{id}/cancelar                 cancelar o retirar (48 h si es el administrador -> 400)
 *   PATCH  /eventos/{id}/reprogramar              nueva fecha/espacio: vuelve a PENDIENTE
 *   GET    /eventos/{id}/ponentes                 listar
 *   GET    /eventos/{id}/ponentes/{idPonente}     obtener
 *   POST   /eventos/{id}/ponentes                 registrar (201)
 *   PUT    /eventos/{id}/ponentes/{idPonente}     actualizar
 *   DELETE /eventos/{id}/ponentes/{idPonente}     eliminar (204)
 */
@Path("/eventos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EventosResource {

    private final EventoGestionBL eventoBL = new EventoGestionBLImpl();

    @PATCH
    @Path("/{id}/cancelar")
    public Response cancelar(@PathParam("id") String id, CancelacionDTO dto) throws BLException {
        if (dto == null) throw new ValidacionException("Los datos de la cancelación son requeridos.");
        return Response.ok(SolicitudMapper.toDTO(
                eventoBL.cancelar(id, dto.usuario, dto.porAdministrador, dto.motivo))).build();
    }

    @PATCH
    @Path("/{id}/reprogramar")
    public Response reprogramar(@PathParam("id") String id, ReprogramacionDTO dto) throws BLException {
        if (dto == null) throw new ValidacionException("Los datos de la reprogramación son requeridos.");
        return Response.ok(SolicitudMapper.toDTO(eventoBL.reprogramar(id, dto.usuario, dto.porAdministrador,
                dto.idEspacio,
                SolicitudMapper.fecha(dto.fecha, "fecha"),
                SolicitudMapper.hora(dto.horaInicio, "horaInicio"),
                SolicitudMapper.hora(dto.horaFin, "horaFin"),
                dto.motivo))).build();
    }

    @GET
    @Path("/{id}/ponentes")
    public Response listarPonentes(@PathParam("id") String id) throws BLException {
        return Response.ok(SolicitudMapper.toPonenteDTOs(eventoBL.listarPonentes(id))).build();
    }

    @GET
    @Path("/{id}/ponentes/{idPonente}")
    public Response obtenerPonente(@PathParam("id") String id, @PathParam("idPonente") int idPonente) throws BLException {
        return Response.ok(SolicitudMapper.toDTO(ponenteDelEvento(id, idPonente))).build();
    }

    @POST
    @Path("/{id}/ponentes")
    public Response registrarPonente(@PathParam("id") String id, PonenteDTO dto) throws BLException {
        Ponente creado = eventoBL.registrarPonente(SolicitudMapper.toModel(dto, id, 0));
        return Response.created(URI.create("/api/v1/eventos/" + id + "/ponentes/" + creado.idPonente()))
                .entity(SolicitudMapper.toDTO(creado))
                .build();
    }

    @PUT
    @Path("/{id}/ponentes/{idPonente}")
    public Response actualizarPonente(@PathParam("id") String id, @PathParam("idPonente") int idPonente,
                                      PonenteDTO dto) throws BLException {
        ponenteDelEvento(id, idPonente);
        Ponente actualizado = eventoBL.actualizarPonente(SolicitudMapper.toModel(dto, id, idPonente),
                dto != null && dto.quitarFoto);
        return Response.ok(SolicitudMapper.toDTO(actualizado)).build();
    }

    @DELETE
    @Path("/{id}/ponentes/{idPonente}")
    public Response eliminarPonente(@PathParam("id") String id, @PathParam("idPonente") int idPonente) throws BLException {
        ponenteDelEvento(id, idPonente);
        eventoBL.eliminarPonente(idPonente);
        return Response.noContent().build();
    }

    /** Evita tocar un ponente de otro evento con una URL armada a mano. */
    private Ponente ponenteDelEvento(String idEvento, int idPonente) throws BLException {
        Ponente p = eventoBL.obtenerPonente(idPonente);
        if (!p.idEvento().equalsIgnoreCase(idEvento)) {
            throw new pe.edu.pucp.eventia.bl.error.NoEncontradoException(
                    "No existe el ponente " + idPonente + " en el evento " + idEvento + ".");
        }
        return p;
    }
}
