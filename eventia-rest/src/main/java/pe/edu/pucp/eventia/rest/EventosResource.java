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
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.error.AccesoDenegadoException;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.evento.EventoGestionBL;
import pe.edu.pucp.eventia.bl.evento.SolicitudReservaBL;
import pe.edu.pucp.eventia.bl.impl.evento.EventoGestionBLImpl;
import pe.edu.pucp.eventia.bl.impl.evento.SolicitudReservaBLImpl;
import pe.edu.pucp.eventia.model.evento.Ponente;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;
import pe.edu.pucp.eventia.rest.dto.CancelacionDTO;
import pe.edu.pucp.eventia.rest.dto.PonenteDTO;
import pe.edu.pucp.eventia.rest.dto.ReprogramacionDTO;
import pe.edu.pucp.eventia.rest.mapper.SolicitudMapper;
import pe.edu.pucp.eventia.rest.seguridad.Identidad;

import java.net.URI;
import java.util.List;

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
    private final pe.edu.pucp.eventia.bl.evento.InscripcionBL inscripcionBL =
            new pe.edu.pucp.eventia.bl.impl.evento.InscripcionBLImpl();
    private final SolicitudReservaBL solicitudBL = new SolicitudReservaBLImpl();

    @Context
    private ContainerRequestContext peticion;

    /** Panel de control del administrador: eventos de todos los estados (la ruta exige rol Administrador). */
    @GET
    @Path("/panel")
    public Response panel(@jakarta.ws.rs.QueryParam("estado") String estado) throws BLException {
        List<pe.edu.pucp.eventia.model.evento.CatalogoEvento> eventos = inscripcionBL.listarEventosPanel(estado);
        return Response.ok(pe.edu.pucp.eventia.rest.mapper.CatalogoMapper.toDTOList(eventos)).build();
    }

    @PATCH
    @Path("/{id}/cancelar")
    public Response cancelar(@PathParam("id") String id, CancelacionDTO dto) throws BLException {
        if (dto == null) throw new ValidacionException("Los datos de la cancelación son requeridos.");
        CuentaEventia cuenta = Identidad.cuenta(peticion);
        return Response.ok(SolicitudMapper.toDTO(
                eventoBL.cancelar(id, Identidad.propio(cuenta, dto.usuario),
                        comoAdministrador(cuenta, dto.porAdministrador), dto.motivo))).build();
    }

    @PATCH
    @Path("/{id}/reprogramar")
    public Response reprogramar(@PathParam("id") String id, ReprogramacionDTO dto) throws BLException {
        if (dto == null) throw new ValidacionException("Los datos de la reprogramación son requeridos.");
        CuentaEventia cuenta = Identidad.cuenta(peticion);
        // Reprogramar es del organizador del evento: el administrador cancela (con motivo) y el organizador decide.
        if (dto.porAdministrador) {
            throw new AccesoDenegadoException("Solo el organizador del evento puede reprogramarlo.");
        }
        return Response.ok(SolicitudMapper.toDTO(eventoBL.reprogramar(id, Identidad.propio(cuenta, dto.usuario),
                false,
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
        exigirPropietarioOAdministrador(id);
        Ponente creado = eventoBL.registrarPonente(SolicitudMapper.toModel(dto, id, 0));
        return Response.created(URI.create("/api/v1/eventos/" + id + "/ponentes/" + creado.idPonente()))
                .entity(SolicitudMapper.toDTO(creado))
                .build();
    }

    @PUT
    @Path("/{id}/ponentes/{idPonente}")
    public Response actualizarPonente(@PathParam("id") String id, @PathParam("idPonente") int idPonente,
                                      PonenteDTO dto) throws BLException {
        exigirPropietarioOAdministrador(id);
        ponenteDelEvento(id, idPonente);
        Ponente actualizado = eventoBL.actualizarPonente(SolicitudMapper.toModel(dto, id, idPonente),
                dto != null && dto.quitarFoto);
        return Response.ok(SolicitudMapper.toDTO(actualizado)).build();
    }

    @DELETE
    @Path("/{id}/ponentes/{idPonente}")
    public Response eliminarPonente(@PathParam("id") String id, @PathParam("idPonente") int idPonente) throws BLException {
        exigirPropietarioOAdministrador(id);
        ponenteDelEvento(id, idPonente);
        eventoBL.eliminarPonente(idPonente);
        return Response.noContent().build();
    }

    /**
     * 'porAdministrador' lo declara el cliente, asi que no basta con creerle: solo un Administrador real puede
     * actuar "por la administracion" (cancelar sin las restricciones del organizador). Un organizador que lo marque
     * recibe 403.
     */
    private static boolean comoAdministrador(CuentaEventia cuenta, boolean declarado) throws AccesoDenegadoException {
        if (declarado && !Identidad.esAdministrador(cuenta)) {
            throw new AccesoDenegadoException("Solo un administrador puede actuar en nombre de la administracion.");
        }
        return declarado;
    }

    /** Los ponentes de un evento los gestiona su organizador o un administrador. */
    private void exigirPropietarioOAdministrador(String idEvento) throws BLException {
        CuentaEventia cuenta = Identidad.cuenta(peticion);
        if (Identidad.esAdministrador(cuenta)) {
            return;
        }
        if (solicitudBL.obtener(idEvento).idOrganizador() != cuenta.idAsistente()) {
            throw new AccesoDenegadoException("Solo el organizador del evento puede gestionar sus ponentes.");
        }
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
