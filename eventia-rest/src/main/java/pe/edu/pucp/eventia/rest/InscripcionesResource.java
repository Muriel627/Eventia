package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.evento.InscripcionBL;
import pe.edu.pucp.eventia.bl.impl.evento.InscripcionBLImpl;
import pe.edu.pucp.eventia.model.evento.InscripcionResumen;
import pe.edu.pucp.eventia.model.evento.ResultadoInscripcion;
import pe.edu.pucp.eventia.rest.dto.InscripcionDTO;
import pe.edu.pucp.eventia.rest.dto.InscripcionRegistroDTO;
import pe.edu.pucp.eventia.rest.dto.RespuestaInscripcionDTO;
import pe.edu.pucp.eventia.rest.mapper.InscripcionMapper;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Path("/inscripciones")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InscripcionesResource {

    private final InscripcionBL inscripcionBL = new InscripcionBLImpl();

    @POST
    public Response inscribir(InscripcionRegistroDTO dto) throws BLException {
        if (dto == null) {
            throw new ValidacionException("Los datos de la inscripcion son requeridos.");
        }
        ResultadoInscripcion res = inscripcionBL.inscribir(dto.getUsuario(), dto.getIdEvento());
        RespuestaInscripcionDTO resp = new RespuestaInscripcionDTO(
                res.getIdInscripcion(),
                res.getIdEvento(),
                res.getMensajeAviso(),
                "CONFIRMADA"
        );
        return Response.created(URI.create("/api/v1/inscripciones/" + res.getIdInscripcion()))
                .entity(resp)
                .build();
    }

    @PATCH
    @Path("/{id}/anular")
    public Response anular(@PathParam("id") int id, @QueryParam("usuario") String usuario) throws BLException {
        inscripcionBL.anular(id, usuario);
        return Response.ok(Map.of("mensaje", "Inscripcion anulada correctamente.")).build();
    }

    @GET
    @Path("/mias")
    public Response listarMias(@QueryParam("usuario") String usuario) throws BLException {
        if (usuario == null || usuario.trim().isEmpty()) {
            throw new ValidacionException("El parametro 'usuario' es requerido.");
        }
        List<InscripcionResumen> lista = inscripcionBL.listarMisInscripciones(usuario.trim());
        List<InscripcionDTO> dtos = InscripcionMapper.toDTOList(lista);
        return Response.ok(dtos).build();
    }

    @GET
    @Path("/asistidas")
    public Response listarAsistidas(@QueryParam("usuario") String usuario) throws BLException {
        if (usuario == null || usuario.trim().isEmpty()) {
            throw new ValidacionException("El parametro 'usuario' es requerido.");
        }
        List<InscripcionResumen> lista = inscripcionBL.listarEventosAsistidos(usuario.trim());
        List<InscripcionDTO> dtos = InscripcionMapper.toDTOList(lista);
        return Response.ok(dtos).build();
    }
}
