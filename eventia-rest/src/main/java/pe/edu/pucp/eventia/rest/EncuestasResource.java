package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.evento.InscripcionBL;
import pe.edu.pucp.eventia.bl.impl.evento.InscripcionBLImpl;
import pe.edu.pucp.eventia.model.evento.Encuesta;
import pe.edu.pucp.eventia.rest.dto.EncuestaDTO;
import pe.edu.pucp.eventia.rest.mapper.InscripcionMapper;

import java.net.URI;
import java.util.Map;

@Path("/encuestas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EncuestasResource {

    private final InscripcionBL inscripcionBL = new InscripcionBLImpl();

    @POST
    public Response registrar(EncuestaDTO dto) throws BLException {
        if (dto == null) {
            throw new ValidacionException("Los datos de la encuesta son requeridos.");
        }
        Encuesta encuesta = InscripcionMapper.toModel(dto);
        int idEncuesta = inscripcionBL.registrarEncuesta(encuesta, dto.getUsuario());
        return Response.created(URI.create("/api/v1/encuestas/" + idEncuesta))
                .entity(Map.of(
                        "idEncuesta", idEncuesta,
                        "mensaje", "Encuesta registrada con exito."
                ))
                .build();
    }
}
