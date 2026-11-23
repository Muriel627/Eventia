package pe.edu.pucp.eventia.rest.resource.evento;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.evento.InscripcionBL;
import pe.edu.pucp.eventia.bl.impl.evento.InscripcionBLImpl;
import pe.edu.pucp.eventia.model.evento.CatalogoEvento;
import pe.edu.pucp.eventia.rest.dto.evento.CatalogoEventoDTO;
import pe.edu.pucp.eventia.rest.mapper.evento.CatalogoMapper;

import java.util.List;

@Path("/eventos-publicados")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CatalogoResource {

    private final InscripcionBL inscripcionBL = new InscripcionBLImpl();

    @GET
    public Response listar(
            @QueryParam("organizador") String organizador,
            @QueryParam("facultad") String facultad,
            @QueryParam("lugar") String lugar,
            @QueryParam("tipo") String tipo,
            @QueryParam("modalidad") String modalidad,
            @QueryParam("texto") String texto) throws BLException {

        List<CatalogoEvento> eventos = inscripcionBL.listarCatalogo(organizador, facultad, lugar, tipo, modalidad, texto);
        List<CatalogoEventoDTO> dtos = CatalogoMapper.toDTOList(eventos);
        return Response.ok(dtos).build();
    }

    @GET
    @Path("/{id}")
    public Response obtenerPorId(@PathParam("id") String id) throws BLException {
        CatalogoEvento ev = inscripcionBL.obtenerCatalogoPorId(id);
        CatalogoEventoDTO dto = CatalogoMapper.toDTO(ev);
        return Response.ok(dto).build();
    }
}
